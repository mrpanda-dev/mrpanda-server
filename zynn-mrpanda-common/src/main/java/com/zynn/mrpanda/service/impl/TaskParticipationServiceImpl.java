package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.common.enums.*;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.lock.RedissonLock;
import com.zynn.mrpanda.common.util.ConvertUtils;
import com.zynn.mrpanda.dao.mapper.TaskMapper;
import com.zynn.mrpanda.dao.mapper.TaskParticipationMapper;
import com.zynn.mrpanda.event.EndUserTaskEvent;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import com.zynn.mrpanda.model.entity.Merchant;
import com.zynn.mrpanda.model.entity.Task;
import com.zynn.mrpanda.model.entity.TaskParticipation;
import com.zynn.mrpanda.model.mq.PointsChangeMessage;
import com.zynn.mrpanda.model.param.TaskParam;
import com.zynn.mrpanda.model.param.TaskQueryParam;
import com.zynn.mrpanda.model.param.TaskSearchParam;
import com.zynn.mrpanda.model.vo.ShareVO;
import com.zynn.mrpanda.model.vo.TaskDetailVO;
import com.zynn.mrpanda.model.vo.TaskListVO;
import com.zynn.mrpanda.service.*;
import com.zynn.mrpanda.service.task.TaskRedisService;
import com.zynn.mrpanda.service.task.strategy.ShareTaskCompletionSrategy;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 任务参与实现类
 */
@Slf4j
@Service
public class TaskParticipationServiceImpl extends ServiceImpl<TaskParticipationMapper, TaskParticipation> implements TaskParticipationService {
//    @Autowired
//    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private UnifiedAuthService unifiedAuthService;

    @Autowired
    private FileService  fileService;

    @Autowired
    private TaskRedisService taskredisService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    @Autowired
    private PointsService pointService;

    @Autowired
    private ShareTaskCompletionSrategy shareTaskCompletionSrategy;

    /**
     *用户参与任务 - 使用Redis原子操作优化并发问题
     * @param taskId
     * @param userId
     * @return
     */
    @Override
    @RedissonLock(prefixKey = "task:participants", key = "#taskId + '_' + #userId")
    @Transactional(rollbackFor = Exception.class)
    public Boolean participateTask(Long taskId, Long userId) {

        Task task = taskService.getById(taskId);
        validateTaskParticipation(task, userId);

        TaskRedisService.ParticipationResult redisResult = taskredisService.participateTaskAtomically(taskId, userId);
        if (!redisResult.isSuccess()) {
            throw new RuntimeException(redisResult.getMessage());
        }

        try {
            LambdaQueryWrapper<TaskParticipation> wrapper = new LambdaQueryWrapper<TaskParticipation>()
                    .eq(TaskParticipation::getTaskId, taskId)
                    .eq(TaskParticipation::getUserId, userId);

            if (count(wrapper) > 0) {
                throw AppException.ofInternal(ResponseEnum.PARTICIPATE_TASK_ALREADY);
            }
            // 更新数据库中的任务参与人数（以Redis为准）
            Integer currentParticipants = redisResult.getCurrentCount().intValue();
            task.setCurrentParticipants(currentParticipants);
            task.setUpdateTime(LocalDateTime.now());
            boolean updateSuccess = taskService.updateById(task);
            if (!updateSuccess) {
                // 数据库更新失败，需要回滚Redis操作
                rollbackRedisParticipation(taskId, userId);
                throw AppException.ofInternal();
            }

            TaskParticipation participation = new TaskParticipation();
            participation.setTaskId(taskId);
            participation.setUserId(userId);
            participation.setMerchantId(task.getMerchantId());
            participation.setParticipateTime(LocalDateTime.now());
            participation.setStatus(TaskParticipationStatusEnum.IN_PROGRESS.getCode());
            participation.setRewardPoints(task.getRewardPoints());
            participation.setCreateTime(LocalDateTime.now());
            participation.setUpdateTime(LocalDateTime.now());

            boolean saveSuccess = save(participation);
            if (!saveSuccess) {
                // 参与记录保存失败，回滚Redis和任务更新
                rollbackRedisParticipation(taskId, userId);
                throw AppException.ofInternal();
            }
            log.info("用户{}参与任务{}成功", userId, taskId);
            return true;
        } catch (RuntimeException e) {
            // 数据库操作异常，回滚Redis操作
            rollbackRedisParticipation(taskId, userId);
            if (e instanceof RuntimeException) {
                throw e;
            } else {
                log.error("用户{}参与任务{}时数据库操作异常", userId, taskId, e);
                throw AppException.ofInternal();
            }
        }
    }
    /**
     * 回滚Redis参与操作
     * @param taskId 任务ID
     * @param userId 用户ID
     */
    private void rollbackRedisParticipation(Long taskId, Long userId) {
        try {
            String countKey = "task:participants:count:" + taskId;
            String usersKey = "task:participants:users:" + taskId;

            // 减少参与人数并移除用户
            stringRedisTemplate.opsForValue().decrement(countKey);
            stringRedisTemplate.opsForSet().remove(usersKey, String.valueOf(userId));

            log.info("用户{}参与任务{}的Redis操作已回滚", userId, taskId);
        } catch (Exception rollbackException) {
            log.error("回滚用户{}参与任务{}的Redis操作失败", userId, taskId, rollbackException);
        }
    }
    /**
     * 验证任务参与条件
     */
    private void validateTaskParticipation(Task task, Long userId) {
        if (task == null) {
            throw AppException.ofInternal(ResponseEnum.TASK_NOT_EXIST);
        }

        if (task.getIsDeleted() == 1) {
            throw AppException.ofInternal(ResponseEnum.TASK_DELETED);
        }

        if (!TaskStatusEnum.RUNNING.getCode().equals(task.getStatus())) {
            throw AppException.ofInternal(ResponseEnum.TASK_END);
        }

        if (LocalDateTime.now().isAfter(task.getEndTime())) {
            throw AppException.ofInternal(ResponseEnum.TASK_END);
        }

        if (task.getCurrentParticipants() >= task.getMaxParticipants()) {
            throw AppException.ofInternal(ResponseEnum.TASK_PARTICIPANTS_FULL);
        }
    }

