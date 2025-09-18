package com.zynn.mrpanda.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.lock.RedissonLock;
import com.zynn.mrpanda.common.util.CacheUtil;
import com.zynn.mrpanda.dao.mapper.*;
import com.zynn.mrpanda.model.dto.GameDTO;
import com.zynn.mrpanda.model.dto.UserGameStatusDTO;
import com.zynn.mrpanda.model.entity.*;
import com.zynn.mrpanda.model.param.GameParam;
import com.zynn.mrpanda.model.param.RewardVoucherParam;
import com.zynn.mrpanda.model.vo.activity.ActivityAreaVO;
import com.zynn.mrpanda.model.vo.RoundAreaVO;
import com.zynn.mrpanda.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 游戏服务实现类
 */
@Service
@Slf4j
public class GameServiceImpl implements GameService {


    @Resource
    private ActivitySessionMapper activitySessionMapper;

    @Resource
    private ActivityAreaMapper activityAreaMapper;

    @Resource
    private UserActivityRecordMapper userActivityRecordMapper;

    @Resource
    private RewardVoucherService rewardVoucherService;

    @Resource
    private GameRoundConfigMapper gameRoundConfigMapper;

    @Resource
    private SessionEliminationMapper sessionEliminationMapper;

    @Resource
    private UserActivityRoundRecordService userActivityRoundRecordService;

    @Resource
    private IconMappingService iconMappingService;

    @Resource
    private CacheUtil cacheUtil;




    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean enterGame(Long userId, Long sessionId) {
        // 检查场次是否存在且在进行中
        ActivitySession session = activitySessionMapper.selectById(sessionId);
        if (session == null || session.getIsDeleted() == 1) {
            throw AppException.ofInternal(ResponseEnum.GAME_SESSION_NOT_EXIST);
        }
        Date now = new Date();

        if (now.before(session.getStartTime())) {
            throw AppException.ofInternal(ResponseEnum.GAME_NOT_START);
        }

        long diffTime = now.getTime() - session.getStartTime().getTime();
        if (diffTime > 5 * 60 * 1000) {
            throw AppException.ofInternal(ResponseEnum.GAME_START_TIME_OVER);
        }

        if (now.after(session.getEndTime())) {
            throw AppException.ofInternal(ResponseEnum.GAME_END);
        }

        // 检查用户是否已经进入过该场次游戏
        LambdaQueryWrapper<UserActivityRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserActivityRecord::getUserId, userId)
                .eq(UserActivityRecord::getSessionId, sessionId)
                .eq(UserActivityRecord::getIsDeleted, 0);
        UserActivityRecord record = userActivityRecordMapper.selectOne(queryWrapper);

