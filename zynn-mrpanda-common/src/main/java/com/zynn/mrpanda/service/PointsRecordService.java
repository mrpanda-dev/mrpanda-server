package com.zynn.mrpanda.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.entity.PointsRecord;

import java.math.BigDecimal;

public interface PointsRecordService extends IService<PointsRecord> {

    /**
     * 查询积分流水
     * @return
     */
    PointsRecord getPointsRecord(Long accountId,Long sourceId,String sourceType);
    /**
     * 记录用户任务奖励积分流水
     *
     * @param accountId     用户账户ID
     * @param pointsChange  积分变动（正数）
     * @param pointsBefore  变动前积分
     * @param pointsAfter   变动后积分
     * @param taskId        任务ID
     * @param title         记录标题
     * @param description   详细描述
     * @return 是否成功
     */
    boolean recordUserTaskEarn(Long accountId, BigDecimal pointsChange, BigDecimal pointsBefore,
                               BigDecimal pointsAfter, Long taskId, String title, String description,String operationType);

    /**
     * 记录商家任务积分消费流水（发布任务时锁定积分，完成任务时实际扣除）
     *
     * @param accountId    商家账户ID
     * @param pointsChange 积分变动（负数）
     * @param pointsBefore 变动前积分
     * @param pointsAfter  变动后积分
     * @param taskId       任务ID
     * @param title        记录标题
     * @param description  详细描述
     * @param code
     * @return 是否成功
     */
    boolean recordMerchantTaskConsume(Long accountId, BigDecimal pointsChange, BigDecimal pointsBefore,
                                      BigDecimal pointsAfter, Long taskId, String title, String description, String code);

    /**
     * 记录用户消费扣除积分流水
     *
     * @param accountId     用户账户ID
     * @param pointsChange  积分变动（负数）
     * @param pointsBefore  变动前积分
     * @param pointsAfter   变动后积分
     * @param orderId       订单ID
     * @param title         记录标题
     * @param description   详细描述
     * @return 是否成功
     */
    boolean recordUserConsume(Long accountId, BigDecimal pointsChange, BigDecimal pointsBefore,
                              BigDecimal pointsAfter, Long orderId, String title, String description,String operationType);

    /**
     * 记录商家购买积分流水
     *
     * @param accountId     商家账户ID
     * @param pointsChange  积分变动（正数）
     * @param pointsBefore  变动前积分
     * @param pointsAfter   变动后积分
     * @param orderId       购买订单ID
     * @param title         记录标题
     * @param description   详细描述
     * @return 是否成功
     */
    boolean recordMerchantPurchase(Long accountId, BigDecimal pointsChange, BigDecimal pointsBefore,
                                   BigDecimal pointsAfter, Long orderId, String title, String description,String operationType);

    /**
     * 记录系统奖励积分流水
     *
     * @param accountId     账户ID
     * @param pointsChange  积分变动（正数）
     * @param pointsBefore  变动前积分
     * @param pointsAfter   变动后积分
     * @param sourceId      来源ID
     * @param title         记录标题
     * @param description   详细描述
     * @return 是否成功
     */
    boolean recordSystemReward(Long accountId, BigDecimal pointsChange, BigDecimal pointsBefore,
                               BigDecimal pointsAfter, Long sourceId, String title, String description,String operationType);

    /**
     * 记录分红积分流水
     *
     * @param accountId     账户ID
     * @param pointsChange  积分变动（正数）
     * @param pointsBefore  变动前积分
     * @param pointsAfter   变动后积分
     * @param sourceId      来源ID
     * @param title         记录标题
     * @param description   详细描述
     * @return 是否成功
     */
    boolean recordDividend(Long accountId, BigDecimal pointsChange, BigDecimal pointsBefore,
                           BigDecimal pointsAfter, Long sourceId, String title, String description,String operationType);

    /**
     * 通用记录积分流水方法
     *
     * @param accountId     账户ID
     * @param recordType    记录类型（使用PointsRecordTypeEnum）
     * @param pointsChange  积分变动
     * @param pointsBefore  变动前积分
     * @param pointsAfter   变动后积分
     * @param sourceType    来源类型（使用PointsSourceTypeEnum）
     * @param sourceId      来源ID
     * @param title         记录标题
     * @param description   详细描述
     * @param remark        备注
     * @return 是否成功
     */
    boolean recordPoints(Long accountId, Integer recordType, BigDecimal pointsChange,
                         BigDecimal pointsBefore, BigDecimal pointsAfter, String sourceType,
                         Long sourceId, String title, String description, String remark,String operationType);
}