    @Override
    public Page<TaskListVO> getTaskList(TaskSearchParam param, Long currentUserId) {

        Long targetUserId = param.getTargetUserAccountId();

//        //是否是自己
//        boolean isViewingSelf = (targetUserId == null || currentUserId.equals(targetUserId));

        if (targetUserId == null) {
            targetUserId = currentUserId;
        }

        // 创建分页对象
        Page<TaskListVO> page = new Page<>(param.getPageNum(), param.getPageSize());

        // 执行查询
        Page<TaskListVO> result = taskMapper.selectUserTaskList(page, param, targetUserId);

        // 后处理：计算剩余时间、距离等
        List<TaskListVO> records;
        records = result.getRecords().stream()
//                .filter(vo -> isViewingSelf || isValidStatusForOthers(vo.getParticipationStatus()))
                .map(vo -> {

//                    // 看别人的任务：状态转换
//                    if (!isViewingSelf && isValidStatusForOthers(vo.getParticipationStatus())) {
//                        vo.setParticipationStatus(TaskParticipationStatusEnum.IN_PROGRESS.getCode());
//                    }

                    // 计算剩余时间
                    calculateRemainingTime(vo);

                    //任务图片
                    List<Long> taskImages = ConvertUtils.stringListToLongList(vo.getTaskImages());
                    List<SimpleFileDTO> files = fileService.getFiles(taskImages);
                    vo.setFiles(files);

                    return vo;
                }).collect(Collectors.toList());
        if(Objects.nonNull(param.getTargetUserAccountId())){
            records = records.stream()
                    .filter(vo -> isValidStatusForOthers(vo.getParticipationStatus()))
                    .collect(Collectors.toList());
        }



        result.setRecords(records);
        return result;
    }

    /**
     * 判断状态是否是看别人时的有效状态（1和2）
     */
    private boolean isValidStatusForOthers(Integer participationStatus) {
        return participationStatus.equals(TaskParticipationStatusEnum.IN_PROGRESS.getCode());
    }

    /**
     * 计算剩余时间
     */
    private void calculateRemainingTime(TaskListVO vo) {
        if (vo.getEndTime() != null && vo.getEndTime().isAfter(LocalDateTime.now())) {
            long remainingSeconds = ChronoUnit.SECONDS.between(LocalDateTime.now(), vo.getEndTime());
            vo.setRemainingTime(remainingSeconds);
            vo.setRemainingTimeDesc(formatRemainingTime(remainingSeconds));
        } else {
            vo.setRemainingTime(0L);
            vo.setRemainingTimeDesc("已结束");
        }
    }