        if (Objects.isNull(record)) {
            // 创建新的游戏记录
            record = new UserActivityRecord();
            record.setUserId(userId);
            record.setActivityId(session.getActivityId());
            record.setSessionId(sessionId);
            record.setStatus(0); // 状态：进行中
            record.setEnterTime(now);
            record.setCreateTime(now);
            record.setUpdateTime(now);
            record.setIsDeleted(0);
            userActivityRecordMapper.insert(record);

        }
        return true;
    }

    /**
     * 获取游戏的区域列表
     * @param sessionId 场次ID
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ActivityAreaVO> getGameAreas(Long sessionId) {
        // 缓存场次信息
        String sessionKey = RedisConsts.ActivityEnum.ACTIVITY_SESSION_KEY.getKey() + sessionId;
        ActivitySession session = cacheUtil.getCachedData(sessionKey, ActivitySession.class,
                () -> activitySessionMapper.selectById(sessionId), 72);

        if (session == null) {
            throw AppException.ofInternal();
        }

        //查询当前时间下的可选区域区域列表
        List<GameDTO> roundAreas = gameRoundConfigMapper.selectRoundAreas(sessionId);
        if (roundAreas.isEmpty()){
            return null;
        }
        // 随机分配比编号
        assignAreaNumbers(roundAreas);
        for (GameDTO roundArea : roundAreas) {
            IconMapping iconMapping = iconMappingService.getByCode(roundArea.getAreaNumber());
            roundArea.setIconUrl(iconMapping.getIconUrl());
        }
        return BeanUtil.copyToList(roundAreas, ActivityAreaVO.class);
    }

    /**
     * 前提条件 一轮结束就调接口   1、检查用户打卡时间有没有在 最近结束的一轮中，没有则直接淘汰，并获取那一轮的猎杀区域编号 楼层号
     * @param userId     用户ID
     * @param sessionId  场次ID
     * @param activityId
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserGameStatusDTO getUserGameStatus(Long userId, Long sessionId, Long activityId) {
        //最近一次猎杀的区域 包含轮数
        RoundAreaVO roundAreaVO = activityAreaMapper.selectAndProcessCurrentRoundArea();
        Long killAreaId = roundAreaVO.getKillAreaId();

        LambdaQueryWrapper<UserActivityRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserActivityRecord::getSessionId, sessionId)
                .eq(UserActivityRecord::getUserId, userId)
                .eq(UserActivityRecord::getActivityId, activityId)
                .eq(UserActivityRecord::getIsDeleted, 0);

        List<UserActivityRecord> userActivityRecords = userActivityRecordMapper.selectList(queryWrapper);
        if (userActivityRecords.isEmpty()){
            throw AppException.ofInternal(ResponseEnum.USER_NOT_PARTICIPATE_GAME);
        }
        //用户当前场次定位的位置
        UserActivityRecord record = userActivityRecords.get(0);
        // 判断用户状态淘汰  一轮结束没进行打卡直接淘汰
        if (record.getStatus()==1){
            throw AppException.ofInternal(ResponseEnum.USER_ELIMINATED);
        }

        UserGameStatusDTO gameStatus = new UserGameStatusDTO();
        BeanUtils.copyProperties(record, gameStatus);

        UserActivityRoundRecord userActivityRoundRecordlast = userActivityRoundRecordService.lambdaQuery()
                .eq(UserActivityRoundRecord::getUserId, userId)
                .eq(UserActivityRoundRecord::getSessionId, sessionId)
                .eq(UserActivityRoundRecord::getGameRound, roundAreaVO.getGameRound())
                .one();
        long roundCount = userActivityRoundRecordService.lambdaQuery()
                .eq(UserActivityRoundRecord::getUserId, userId)
                .eq(UserActivityRoundRecord::getSessionId, sessionId)
                .groupBy(UserActivityRoundRecord::getGameRound)
                .list()
                .size();
        //猎杀区域
        gameStatus.setEliminatedAreaNumber(roundAreaVO.getEliminatedAreaNumber());
        UserActivityRecord updateRecord = new UserActivityRecord();
        updateRecord.setId(record.getId());

        if (Objects.isNull(userActivityRoundRecordlast)){
            //上一轮没有锁定直接淘汰 返回区域编号 用户的淘汰状态
            gameStatus.setStatus(1); // 设置为已淘汰
            // 更新数据库中的用户状态
            updateRecord.setStatus(1);
            userActivityRecordMapper.updateById(updateRecord);
            return gameStatus;
        }


        Integer currentRoundMax = activityAreaMapper.selectMaxRoundBySessionId(sessionId);

        //是否被猎杀
        boolean  isAreaEliminated = userActivityRoundRecordlast.getAreaId().equals(killAreaId);

        // 更新数据库中的用户状态
        if (isAreaEliminated){
            //已淘汰
            gameStatus.setStatus(1);
            updateRecord.setStatus(1);
        }else {
            //进行中
            gameStatus.setStatus(0);
            updateRecord.setStatus(0);
        }

        if (currentRoundMax.equals(roundAreaVO.getGameRound())){
            if (roundCount==currentRoundMax){
                gameStatus.setStatus(2);
                updateRecord.setStatus(2);
                updateRecord.setEarnedPoints(10);

                RewardVoucherParam rewardVoucherParam = new RewardVoucherParam();
                rewardVoucherParam.setUserId(userId);
                rewardVoucherParam.setSessionId(sessionId);
                rewardVoucherParam.setRewardType("GAME_PHYSICAL");
                rewardVoucherService.generateVoucher(rewardVoucherParam);
            }else{
                gameStatus.setStatus(1);
                updateRecord.setStatus(1);
            }

        }

        userActivityRecordMapper.updateById(updateRecord);

        return gameStatus;
    }

    @Override
    @RedissonLock(prefixKey = "game_user_lock_lock" ,key = "#userId")
    @Transactional(rollbackFor = Exception.class)
    public Boolean lockUserLocation(Long userId, GameParam param) {
        // 获取场次信息
        ActivitySession session = activitySessionMapper.selectById(param.getSessionId());
        if (session == null || session.getIsDeleted() == 1) {
            throw AppException.ofInternal(ResponseEnum.GAME_SESSION_NOT_EXIST);
        }

        Date now = new Date();
        if (!now.after(session.getStartTime()) || !now.before(session.getEndTime())) {
            throw AppException.ofInternal(ResponseEnum.GAME_END);
        }
        
        // 检查用户是否已进入游戏
        LambdaQueryWrapper<UserActivityRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserActivityRecord::getUserId, userId)
                .eq(UserActivityRecord::getSessionId, param.getSessionId())
                .eq(UserActivityRecord::getIsDeleted, 0);
        UserActivityRecord record = userActivityRecordMapper.selectOne(queryWrapper);

        if (record == null) {
            throw AppException.ofInternal(ResponseEnum.USER_NOT_PARTICIPATE_GAME);
        }

        UserActivityRoundRecord one = userActivityRoundRecordService.lambdaQuery().eq(UserActivityRoundRecord::getUserId, userId).eq(UserActivityRoundRecord::getSessionId, param.getSessionId())
                .eq(UserActivityRoundRecord::getActivityId, record.getActivityId())
                .eq(UserActivityRoundRecord::getGameRound, param.getGameRound()).one();
        if (one != null) {
            throw AppException.ofInternal(ResponseEnum.GAME_LOCKED_POSITION);
        }
        ActivityArea activityArea = activityAreaMapper.selectById(param.getAreaId());
        if (!activityArea.getFloorNum().equals(param.getFloorNum())){
            throw AppException.ofInternal(ResponseEnum.LOCK_AREA_NOT_CORRECT);
        }


        UserActivityRoundRecord userActivityRoundRecord = new UserActivityRoundRecord();
        userActivityRoundRecord.setUserId(userId);
        userActivityRoundRecord.setActivityId(record.getActivityId());
        userActivityRoundRecord.setSessionId(param.getSessionId());
        userActivityRoundRecord.setAreaId(param.getAreaId());
        userActivityRoundRecord.setUserLongitude(param.getLongitude());
        userActivityRoundRecord.setUserLatitude(param.getLatitude());
        userActivityRoundRecord.setFloorNum(param.getFloorNum());
        userActivityRoundRecord.setLockTime(now);
        userActivityRoundRecord.setRoundStatus(1);
        userActivityRoundRecord.setGameRound(param.getGameRound());
        userActivityRoundRecord.setAreaNumber(param.getAreaNumber());
        userActivityRoundRecord.setCreateTime(now);
        userActivityRoundRecord.setUpdateTime(now);
        userActivityRoundRecord.setIsDeleted(0);

        userActivityRoundRecordService.save(userActivityRoundRecord);

        return true;
    }

    /**
     * 计算两点之间的距离（米）
     * @param lat1 纬度1
     * @param lon1 经度1
     * @param lat2 纬度2
     * @param lon2 经度2
     * @return 距离（米）
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        // 地球半径（米）
        final double EARTH_RADIUS = 6371000;
        
        // 将经纬度转换为弧度
        double latRad1 = Math.toRadians(lat1);
        double lonRad1 = Math.toRadians(lon1);
        double latRad2 = Math.toRadians(lat2);
        double lonRad2 = Math.toRadians(lon2);
        
        // 计算差值
        double latDiff = latRad2 - latRad1;
        double lonDiff = lonRad2 - lonRad1;
        
        // 使用Haversine公式
        double a = Math.sin(latDiff / 2) * Math.sin(latDiff / 2) +
                Math.cos(latRad1) * Math.cos(latRad2) *
                        Math.sin(lonDiff / 2) * Math.sin(lonDiff / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        // 计算距离
        return EARTH_RADIUS * c;
    }





    /**
     * 淘汰用户
     * @param userId
     * @param sessionId
     * @return
     */
    @Override
    public Boolean eliminateUser(Long userId, Long sessionId) {
        // 更新用户位置和锁定状态
        LambdaUpdateWrapper<UserActivityRecord> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(UserActivityRecord::getSessionId,sessionId)
                .eq(UserActivityRecord::getUserId, userId)
                .set(UserActivityRecord::getStatus,1);
        return userActivityRecordMapper.update(null, updateWrapper)>0;
    }


    /**
     * 开始猎杀区域
     * @param roundAreaVO
     */
    @Override
    public Boolean killArea(RoundAreaVO roundAreaVO) {
        SessionElimination sessionElimination = new SessionElimination();
        sessionElimination.setSessionId(roundAreaVO.getSessionId());
        sessionElimination.setGameRound(roundAreaVO.getGameRound());
        sessionElimination.setAreaNumber(roundAreaVO.getEliminatedAreaNumber());
        sessionElimination.setAreaId(roundAreaVO.getKillAreaId());
        sessionElimination.setIsEliminated(true);
        sessionElimination.setEliminationTime(new Date());
        return sessionEliminationMapper.insert(sessionElimination) > 0;
    }

    /**
     * 分配区域编号
     * @param
     */
    public static void assignAreaNumbers(List<GameDTO> roundAreas){
        if (roundAreas == null || roundAreas.isEmpty()) {
            return;
        }
        GameDTO firstGameDTO = roundAreas.get(0);
        String[] areaIdArray = firstGameDTO.getAreaIds().split(",");
        String[] remainingNumbers = firstGameDTO.getRemainingAreas().split(",");


        String[] numberArray = Stream.concat(
                Stream.of(String.valueOf(firstGameDTO.getEliminatedAreaNumber())),
                Arrays.stream(remainingNumbers)
        ).toArray(String[]::new);


        Map<Long, GameDTO> gameMap = roundAreas.stream()
                .collect(Collectors.toMap(GameDTO::getId, Function.identity(), (a, b) -> a));

        int len = Math.min(areaIdArray.length, numberArray.length);
        for (int i = 0; i < len; i++) {
            Long areaId = Long.parseLong(areaIdArray[i]);
            GameDTO dto = gameMap.get(areaId);
            if (dto != null) {
                dto.setAreaNumber(Integer.parseInt(numberArray[i]));
            }
        }
    }



}