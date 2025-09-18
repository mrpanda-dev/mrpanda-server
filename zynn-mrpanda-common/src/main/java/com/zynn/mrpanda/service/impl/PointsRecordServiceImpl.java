package com.zynn.mrpanda.service.impl;


import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.common.enums.PointsRecordTypeEnum;
import com.zynn.mrpanda.common.enums.PointsSourceTypeEnum;
import com.zynn.mrpanda.dao.mapper.PointsRecordMapper;
import com.zynn.mrpanda.model.entity.PointsRecord;
import com.zynn.mrpanda.service.PointsRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
@Slf4j
public class PointsRecordServiceImpl extends ServiceImpl<PointsRecordMapper, PointsRecord> implements PointsRecordService {


    @Override
    public PointsRecord getPointsRecord(Long accountId, Long sourceId,String sourceType) {
        if (accountId == null || sourceId == null || StrUtil.isBlank(sourceType)) {
            return null;
        }

        try {
            return this.getOne(
                    new LambdaQueryWrapper<PointsRecord>()
                            .eq(PointsRecord::getAccountId, accountId)
                            .eq(PointsRecord::getSourceId, sourceId)
                            .eq(PointsRecord::getSourceType, sourceType)
                            .orderByDesc(PointsRecord::getCreateTime)
                            .last("LIMIT 1")
            );

        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public boolean recordUserTaskEarn(Long accountId, BigDecimal pointsChange, BigDecimal pointsBefore,
                                      BigDecimal pointsAfter, Long taskId, String title, String description,String operationType) {
        return recordPoints(
                accountId,
                PointsRecordTypeEnum.USER_TASK_EARN.getCode(),
                pointsChange,
                pointsBefore,
                pointsAfter,
                PointsSourceTypeEnum.TASK.getCode(),
                taskId,
                title,
                description,
                "用户任务获得积分",
                operationType
        );
    }

    @Override
    public boolean recordMerchantTaskConsume(Long accountId, BigDecimal pointsChange, BigDecimal pointsBefore,
                                             BigDecimal pointsAfter, Long taskId, String title, String description, String operationType) {
        return recordPoints(
                accountId,
                PointsRecordTypeEnum.MERCHANT_CONSUME.getCode(),
                pointsChange,
                pointsBefore,
                pointsAfter,
                PointsSourceTypeEnum.TASK.getCode(),
                taskId,
                title,
                description,
                "商家任务消费积分",operationType
        );
    }

    @Override
    public boolean recordUserConsume(Long accountId, BigDecimal pointsChange, BigDecimal pointsBefore,
                                     BigDecimal pointsAfter, Long orderId, String title, String description,String operationType) {
        return recordPoints(
                accountId,
                PointsRecordTypeEnum.USER_CONSUME.getCode(),
                pointsChange,
                pointsBefore,
                pointsAfter,
                PointsSourceTypeEnum.CONSUME.getCode(),
                orderId,
                title,
                description,
                "用户消费扣除积分",operationType
        );
    }

    @Override
    public boolean recordMerchantPurchase(Long accountId, BigDecimal pointsChange, BigDecimal pointsBefore,
                                          BigDecimal pointsAfter, Long orderId, String title, String description,String operationType) {
        return recordPoints(
                accountId,
                PointsRecordTypeEnum.MERCHANT_PURCHASE.getCode(),
                pointsChange,
                pointsBefore,
                pointsAfter,
                PointsSourceTypeEnum.PURCHASE.getCode(),
                orderId,
                title,
                description,
                "商家购买积分",operationType
        );
    }

    @Override
    public boolean recordSystemReward(Long accountId, BigDecimal pointsChange, BigDecimal pointsBefore,
                                      BigDecimal pointsAfter, Long sourceId, String title, String description,String operationType) {
        return recordPoints(
                accountId,
                PointsRecordTypeEnum.SYSTEM_REWARD.getCode(),
                pointsChange,
                pointsBefore,
                pointsAfter,
                PointsSourceTypeEnum.SYSTEM.getCode(),
                sourceId,
                title,
                description,
                "系统奖励积分",operationType
        );
    }

    @Override
    public boolean recordDividend(Long accountId, BigDecimal pointsChange, BigDecimal pointsBefore,
                                  BigDecimal pointsAfter, Long sourceId, String title, String description,String operationType) {
        return recordPoints(
                accountId,
                PointsRecordTypeEnum.DIVIDEND.getCode(),
                pointsChange,
                pointsBefore,
                pointsAfter,
                PointsSourceTypeEnum.DIVIDEND.getCode(),
                sourceId,
                title,
                description,
                "分红积分",operationType
        );
    }

    @Override
    public boolean recordPoints(Long accountId, Integer recordType, BigDecimal pointsChange,
                                BigDecimal pointsBefore, BigDecimal pointsAfter, String sourceType,
                                Long sourceId, String title, String description, String remark, String operationType) {
        try {
            PointsRecord record = new PointsRecord();
            record.setAccountId(accountId);
            record.setRecordType(recordType);
            record.setPointsChange(pointsChange);
            record.setPointsBefore(pointsBefore);
            record.setPointsAfter(pointsAfter);
            record.setSourceType(sourceType);
            record.setSourceId(sourceId);
            record.setTitle(title);
            record.setDescription(description);
            record.setStatus(1); // 有效
            record.setRemark(remark);
            record.setOperationType(operationType);


            return save(record);
        } catch (Exception e) {
            log.error("记录积分流水异常，账户ID：{}，积分变动：{}，错误：{}", accountId, pointsChange, e.getMessage(), e);
            return false;
        }
    }


}
