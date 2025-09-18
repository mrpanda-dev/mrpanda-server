package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.enums.PointsOperationTypeEnum;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.lock.RedissonLock;
import com.zynn.mrpanda.dao.mapper.PointsMapper;
import com.zynn.mrpanda.dao.mapper.PointsRecordMapper;
import com.zynn.mrpanda.model.entity.Points;
import com.zynn.mrpanda.model.entity.PointsRecord;
import com.zynn.mrpanda.model.mq.PointsChangeMessage;
import com.zynn.mrpanda.service.PointsRecordService;
import com.zynn.mrpanda.service.PointsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 *
 *  积分给可用积分与总积分增加变量
 *  冻结积分应该是可用积分减去冻结积分
 *  释放积分应该是 冻结积分去加到可用积分上面
 */
@Service
@Slf4j
public class PointsServiceImpl  extends ServiceImpl<PointsMapper, Points> implements PointsService {

    @Autowired
    private PointsRecordMapper pointsRecordMapper;

    @Autowired
    private PointsRecordService pointsRecordService;



    @Override
    @RedissonLock(prefixKey = "points_lock_addPoints" ,key = "#message.userId", waitTime = 1, unit = TimeUnit.MINUTES)
    @Transactional(rollbackFor = Exception.class)
    public Boolean addPoints(PointsChangeMessage message) {
        Long userId = message.getUserId();
        BigDecimal pointsChange = message.getPointsChange();

        // 查询用户当前积分
        Points points = this.lambdaQuery().eq(Points::getUserId, userId).one();
        BigDecimal bigDecimal = BigDecimal.ZERO.setScale(10, BigDecimal.ROUND_HALF_UP);
        if (points == null) {
            // 如果用户不存在，创建新用户记录
            points = new Points();
            points.setUserId(userId);
            points.setTotalPoints(bigDecimal);
            points.setAvailablePoints(bigDecimal);
            points.setFrozenPoints(bigDecimal);
            points.setCreateTime(LocalDateTime.now());
            this.save(points);
        }
        BigDecimal pointsBefore = points.getTotalPoints() != null ? points.getTotalPoints() : bigDecimal;
        boolean update = updatePointsAtomically(userId, pointsChange);
        if (!update) {
            throw AppException.ofInternal(ResponseEnum.POINTS_PROCESS_FAIL);
        }
        points = this.lambdaQuery().eq(Points::getUserId, userId).one();

        BigDecimal pointsAfterTotal = points.getTotalPoints();
        log.info("积分增加成功 - userId: {}, 变动: {}, 变动前: {}, 变动后: {}",
                userId, pointsChange, pointsBefore, pointsAfterTotal);
        // 记录积分变动
        return recordPointsChange(message, pointsBefore, pointsAfterTotal);


    }

    private Boolean updatePointsAtomically(Long userId, BigDecimal pointsChange) {
        return this.lambdaUpdate()
                .eq(Points::getUserId, userId)
                .setSql("total_points = total_points + " + pointsChange)
                .setSql("available_points = available_points + " + pointsChange)
                .setSql("update_time = NOW()")
                .update();
    }

    @Override
    @RedissonLock(prefixKey = "points_lock_deductPoints", key = "#message.userId", waitTime = 1, unit = TimeUnit.MINUTES)
    @Transactional(rollbackFor = Exception.class)
    public Boolean deductPoints(PointsChangeMessage message) {
        Long userId = message.getUserId();
        BigDecimal pointsChange = message.getPointsChange().abs(); // 确保是正数

        // 查询用户当前积分
        Points points = this.lambdaQuery().eq(Points::getUserId, userId).one();
        BigDecimal bigDecimal = BigDecimal.ZERO.setScale(10, BigDecimal.ROUND_HALF_UP);

        if (points == null) {
            throw AppException.ofInternal();
        }

        BigDecimal pointsBefore = points.getAvailablePoints() != null ? points.getAvailablePoints() : bigDecimal;
        BigDecimal totalPointsBefore = points.getTotalPoints() != null ? points.getTotalPoints() : bigDecimal;

        // 检查积分是否足够
        if (pointsBefore.compareTo(pointsChange) < 0) {
            throw  AppException.ofInternal(ResponseEnum.INSUFFICIENT_POINTS);
        }

        // 原子性更新积分（参考加积分的逻辑）
        boolean update = updatePointsAtomicallyForDeduct(userId, pointsChange);
        if (!update) {
            throw AppException.ofInternal();
        }

        // 重新查询获取变动后的积分
        points = this.lambdaQuery().eq(Points::getUserId, userId).one();
        BigDecimal pointsAfterAvailable = points.getAvailablePoints();
        BigDecimal pointsAfterTotal = points.getTotalPoints();

        log.info("积分扣除成功 - userId: {}, 扣除: {}, 可用积分变动前: {}, 可用积分变动后: {}, 总积分变动前: {}, 总积分变动后: {}",
                userId, pointsChange, pointsBefore, pointsAfterAvailable, totalPointsBefore, pointsAfterTotal);

        // 记录积分变动（记录为负数）
        message.setPointsChange(pointsChange.negate());
        return recordPointsChange(message, pointsBefore, pointsAfterAvailable);
    }

