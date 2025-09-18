package com.zynn.mrpanda.api.service;

import com.zynn.mrpanda.BaseTest;
import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.enums.PointsOperationTypeEnum;
import com.zynn.mrpanda.common.enums.PointsRecordTypeEnum;
import com.zynn.mrpanda.common.enums.PointsSourceTypeEnum;
import com.zynn.mrpanda.model.mq.PointsChangeMessage;
import com.zynn.mrpanda.service.PointsService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * @author caibq
 * @date 2025/7/23
 * @description:
 */
@Slf4j
public class PointsExchangeRateTest extends BaseTest {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private PointsService pointsService;

    @Test
    public void test() {
        String key = RedisConsts.PointsEnum.points_exchange_rate.getKey();
        stringRedisTemplate.opsForHash().put(key, "HK", "10");
        String value = (String) stringRedisTemplate.opsForHash().get(key, "HK");
        System.out.println( value);
    }
    /**
     * 扣减冻结积分
     */
    @Test
    public void deductFrozenPoints() {
        PointsChangeMessage message = PointsChangeMessage.builder()
                .userId(2l)
                .pointsChange(BigDecimal.valueOf(1))
                .recordType(PointsRecordTypeEnum.MERCHANT_TASK_DEDUCT.getCode())
                .sourceType(PointsSourceTypeEnum.TASK.getCode())
                .sourceId(1l)
                .title("商家任务扣除冻结")
                .operationType(PointsOperationTypeEnum.DEDUCT_FREEZE.getCode())
                .build();
        pointsService.deductFrozenPoints(message);
    }

}
