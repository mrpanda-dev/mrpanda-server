package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.common.enums.*;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.dao.mapper.CouponMapper;
import com.zynn.mrpanda.model.entity.Coupon;
import com.zynn.mrpanda.model.entity.Points;
import com.zynn.mrpanda.model.entity.UserCoupon;
import com.zynn.mrpanda.model.mq.PointsChangeMessage;
import com.zynn.mrpanda.model.param.CouponParam;
import com.zynn.mrpanda.model.vo.CouponListVO;
import com.zynn.mrpanda.service.CouponService;
import com.zynn.mrpanda.service.PointsService;
import com.zynn.mrpanda.service.UserCouponService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author caibq
 * @date 2025/7/7
 * @description: 优惠券服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements CouponService {


    private final CouponMapper couponMapper;

    private final UserCouponService userCouponService;

    private final PointsService pointsService;



    @Override
    public List<CouponListVO> getExchangeableCouponList(Long userId) {
        return couponMapper.selectExchangeableCoupons(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void exchangeCoupon(Long userId, CouponParam param) {

        Long couponId = param.getCouponId();
        Integer buyCouponCount = param.getBuyCouponCount();
        Coupon coupon = this.getById(couponId);

        BigDecimal requiredPoints = coupon.getCouponValue().multiply(new BigDecimal("10")).multiply(new BigDecimal(buyCouponCount));

        Points pointsBalance = pointsService.getPointsBalance(userId);

        if (pointsBalance.getAvailablePoints().compareTo(requiredPoints) < 0) {
            throw AppException.ofInternal(ResponseEnum.INSUFFICIENT_POINTS);
        }

        PointsChangeMessage build = PointsChangeMessage.builder()
                .userId(userId)
                .pointsChange(requiredPoints)
                .recordType(PointsRecordTypeEnum.USER_CONSUME.getCode())
                .sourceType(PointsSourceTypeEnum.CONSUME.getCode())
                .sourceId(couponId)
                .title("兑换优惠券")
                .description("兑换优惠券")
                .remark("兑换优惠券")
                .operationType(PointsOperationTypeEnum.DEDUCT.getCode())
                .build();
        pointsService.deductPoints(build);


        UserCoupon userCoupon = new UserCoupon()
                .setUserId(userId)
                .setCouponId(couponId)
                .setUseStatus(UserCouponUseStatusEnum.UNUSED.getCode())
                .setGetType(UserCouponGetTypeEnum.EXCHANGE.getCode())
                .setCreateTime(LocalDateTime.now())
                .setUpdateTime(LocalDateTime.now());

        userCouponService.save(userCoupon);

        log.info("用户兑换优惠券成功，userId: {}, couponId: {}, points: {}", userId, couponId, requiredPoints);

    }





}