    /**
     * 原子性扣减积分
     */
    private Boolean updatePointsAtomicallyForDeduct(Long userId, BigDecimal pointsChange) {
        return this.lambdaUpdate()
                .eq(Points::getUserId, userId)
                .setSql("total_points = total_points - " + pointsChange)
                .setSql("available_points = available_points - " + pointsChange)
                .setSql("update_time = NOW()")
                .ge(Points::getAvailablePoints, pointsChange)
                .update();
    }

    @Override
    public Points getPointsBalance(Long userId) {
        Points point = this.lambdaQuery().eq(Points::getUserId, userId).one();
        //积分保留小数点后两位直接舍弃
        point.setAvailablePoints(point.getAvailablePoints().setScale(2, RoundingMode.DOWN));
        point.setFrozenPoints(point.getFrozenPoints().setScale(2, RoundingMode.DOWN));
        point.setTotalPoints(point.getTotalPoints().setScale(2, RoundingMode.DOWN));
        return point;

    }

    @Override
    public boolean checkPointsSufficient(Long userId, BigDecimal points) {
        Points balance = getPointsBalance(userId);
        if (balance == null) {
            return false;
        }
        return balance.getAvailablePoints().compareTo(points) >= 0;
    }
    /**
     * 记录积分变动
     */
    private Boolean recordPointsChange(PointsChangeMessage message, BigDecimal pointsBefore, BigDecimal pointsAfter) {
        PointsRecord record = new PointsRecord();
        record.setAccountId(message.getUserId());
        record.setRecordType(message.getRecordType());
        record.setPointsChange(message.getPointsChange());
        record.setPointsBefore(pointsBefore);
        record.setPointsAfter(pointsAfter);
        record.setSourceType(message.getSourceType());
        record.setSourceId(message.getSourceId());
        record.setTitle(message.getTitle());
        record.setDescription(message.getDescription());
        record.setStatus(1); // 有效
        record.setRemark(message.getRemark());
        record.setCreateTime(LocalDateTime.now());
        record.setOperationType(message.getOperationType());

        return pointsRecordMapper.insert(record)>0;

    }

    /**
     * 锁定积分（商家发布任务时）- 使用冻结积分字段
     */
    @Override
    @RedissonLock(prefixKey = "points_lock_lockPointsForTask" ,key = "#merchantAccountId", waitTime = 1, unit = TimeUnit.MINUTES)
    @Transactional(rollbackFor = Exception.class)
    public boolean lockPointsForTask(Long merchantAccountId, BigDecimal amount, Long taskId, String taskTitle) {
        // 1. 获取当前积分
        Points points = getPointsBalance(merchantAccountId);
        if (points == null) {
            throw AppException.ofInternal(ResponseEnum.ACCOUNT_NOT_EXIST);
        }

        BigDecimal availableBefore = points.getAvailablePoints();

        // 2. 检查可用积分是否足够
        if (availableBefore.compareTo(amount) < 0) {
            throw AppException.ofInternal(ResponseEnum.INSUFFICIENT_POINTS);
        }

        // 3. 计算变动后积分
        BigDecimal availableAfter = availableBefore.subtract(amount);

        boolean updateResult = lambdaUpdate()
                .eq(Points::getUserId, merchantAccountId)
                .setSql("available_points = available_points - " + amount)
                .setSql("frozen_points = frozen_points + " + amount)
                .setSql("update_time = NOW()")
                .update();
        if (!updateResult) {
            throw  AppException.ofInternal(ResponseEnum.LOCK_POINTS_FAIL);

        }

        // 5. 记录流水 - 这里记录为商家消费（任务发布的预消费）
        pointsRecordService.recordMerchantTaskConsume(
                merchantAccountId,
                amount.negate(), // 负数表示减少可用积分
                availableBefore,
                availableAfter,
                taskId,
                "任务发布锁定积分",
                "发布任务《" + taskTitle + "》锁定积分，等待任务完成后实际消费"
                , PointsOperationTypeEnum.FREEZE.getCode()
        );

        return true;
    }

