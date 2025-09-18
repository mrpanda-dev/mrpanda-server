package com.zynn.mrpanda.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zynn.mrpanda.common.consts.ExhibitionMultilingualConsts;
import com.zynn.mrpanda.common.enums.PointsOperationTypeEnum;
import com.zynn.mrpanda.common.enums.PointsRecordTypeEnum;
import com.zynn.mrpanda.common.enums.PointsSourceTypeEnum;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.lock.RedissonLock;
import com.zynn.mrpanda.common.util.AesUtil;
import com.zynn.mrpanda.dao.mapper.ActivityAreaMapper;
import com.zynn.mrpanda.dao.mapper.ActivitySessionMapper;
import com.zynn.mrpanda.dao.mapper.UserActivityRecordMapper;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import com.zynn.mrpanda.model.entity.ActivityArea;
import com.zynn.mrpanda.model.entity.ActivitySession;
import com.zynn.mrpanda.model.entity.UserActivityRecord;
import com.zynn.mrpanda.model.entity.UserActivityRoundRecord;
import com.zynn.mrpanda.model.mq.PointsChangeMessage;
import com.zynn.mrpanda.model.param.GameParam;
import com.zynn.mrpanda.model.vo.GameVO;
import com.zynn.mrpanda.model.vo.activity.ActivityAreaVO;
import com.zynn.mrpanda.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
/**
 * @author caibq
 * @date 2025/7/25
 * @description:
 */
@Service
@Slf4j
public class Game2ServiceImpl implements Game2Service {
    @Resource
    private ActivitySessionMapper activitySessionMapper;
    @Resource
    private UserActivityRecordMapper userActivityRecordMapper;
    @Resource
    private ActivityAreaMapper activityAreaMapper;
    @Resource
    private UnifiedAuthService unifiedAuthService;
    @Resource
    private UserActivityRoundRecordService userActivityRoundRecordService;
    @Resource
    private FileService fileService;
    @Resource
    private PointsService pointsService;
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean enterGame(Long userId, Long sessionId) {
        // 检查场次是否存在且在进行中
        ActivitySession session = activitySessionMapper.selectById(sessionId);
        Date now = new Date();

        if (now.before(session.getStartTime())) {
            throw AppException.ofInternal(ResponseEnum.GAME_NOT_START);
        }

        if (now.after(session.getEndTime())) {
            throw AppException.ofInternal(ResponseEnum.GAME_END);
        }

        LambdaQueryWrapper<UserActivityRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserActivityRecord::getUserId, userId)
                .eq(UserActivityRecord::getSessionId, sessionId)
                .eq(UserActivityRecord::getIsDeleted, 0);
        UserActivityRecord record = userActivityRecordMapper.selectOne(queryWrapper);

        if (Objects.isNull(record)) {
            record = new UserActivityRecord();
            record.setUserId(userId);
            record.setActivityId(session.getActivityId());
            record.setSessionId(sessionId);
            record.setStatus(0);
            record.setEnterTime(now);
            record.setCreateTime(now);
            record.setUpdateTime(now);
            record.setIsDeleted(0);
            userActivityRecordMapper.insert(record);

        }else {
            if (record.getStatus()==2){
                throw AppException.ofInternal(ResponseEnum.REPAIR_COMPLETE);
            }
        }

