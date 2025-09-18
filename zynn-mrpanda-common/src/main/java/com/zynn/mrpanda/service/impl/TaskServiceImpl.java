package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.common.contentaudit.AliyunContentAuditUtil;
import com.zynn.mrpanda.common.enums.*;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.lock.RedissonLock;
import com.zynn.mrpanda.common.util.ConvertUtils;
import com.zynn.mrpanda.common.util.DateUtil;
import com.zynn.mrpanda.dao.mapper.TaskMapper;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import com.zynn.mrpanda.model.entity.Merchant;
import com.zynn.mrpanda.model.entity.Task;
import com.zynn.mrpanda.model.mq.PointsChangeMessage;
import com.zynn.mrpanda.model.param.MerchantTaskQueryParam;
import com.zynn.mrpanda.model.param.PublishTaskParam;
import com.zynn.mrpanda.model.param.TaskSearchParam;
import com.zynn.mrpanda.model.vo.MerchantTaskListVO;
import com.zynn.mrpanda.model.vo.MerchantTaskPageVO;
import com.zynn.mrpanda.model.vo.TaskListVO;
import com.zynn.mrpanda.service.FileService;
import com.zynn.mrpanda.service.PointsService;
import com.zynn.mrpanda.service.TaskService;
import com.zynn.mrpanda.service.UnifiedAuthService;
import com.zynn.mrpanda.service.task.TaskRedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 任务服务实现类
 */
@Slf4j
@Service
public class TaskServiceImpl  extends ServiceImpl<TaskMapper, Task> implements TaskService {

    @Resource
    private UnifiedAuthService unifiedAuthService;

    @Resource
    private PointsService pointsService;

    @Resource
    private TaskMapper taskMapper;

    @Resource
    private TaskRedisService taskRedisService;

    @Resource
    private FileService fileService;

    @Resource
    private AliyunContentAuditUtil aliyunContentAuditUtil;

    //华为云url
    private static final String HW_URL = "xxxxxxx/";

    @Override
    public Boolean publishTask(PublishTaskParam param) {
        Merchant merchant = unifiedAuthService.merchantByActive(null);
        if (Objects.isNull(merchant)){
            throw AppException.ofInternal(ResponseEnum.ARGUMENT_NOT_VALID);
        }

        if(Objects.equals(merchant.getAuditStatus(), AuditStatusEnum.WAIT_AUDIT.getCode())){
            throw AppException.ofInternal(ResponseEnum.MERCHANT_NOT_FILL_INFO);
        }

        TaskTypeEnum taskType = TaskTypeEnum.valueOf(param.getTaskType());
        if (taskType.isNeedPoints()) {
            // 计算任务预算总积分
            BigDecimal totalBudget = BigDecimal.valueOf(param.getRewardPoints())
                    .multiply(BigDecimal.valueOf(param.getMaxParticipants()));
            boolean isSufficient = pointsService.checkPointsSufficient(merchant.getAccountId(), totalBudget);
            if (!isSufficient){
                throw AppException.ofInternal(ResponseEnum.INSUFFICIENT_POINTS);
            }
        }



        Task task = new Task();
        BeanUtils.copyProperties(param, task);
        task.setMerchantId(merchant.getAccountId());
        task.setCurrentParticipants(0);
        task.setCompletedParticipants(0);
        task.setTotalRewardGiven(0);
        task.setStartTime(LocalDateTime.now());
        task.setEndTime(LocalDateTime.now().plusSeconds(param.getTaskDuration()));

        task.setIsDeleted(0);
        task.setCreateTime(LocalDateTime.now());
        task.setUpdateTime(LocalDateTime.now());
        task.setProductId(param.getProductId());
        task.setProductQuantity(param.getProductQuantity());

        SimpleFileDTO coverFile = fileService.getSimpleFile(param.getTaskImages());
        if (coverFile != null){
            String serverPath = coverFile.getServerPath();
            //实时审核
            AliyunContentAuditUtil.AuditResult auditResult = aliyunContentAuditUtil.scanImage(HW_URL + serverPath, null);
            if (auditResult.isFailed()) {
                throw AppException.ofInternal(ResponseEnum.IMAGE_AUDIT_FAIL);
            }
            task.setTaskImages(String.valueOf(param.getTaskImages()));
        }
        task.setStatus(TaskStatusEnum.RUNNING.getCode());

        save(task);

        // 根据任务类型判断是否需要锁定积分
        boolean res = true;
        if (taskType.isNeedPoints()) {
            BigDecimal totalBudget = BigDecimal.valueOf(param.getRewardPoints())
                    .multiply(BigDecimal.valueOf(param.getMaxParticipants()));
            res = pointsService.lockPointsForTask(merchant.getAccountId(), totalBudget, task.getId(), task.getTaskTitle());
        }


        // 初始化任务参与数据到Redis
        try {
            taskRedisService.initTaskParticipationData(task.getId(), param.getMaxParticipants(), task.getEndTime());
            log.info("任务{}的Redis参与数据初始化成功", task.getId());
        } catch (Exception e) {
            log.error("任务{}的Redis参与数据初始化失败，但任务已保存", task.getId(), e);

        }
        log.info("商家{}发布任务成功，任务ID：{}", merchant.getAccountId(), task.getId());
        return res;
    }