    /**
     * 释放锁定积分（任务取消时）
     */
    @Override
    @RedissonLock(prefixKey = "points_lock_releaseLockedPoints" ,key = "#merchantAccountId")
    @Transactional(rollbackFor = Exception.class)
    public boolean releaseLockedPoints(Long merchantAccountId, BigDecimal amount, Long taskId, String taskTitle) {
        // 1. 获取当前积分
        Points points = getPointsBalance(merchantAccountId);
        if (points == null) {
            throw  AppException.ofInternal(ResponseEnum.ACCOUNT_NOT_EXIST);
        }

        BigDecimal availableBefore = points.getAvailablePoints();
        BigDecimal frozenBefore = points.getFrozenPoints();

        // 2. 检查冻结积分是否足够
        if (frozenBefore.compareTo(amount) < 0) {
            throw  AppException.ofInternal(ResponseEnum.INSUFFICIENT_POINTS);
        }

        // 3. 计算变动后积分
        BigDecimal availableAfter = availableBefore.add(amount);

        // 4. 更新积分（冻结积分减少，可用积分增加）
        boolean updateResult = lambdaUpdate()
                .eq(Points::getUserId, merchantAccountId)
                .setSql("frozen_points = frozen_points - " + amount)
                .setSql("available_points = available_points + " + amount)
                .setSql("update_time = NOW()")
                .update();

        if (!updateResult) {
            throw AppException.ofInternal(ResponseEnum.RELEASE_POINTS_FAIL);
        }

        // 5. 记录流水 - 用系统奖励记录释放的积分
        pointsRecordService.recordSystemReward(
                merchantAccountId,
                amount, // 正数表示增加可用积分
                availableBefore,
                availableAfter,
                taskId,
                "任务取消释放积分",
                "取消任务《" + taskTitle + "》释放锁定积分"
                , PointsOperationTypeEnum.UNFREEZE.getCode()
        );

        return true;
    }

    @Override
    @RedissonLock(prefixKey = "points_lock_deductFrozenPoints", key = "#message.userId", waitTime = 1, unit = TimeUnit.MINUTES)
    @Transactional(rollbackFor = Exception.class)
    public boolean deductFrozenPoints(PointsChangeMessage message) {
        Long userId = message.getUserId();
        BigDecimal pointsChange = message.getPointsChange().abs(); // 确保是正数

        // 查询用户当前积分
        Points points = this.lambdaQuery().eq(Points::getUserId, userId).one();
        BigDecimal bigDecimal = BigDecimal.ZERO.setScale(10, BigDecimal.ROUND_HALF_UP);

        if (points == null) {
            throw AppException.ofInternal(ResponseEnum.ACCOUNT_NOT_EXIST);
        }

        BigDecimal frozenPointsBefore = points.getFrozenPoints() != null ? points.getFrozenPoints() : bigDecimal;
        BigDecimal totalPointsBefore = points.getTotalPoints() != null ? points.getTotalPoints() : bigDecimal;

        // 检查冻结积分是否足够
        if (frozenPointsBefore.compareTo(pointsChange) < 0) {
            throw AppException.ofInternal(ResponseEnum.INSUFFICIENT_POINTS);
        }

        // 原子性更新积分（扣减冻结积分和总积分）
        boolean update = updateFrozenPointsAtomically(userId, pointsChange);
        if (!update) {
            throw AppException.ofInternal(ResponseEnum.POINTS_PROCESS_FAIL);
        }

        // 重新查询获取变动后的积分
        points = this.lambdaQuery().eq(Points::getUserId, userId).one();
        BigDecimal frozenPointsAfter = points.getFrozenPoints();
        BigDecimal totalPointsAfter = points.getTotalPoints();

        log.info("冻结积分扣减成功 - userId: {}, 扣减: {}, 冻结积分变动前: {}, 冻结积分变动后: {}, 总积分变动前: {}, 总积分变动后: {}",
                userId, pointsChange, frozenPointsBefore, frozenPointsAfter, totalPointsBefore, totalPointsAfter);

        // 记录积分变动（记录为负数）
        message.setPointsChange(pointsChange.negate());
        message.setOperationType(PointsOperationTypeEnum.DEDUCT_FREEZE.getCode());
        return recordPointsChange(message, frozenPointsBefore, frozenPointsAfter);
    }

    private Boolean updateFrozenPointsAtomically(Long userId, BigDecimal pointsChange) {
        return this.lambdaUpdate()
                .eq(Points::getUserId, userId)
                .setSql("frozen_points = frozen_points - " + pointsChange)
                .setSql("total_points = total_points - " + pointsChange)
                .setSql("update_time = NOW()")
                .ge(Points::getFrozenPoints, pointsChange)
                .update();
    }
}