        return true;
    }

    @Override
    public List<ActivityAreaVO> getGameAreas(Long sessionId) {
        Long userId = unifiedAuthService.currentUserId();
        List<ActivityAreaVO>  areas=activityAreaMapper.selectAreaList(sessionId,userId);
        for (ActivityAreaVO areaVO : areas) {
            Long areaId = areaVO.getId();
            String language = LocaleContextHolder.getLocale().toString();
            if (ObjectUtil.equals("zh_TW", language)){
                areaVO.setName(ExhibitionMultilingualConsts.getExhibitionName("zh_TW", String.valueOf(areaId)));
                areaVO.setAddress(ExhibitionMultilingualConsts.getExhibitionAddress("zh_TW", String.valueOf(areaId)));
            } else if (ObjectUtil.equals("en_US",language)){
                areaVO.setName(ExhibitionMultilingualConsts.getExhibitionName("en_US", String.valueOf(areaId)));
                areaVO.setAddress(ExhibitionMultilingualConsts.getExhibitionAddress("en_US", String.valueOf(areaId)));
            }else {
                areaVO.setName(ExhibitionMultilingualConsts.getExhibitionName("zh_CN", String.valueOf(areaId)));
                areaVO.setAddress(ExhibitionMultilingualConsts.getExhibitionAddress("zh_CN", String.valueOf(areaId)));
            }
        }

        return areas;
    }

    @Override
    @RedissonLock(prefixKey = "game2_user_lock_lock" ,key = "#userId")
    public GameVO lockUserLocation(Long userId, GameParam param) {
        String data = param.getData();

        String decrypt = AesUtil.decrypt(data);

        if (!JSONUtil.isTypeJSON(decrypt)) {
            throw AppException.ofInternal(ResponseEnum.ARGUMENT_NOT_VALID);
        }

        // 解析JSON
        JSONObject jsonObject = JSONUtil.parseObj(decrypt);

        // 获取值并验证
        Long sessionId = jsonObject.getLong("sessionId");
        Long areaId = jsonObject.getLong("areaId");
        GameVO gameVO = new GameVO();
        if (sessionId == null || areaId == null ){
            throw AppException.ofInternal(ResponseEnum.ARGUMENT_NOT_VALID);
        }

        ActivitySession activitySession = activitySessionMapper.selectById(sessionId);
        ActivityArea activityArea = activityAreaMapper.selectById(areaId);
        if (activitySession == null || activityArea == null){
            throw AppException.ofInternal(ResponseEnum.ARGUMENT_NOT_VALID);
        }

        Date startTime = activitySession.getStartTime();
        Date endTime = activitySession.getEndTime();
        Date now = new Date();
        if (now.before(startTime) || now.after(endTime)) {
            throw AppException.ofInternal(ResponseEnum.GAME_NOT_START);
        }
        List<UserActivityRoundRecord> list = userActivityRoundRecordService.lambdaQuery()
                .eq(UserActivityRoundRecord::getUserId, userId)
                .eq(UserActivityRoundRecord::getSessionId, sessionId)
                .eq(UserActivityRoundRecord::getAreaId, areaId)
                .list();
        if (!CollectionUtils.isEmpty(list)){
            return null;
        }

        UserActivityRoundRecord userActivityRoundRecord = new UserActivityRoundRecord();
        userActivityRoundRecord.setUserId(userId);
        userActivityRoundRecord.setActivityId(activitySession.getActivityId());
        userActivityRoundRecord.setSessionId(sessionId);
        userActivityRoundRecord.setAreaId(areaId);
        userActivityRoundRecord.setLockTime(now);
        userActivityRoundRecord.setRoundStatus(1);
        userActivityRoundRecord.setCreateTime(now);
        userActivityRoundRecord.setUpdateTime(now);
        userActivityRoundRecord.setIsDeleted(0);
        userActivityRoundRecordService.save(userActivityRoundRecord);

        List<UserActivityRoundRecord> successList = userActivityRoundRecordService.lambdaQuery()
                .eq(UserActivityRoundRecord::getUserId, userId)
                .eq(UserActivityRoundRecord::getSessionId, sessionId)
                .list();
        Integer lockNum = activitySession.getLockNum();
        if (successList.size()==lockNum){
            //查询今天参与的游戏   enter_time 2025-07-16 18:12:41
            LocalDateTime todayStart = LocalDate.now().atStartOfDay();
            LocalDateTime tomorrowStart = todayStart.plusDays(1);

            Date startDate = Date.from(todayStart.atZone(ZoneId.systemDefault()).toInstant());
            Date endDate = Date.from(tomorrowStart.atZone(ZoneId.systemDefault()).toInstant());

            LambdaQueryWrapper<UserActivityRecord> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.ge(UserActivityRecord::getEnterTime, startDate)
                    .lt(UserActivityRecord::getEnterTime, endDate)
                    .eq(UserActivityRecord::getIsDeleted, 0)
                    .eq(UserActivityRecord::getUserId, userId)
                     .eq(UserActivityRecord::getEarnedPoints, 1)
                    .orderByDesc(UserActivityRecord::getEnterTime);

            UserActivityRecord userActivityRecord = userActivityRecordMapper.selectOne(queryWrapper);

            gameVO.setSessionDate(activitySession.getSessionDate());
            gameVO.setStartTime(activitySession.getStartTime());
            gameVO.setEndTime(activitySession.getEndTime());
            gameVO.setSessionSort(activitySession.getSort());
            gameVO.setIsFinished(true);
            if (userActivityRecord != null){
                gameVO.setIsReward(true);
                //得过奖励获胜游戏获胜
                LambdaUpdateWrapper<UserActivityRecord> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(UserActivityRecord::getUserId, userId)
                        .eq(UserActivityRecord::getSessionId, sessionId)
                        .set(UserActivityRecord::getStatus, 2);
                userActivityRecordMapper.update(null, updateWrapper);
                return gameVO;
            }
            //游戏获胜
            LambdaUpdateWrapper<UserActivityRecord> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(UserActivityRecord::getUserId, userId)
                    .eq(UserActivityRecord::getSessionId, sessionId)
                    .set(UserActivityRecord::getStatus, 2)
                    .set(UserActivityRecord::getEarnedPoints,1);
            PointsChangeMessage pointsChangeMessage = PointsChangeMessage.builder()
                    .userId(userId)
                    .pointsChange(BigDecimal.valueOf(100))
                    .recordType(PointsRecordTypeEnum.ACTIVITY_GAME_EARN.getCode())
                    .sourceType(PointsSourceTypeEnum.GAME.getCode())
                    .sourceId(param.getSessionId())
                    .title("用户完成游戏获得积分奖励")
                    .description("用户完成游戏获得积分奖励")
                    .operationType(PointsOperationTypeEnum.ADD.getCode())
                    .build();

            pointsService.addPoints(pointsChangeMessage);

            userActivityRecordMapper.update(null, updateWrapper);

        }

        return gameVO;
    }

    @Override
    public ActivityAreaVO getAreaById(Long areaId, Long sessionId) {
        ActivityArea activityArea = activityAreaMapper.selectById(areaId);
        ActivityAreaVO activityAreaVO = new ActivityAreaVO();
        activityAreaVO.setName(activityArea.getName());
        activityAreaVO.setAddress(activityArea.getAddress());

        String language = LocaleContextHolder.getLocale().toString();
        if (ObjectUtil.equals("zh_TW", language)){
            activityAreaVO.setName(ExhibitionMultilingualConsts.getExhibitionName("zh_TW", String.valueOf(areaId)));
            activityAreaVO.setAddress(ExhibitionMultilingualConsts.getExhibitionAddress("zh_TW", String.valueOf(areaId)));
        } else if (ObjectUtil.equals("en_US",language)){
            activityAreaVO.setName(ExhibitionMultilingualConsts.getExhibitionName("en_US", String.valueOf(areaId)));
            activityAreaVO.setAddress(ExhibitionMultilingualConsts.getExhibitionAddress("en_US", String.valueOf(areaId)));
        }else {
            activityAreaVO.setName(ExhibitionMultilingualConsts.getExhibitionName("zh_CN", String.valueOf(areaId)));
            activityAreaVO.setAddress(ExhibitionMultilingualConsts.getExhibitionAddress("zh_CN", String.valueOf(areaId)));
        }

        String headerImage = activityArea.getHeaderImage();
        if (StringUtils.isNotBlank(headerImage)){
            SimpleFileDTO simpleFile = fileService.getSimpleFile(Long.valueOf(headerImage));
            activityAreaVO.setAreaImage(simpleFile);
        }
        Long userId = unifiedAuthService.currentUserId();
        UserActivityRoundRecord one = userActivityRoundRecordService.lambdaQuery().eq(UserActivityRoundRecord::getUserId, userId).eq(UserActivityRoundRecord::getSessionId, sessionId).eq(UserActivityRoundRecord::getAreaId, areaId).one();
        if (one != null){
            activityAreaVO.setIsRepair(true);
        }
        return activityAreaVO;
    }

    @Override
    public GameVO getUserSessionInfo(Long sessionId) {
        GameVO gameVO = new GameVO();
        ActivitySession activitySession = activitySessionMapper.selectById(sessionId);
        Date sessionDate = activitySession.getSessionDate();
        gameVO.setSessionTimeFormat(sessionDate != null ?
                cn.hutool.core.date.DateUtil.format(sessionDate, "yyyy-MM-dd") : null);
        Date startTime = activitySession.getStartTime();
        Date endTime = activitySession.getEndTime();
        if (startTime != null && endTime != null) {
            java.text.SimpleDateFormat ampmFormat = new java.text.SimpleDateFormat("a", java.util.Locale.ENGLISH);
            java.text.SimpleDateFormat timeFormat = new java.text.SimpleDateFormat("h:mm", java.util.Locale.ENGLISH);
            String startAmpm = ampmFormat.format(startTime);
            String startTimeStr = timeFormat.format(startTime).toLowerCase();
            String startFormatted = startAmpm + startTimeStr;
            String endAmpm = ampmFormat.format(endTime);
            String endTimeStr = timeFormat.format(endTime).toLowerCase();
            String endFormatted = endAmpm + endTimeStr;
            gameVO.setTimeRange(startFormatted + "-" + endFormatted);
        }
        gameVO.setSessionSort(activitySession.getSort());
        gameVO.setIsFinished(true);
        gameVO.setIsReward(true);
        return gameVO;
    }

    @Override
    public Boolean isGetReward(Long userId) {

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime tomorrowStart = todayStart.plusDays(1);

        Date startDate = Date.from(todayStart.atZone(ZoneId.systemDefault()).toInstant());
        Date endDate = Date.from(tomorrowStart.atZone(ZoneId.systemDefault()).toInstant());

        LambdaQueryWrapper<UserActivityRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserActivityRecord::getUserId, userId)
                .ge(UserActivityRecord::getCreateTime, startDate)
                .lt(UserActivityRecord::getCreateTime, endDate)
                .ne(UserActivityRecord::getEarnedPoints, 0)  // earned_points != 0
                .eq(UserActivityRecord::getIsDeleted, 0)
                .orderByDesc(UserActivityRecord::getCreateTime)
                .last("LIMIT 1");


        UserActivityRecord record = userActivityRecordMapper.selectOne(queryWrapper);

        return record != null;
    }

    public static void main(String[] args) {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime tomorrowStart = todayStart.plusDays(1);

        Date startDate = Date.from(todayStart.atZone(ZoneId.systemDefault()).toInstant());
        Date endDate = Date.from(tomorrowStart.atZone(ZoneId.systemDefault()).toInstant());

    }
}
