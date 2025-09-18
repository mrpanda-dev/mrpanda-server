package com.zynn.mrpanda.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.entity.Points;
import com.zynn.mrpanda.model.mq.PointsChangeMessage;

import java.math.BigDecimal;

/**
 * 积分基础服务类
 */
public interface PointsService extends IService<Points> {

    /**
     * 增加积分
     */
    Boolean addPoints(PointsChangeMessage message);

    /**
     * 扣除积分
     */
    Boolean deductPoints(PointsChangeMessage message);

    /**
     * 查询用户积分余额
     */
    Points getPointsBalance(Long userId);

    /**
     * 检查积分是否足够 可用积分
     */
    boolean checkPointsSufficient(Long userId, BigDecimal points);

    /**
     * 锁积分
     */
    public boolean lockPointsForTask(Long merchantAccountId, BigDecimal amount, Long taskId, String taskTitle);

    /**
     * 释放锁积分
     * @param merchantAccountId
     * @param amount
     * @param taskId
     * @param taskTitle
     * @return
     */
    public boolean releaseLockedPoints(Long merchantAccountId, BigDecimal amount, Long taskId, String taskTitle);

    /**
     * 扣减冻结积分
     */
    boolean deductFrozenPoints(PointsChangeMessage message);



}