    @Override
    public int updateExpiredTasks() {
        return taskMapper.updateExpiredTasks();
    }

    @Override
    public MerchantTaskPageVO getMerchantTaskList(MerchantTaskQueryParam param) {

        // 创建分页对象
        Page<MerchantTaskListVO> page = new Page<>(param.getPageNum(), param.getPageSize());

        // 查询数据
        Page<MerchantTaskListVO> merchantTaskListVOPage = taskMapper.selectMerchantTaskList(page, param);
        merchantTaskListVOPage.getRecords().forEach(vo -> {
            Long taskDuration = vo.getTaskDuration();
            vo.setRemainingTime(DateUtil.formatRemainingTime(taskDuration));
        });

        Integer runningTaskNum = taskMapper.countRunningTasks(param.getMerchantId());
        Integer totalTaskNum = taskMapper.countTotalTasks(param.getMerchantId());


        return MerchantTaskPageVO.build(merchantTaskListVOPage, runningTaskNum, totalTaskNum);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteTask(List<Long> taskIds, Long merchantId) {

        for (Long taskId : taskIds) {
            try {
                // 查询任务是否存在且属于当前商家
                Task task = this.lambdaQuery()
                        .eq(Task::getId, taskId)
                        .eq(Task::getMerchantId, merchantId)
                        .eq(Task::getIsDeleted, 0)
                        .one();
                taskRedisService.cleanTaskData(taskId);
                if (task == null) {
                    throw AppException.ofInternal(ResponseEnum.ARGUMENT_NOT_VALID);
                }
                // 逻辑删除
                task.setIsDeleted(1);
                task.setUpdateTime(LocalDateTime.now());
                this.updateById(task);
                TaskTypeEnum taskType = TaskTypeEnum.valueOf(task.getTaskType());
                if (taskType.isNeedPoints()) {
                    // 释放总冻结-参与任务的积分
                    int remainingParticipants = task.getMaxParticipants() - task.getCurrentParticipants();

                    BigDecimal totalBudget = BigDecimal.valueOf(task.getRewardPoints())
                            .multiply(BigDecimal.valueOf(remainingParticipants));

                    pointsService.releaseLockedPoints(merchantId, totalBudget, taskId, task.getTaskTitle());
                }

            } catch (AppException e) {
                log.error("删除任务失败{taskId},{}",taskId, e);
            }

        }
        return true;
    }


    @Override
    @RedissonLock(key = "#taskId", waitTime = 1, unit = TimeUnit.MINUTES)
    @Transactional(rollbackFor = Exception.class)
    public void incrementCompletedParticipants(Long taskId, Long userId) {
        Task task = this.lambdaQuery().eq(Task::getId, taskId).one();

       task.setCompletedParticipants(task.getCompletedParticipants() + 1);
       task.setTotalRewardGiven(task.getTotalRewardGiven()+task.getRewardPoints());

        boolean res = this.updateById(task);

        if (res){
            PointsChangeMessage message = PointsChangeMessage.builder()
                    .userId(task.getMerchantId())
                    .pointsChange(BigDecimal.valueOf(task.getRewardPoints()))
                    .recordType(PointsRecordTypeEnum.MERCHANT_TASK_DEDUCT.getCode())
                    .sourceType(PointsSourceTypeEnum.TASK.getCode())
                    .sourceId(task.getId())
                    .title("商家任务扣除冻结")
                    .operationType(PointsOperationTypeEnum.DEDUCT_FREEZE.getCode())
                    .build();
            pointsService.deductFrozenPoints(message);
        }

    }

    /**
     * 用户侧查看更多任务列表
     * @param param
     * @param
     * @return
     */
    @Override
    public Page<TaskListVO> getTaskList(TaskSearchParam param) {
        // 创建分页对象
        Page<TaskListVO> page = new Page<>(param.getPageNum(), param.getPageSize());

        // 执行查询
        Page<TaskListVO> result = taskMapper.selectTaskList(page,param);

        // 后处理：计算剩余时间、距离等
        List<TaskListVO> records = result.getRecords().stream().map(vo -> {
            // 计算剩余时间
            calculateRemainingTime(vo);

                        // 计算距离
            calculateDistance(vo, param);

            //任务图片
            List<Long> taskImages = ConvertUtils.stringListToLongList(vo.getTaskImages());
            List<SimpleFileDTO> files = fileService.getFiles(taskImages);
            vo.setFiles(files);

            return vo;
        }).collect(Collectors.toList());

        // 如果按距离排序，需要重新排序
        if ("distance".equals(param.getOrderBy()) && param.getUserLongitude() != null && param.getUserLatitude() != null) {
            records = records.stream()
                    .filter(vo -> vo.getDistance() != null)
                    .sorted((a, b) -> {
                        if ("asc".equals(param.getOrderType())) {
                            return Double.compare(a.getDistance(), b.getDistance());
                        } else {
                            return Double.compare(b.getDistance(), a.getDistance());
                        }
                    })
                    .collect(Collectors.toList());
        }

        result.setRecords(records);
        return result;
    }
    /**
     * 计算剩余时间
     */
    private void calculateRemainingTime(TaskListVO vo) {
        if (vo.getEndTime() != null && vo.getEndTime().isAfter(LocalDateTime.now())) {
            long remainingSeconds = ChronoUnit.SECONDS.between(LocalDateTime.now(), vo.getEndTime());
            vo.setRemainingTime(remainingSeconds);
            vo.setRemainingTimeDesc(DateUtil.formatRemainingTime(remainingSeconds));
        } else {
            vo.setRemainingTime(0L);
            vo.setRemainingTimeDesc("已结束");
        }
    }
    /**
     * 计算距离
     */
    private void calculateDistance(TaskListVO vo, TaskSearchParam param) {
        if (param.getUserLongitude() != null && param.getUserLatitude() != null &&
                vo.getMerchantLongitude() != null && vo.getMerchantLatitude() != null) {

            double distance = calculateDistanceInMeters(
                    param.getUserLatitude().doubleValue(), param.getUserLongitude().doubleValue(),
                    vo.getMerchantLatitude().doubleValue(), vo.getMerchantLongitude().doubleValue()
            );

            vo.setDistance(distance);
            vo.setDistanceDesc(formatDistance(distance));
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

    @Override
    @Cacheable(cacheNames = "zynn-mrpanda:task", key = "#id")
    public Task getById(Serializable id) {
        return super.getById(id);
    }
}