    /**
     * 计算两点之间的距离（米）
     */
    private double calculateDistanceInMeters(double lat1, double lon1, double lat2, double lon2) {
        final double EARTH_RADIUS = 6371000; // 地球半径（米）

        double latRad1 = Math.toRadians(lat1);
        double lonRad1 = Math.toRadians(lon1);
        double latRad2 = Math.toRadians(lat2);
        double lonRad2 = Math.toRadians(lon2);

        double latDiff = latRad2 - latRad1;
        double lonDiff = lonRad2 - lonRad1;

        double a = Math.sin(latDiff / 2) * Math.sin(latDiff / 2) +
                Math.cos(latRad1) * Math.cos(latRad2) *
                        Math.sin(lonDiff / 2) * Math.sin(lonDiff / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS * c;
    }


    /**
     * 格式化距离
     */
    private String formatDistance(double distance) {
        if (distance < 1000) {
            return String.format("%.0fm", distance);
        } else {
            return String.format("%.1fkm", distance / 1000);
        }
    }

    /**
     * 格式化剩余时间
     */
    private String formatRemainingTime(long seconds) {

        long days = seconds / (24 * 3600);
        long hours = (seconds % (24 * 3600)) / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;

        if (days > 0) {
            return String.format("%dD/%dh/%dmin", days, hours, minutes);
        } else if (hours > 0) {
            return String.format("0D/%dh/%dmin", hours, minutes);
        } else {
            return String.format("0D/00h/%dmin", hours, minutes);
        }
    }





    @Override
    public TaskDetailVO getTaskDetail(Long taskId, Long currentUserId, BigDecimal userLongitude, BigDecimal userLatitude) {
        // 查询任务信息
        Task task = taskService.getById(taskId);
        if (task == null) {
            throw AppException.ofInternal(ResponseEnum.ARGUMENT_NOT_VALID);
        }
        // 查询商家信息
        Merchant merchant = unifiedAuthService.merchantByActive(task.getMerchantId());

        if (merchant == null) {
            throw AppException.ofInternal(ResponseEnum.ARGUMENT_NOT_VALID);
        }

        TaskDetailVO vo = new TaskDetailVO();

        // 设置商家信息
        vo.setMerchantName(merchant.getMerchantName());
        vo.setMerchantAddress(merchant.getAddress());
        vo.setBusinessHours(merchant.getBusinessHours());
        vo.setMerchantPhone(merchant.getPhone());
        vo.setMerchantLongitude(merchant.getLongitude());
        vo.setMerchantLatitude(merchant.getLatitude());
        vo.setMerchantDescription(merchant.getDescription());
        vo.setMerchantType(merchant.getMerchantType());
        vo.setMerchantId(merchant.getAccountId());

        // 设置商家图片
        if (StringUtils.isNotBlank(merchant.getImageFileIds())) {

            List<Long> fileIdList = Arrays.stream(merchant.getImageFileIds().split(","))
                    .filter(StringUtils::isNotBlank)
                    .map(String::trim)
                    .map(Long::valueOf)
                    .collect(Collectors.toList());
            vo.setMerchantImages(fileService.getFiles(fileIdList));
        }

        SimpleFileDTO simpleFile = fileService.getSimpleFile(Long.valueOf(merchant.getCoverImage()));
        vo.setCoverImage(simpleFile);


//        if (userLongitude != null && userLatitude != null){
//            double distance = calculateDistanceInMeters(
//                    userLongitude.doubleValue(), userLatitude.doubleValue(),
//                    merchant.getLongitude().doubleValue(), merchant.getLongitude().doubleValue()
//            );
//            vo.setDistance(distance);
//
//        }


        List<TaskDetailVO.MerchantTask> merchantTaskList = new ArrayList<>();
        List<TaskListVO> taskListVOS = taskMapper.selectUserCompletedTasksWithoutReward(currentUserId);
        //商家的任务列表
        List<TaskListVO> taskListVOList=taskMapper.selectTaskListByMerchantId(merchant.getAccountId());

        taskListVOList.addAll(taskListVOS);


        List<TaskParticipation> taskParticipations = this.lambdaQuery()
                .eq(TaskParticipation::getUserId, currentUserId)
                .list();
        Map<Long, TaskParticipation> taskParticipationMap = taskParticipations.stream()
                .collect(Collectors.toMap(TaskParticipation::getTaskId, taskParticipation -> taskParticipation
                        ,(existing, replacement) -> existing
                ));
        for (TaskListVO taskListVO : taskListVOList) {
            TaskDetailVO.MerchantTask merchantTask = new TaskDetailVO.MerchantTask();
            BeanUtils.copyProperties(taskListVO, merchantTask);
            long remainingSeconds = ChronoUnit.SECONDS.between(LocalDateTime.now(), taskListVO.getEndTime());
            merchantTask.setRemainingTimeDesc(formatRemainingTime(remainingSeconds));
            merchantTask.setRemainingTime(remainingSeconds);

            TaskParticipation participation = taskParticipationMap.get(taskListVO.getId());

            if ( !Objects.isNull(participation)) {
                //用户已经参与任务
                merchantTask.setHasParticipated(true);
                if (taskListVO.getEndTime().isBefore(LocalDateTime.now()) && Objects.equals(participation.getStatus(), TaskParticipationStatusEnum.IN_PROGRESS.getCode())){
                    merchantTask.setParticipationStatus(TaskParticipationStatusEnum.FAILED.getCode());
                    applicationEventPublisher.publishEvent(new EndUserTaskEvent(this, participation));
                }else {
                    merchantTask.setParticipationStatus(participation.getStatus());
                }
            } else {
                merchantTask.setHasParticipated(false);
                // 判断是否可以参与  任务已被抢光了
                merchantTask.setCanParticipate(taskListVO.getMaxParticipants() > taskListVO.getCurrentParticipants());
            }
            List<Long> taskImages = ConvertUtils.stringListToLongList(taskListVO.getTaskImages());
            List<SimpleFileDTO> files = fileService.getFiles(taskImages);
            merchantTask.setFiles(files);
            merchantTask.setTaskCategory(taskListVO.getTaskCategory());
            merchantTask.setTaskType(taskListVO.getTaskType());
            if (taskListVO.getId().equals(taskId)){
                merchantTaskList.add(0,merchantTask);
            }else {
                merchantTaskList.add(merchantTask);
            }

        }
        vo.setMerchantTaskList(merchantTaskList);
        return vo;
    }
    @Override
    public List<TaskListVO> getTaskListByMerchantId(TaskQueryParam taskQueryParam) {

        List<TaskListVO> taskListVOList=taskMapper.selectTaskListByMerchantId(taskQueryParam.getMerchantId());
        Long userId = unifiedAuthService.currentUserId();
        List<TaskListVO> taskListVOS = taskMapper.selectUserCompletedTasksWithoutReward(userId);

        taskListVOList.addAll(taskListVOS);

        List<TaskParticipation> taskParticipations = this.lambdaQuery()
                .eq(TaskParticipation::getUserId, userId)
                .list();
        Map<Long, TaskParticipation> taskParticipationMap = taskParticipations.stream()
                .collect(Collectors.toMap(TaskParticipation::getTaskId, taskParticipation -> taskParticipation
                        ,(existing, replacement) -> existing
                ));
        for (TaskListVO taskListVO : taskListVOList) {
            if (taskQueryParam.getUserLatitude() != null && taskQueryParam.getUserLongitude() != null){
                double distance = calculateDistanceInMeters(
                        taskQueryParam.getUserLatitude().doubleValue(), taskQueryParam.getUserLongitude().doubleValue(),
                        taskListVO.getMerchantLatitude().doubleValue(), taskListVO.getMerchantLongitude().doubleValue()
                );
                taskListVO.setDistance(distance);
            }
            long remainingSeconds = ChronoUnit.SECONDS.between(LocalDateTime.now(), taskListVO.getEndTime());
            taskListVO.setRemainingTimeDesc(formatRemainingTime(remainingSeconds));
            taskListVO.setRemainingTime(remainingSeconds);

            TaskParticipation participation = taskParticipationMap.get(taskListVO.getId());

            if ( !Objects.isNull(participation)) {
                //用户已经参与任务
                taskListVO.setHasParticipated(true);
                if (taskListVO.getEndTime().isBefore(LocalDateTime.now()) && Objects.equals(participation.getStatus(), TaskParticipationStatusEnum.IN_PROGRESS.getCode())){
                    taskListVO.setParticipationStatus(TaskParticipationStatusEnum.FAILED.getCode());
                    applicationEventPublisher.publishEvent(new EndUserTaskEvent(this, participation));
                }else {
                    taskListVO.setParticipationStatus(participation.getStatus());
                }
            } else {
                taskListVO.setHasParticipated(false);
                // 判断是否可以参与  任务已被抢光了
                taskListVO.setCanParticipate(taskListVO.getMaxParticipants() > taskListVO.getCurrentParticipants());
            }
            List<Long> taskImages = ConvertUtils.stringListToLongList(taskListVO.getTaskImages());
            List<SimpleFileDTO> files = fileService.getFiles(taskImages);
            taskListVO.setFiles(files);

        }

        return taskListVOList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer updateExpiredTaskStatus() {
        List<Task> taskList = taskService.lambdaQuery()
                .eq(Task::getStatus, TaskStatusEnum.RUNNING.getCode())
                .le(Task::getEndTime, LocalDateTime.now().minusMinutes(1))  // 当前时间减去1分钟
                .list();
        if (taskList.isEmpty()) {
            return 0;
        }
        List<Long> taskIds = taskList.stream().map(Task::getId).collect(Collectors.toList());
        taskService.lambdaUpdate().set(Task::getStatus, TaskStatusEnum.ENDED.getCode()).in(Task::getId, taskIds).update();
        this.lambdaUpdate().set(TaskParticipation::getStatus, TaskParticipationStatusEnum.FAILED.getCode()).in(TaskParticipation::getTaskId, taskIds).update();
        if (!CollectionUtils.isEmpty(taskList)){

            for (Task task : taskList) {

                TaskTypeEnum taskType = TaskTypeEnum.valueOf(task.getTaskType());
                if (taskType.isNeedPoints()) {
                    BigDecimal thawingPoints = getThawingPoints(task);

                    pointService.releaseLockedPoints(task.getMerchantId(), thawingPoints, task.getId(), task.getTaskTitle());
                }


            }
        }
        return taskIds.size();
    }

    @NotNull
    private static BigDecimal getThawingPoints(Task task) {
        BigDecimal thawingPoints;
        if(1 == task.getIsDeleted()){

            //当前参与人数
            Integer currentParticipants = task.getCurrentParticipants();
            currentParticipants = currentParticipants - task.getCompletedParticipants();
            Integer rewardPoints = task.getRewardPoints();
            thawingPoints = BigDecimal.valueOf(currentParticipants)
                    .multiply(BigDecimal.valueOf(rewardPoints));

        }else {
            thawingPoints = BigDecimal.valueOf(task.getRewardPoints())
                    .multiply(BigDecimal.valueOf(task.getMaxParticipants())).subtract(BigDecimal.valueOf(task.getTotalRewardGiven()));
        }
        return thawingPoints;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void receiveReward(TaskParam param, Long userId) {


        Task task = taskService.getById(param.getTaskId());

        TaskParticipation participation = this.lambdaQuery().eq(TaskParticipation::getTaskId, param.getTaskId())
                .eq(TaskParticipation::getUserId, userId).one();
        if (participation == null || !Objects.equals(participation.getStatus(), TaskParticipationStatusEnum.REWARD_CLAIMABLE.getCode())) {
            throw AppException.ofInternal(ResponseEnum.ARGUMENT_NOT_VALID);
        }
        PointsChangeMessage pointsChangeMessageMer = PointsChangeMessage.builder()
                .userId(userId)
                .pointsChange(BigDecimal.valueOf(task.getRewardPoints()))
                .recordType(PointsRecordTypeEnum.USER_TASK_EARN.getCode())
                .sourceType(PointsSourceTypeEnum.TASK.getCode())
                .sourceId(param.getTaskId())
                .title("任务获得")
                .description("完成任务领取奖励")
                .operationType(PointsOperationTypeEnum.ADD.getCode())
                .build();
        pointService.addPoints(pointsChangeMessageMer);

        participation.setStatus(TaskParticipationStatusEnum.COMPLETED.getCode());
        this.updateById(participation);

    }

    @Override
    public void handleTaskCompletion(Long userId, Long taskId) {
        try {
            // 查询任务参与记录
            LambdaQueryWrapper<TaskParticipation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(TaskParticipation::getUserId, userId)
                    .eq(TaskParticipation::getTaskId, taskId)
                    .eq(TaskParticipation::getStatus, 1);

            TaskParticipation participation = this.getOne(wrapper);
            if (participation != null) {
                // 更新参与记录状态为已完成
                participation.setStatus(2); // 2-任务完成待领奖励
                participation.setCompleteTime(LocalDateTime.now());
                this.updateById(participation);

                // 更新任务的完成人数
                taskService.incrementCompletedParticipants(taskId,userId);

                log.info("任务完成处理成功 - 用户：{}，任务：{}", userId, taskId);
            }

        } catch (Exception e) {
            log.error("处理任务完成时发生异常", e);
        }
    }

    @Override
    public ShareVO shareTask(TaskParam param, Long userId) {
        ShareVO shareVO = new ShareVO();
        //1、根据平台执行分享
        String shareResult = executeShare(param, userId);
        shareVO.setShareUrl(shareResult);


        return shareVO;
    }

    /**
     * 执行具体平台的分享
     */
    private String executeShare(TaskParam param, Long userId) {
        switch (param.getPlatform().toLowerCase()) {
            case "twitter":
                return shareTaskCompletionSrategy.shareToTwitter(param, userId);
            case "instagram":
                return shareTaskCompletionSrategy.shareToInstagram(param, userId);
            default:
                throw new IllegalArgumentException("不支持的分享平台: " + param.getPlatform());
        }
    }
}
