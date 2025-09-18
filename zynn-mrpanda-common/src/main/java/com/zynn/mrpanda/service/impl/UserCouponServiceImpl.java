package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.common.enums.CouponUseStatusEnum;
import com.zynn.mrpanda.dao.mapper.UserCouponMapper;
import com.zynn.mrpanda.model.dto.order.OrderSubmitDTO;
import com.zynn.mrpanda.model.entity.UserCoupon;
import com.zynn.mrpanda.model.vo.AvailableCouponVO;
import com.zynn.mrpanda.service.UnifiedAuthService;
import com.zynn.mrpanda.service.UserCouponService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户优惠券服务实现类
 */
@Service
@Slf4j
public class UserCouponServiceImpl extends ServiceImpl<UserCouponMapper, UserCoupon> implements UserCouponService {
    @Resource
    private UnifiedAuthService unifiedAuthService;
    @Override
    public List<AvailableCouponVO> getAvailableCoupons() {
        Long userId = unifiedAuthService.currentUserId();
        if (userId == null) {
            log.warn("用户ID为空，无法查询可用优惠券");
            return Collections.emptyList();
        }

        try {
            List<AvailableCouponVO> result = baseMapper.selectAvailableCoupons(userId);
            return result;

        } catch (Exception e) {
            log.error("查询用户{}可用优惠券失败", userId, e);
            return Collections.emptyList();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean useCoupons(List<OrderSubmitDTO.OrderCouponDTO> coupons, String orderNo) {
        if (CollectionUtils.isEmpty(coupons)) {
            return true;
        }

        try {
            Long userId = unifiedAuthService.currentUserId();

            // 1. 先验证所有优惠券的可用性
            for (OrderSubmitDTO.OrderCouponDTO couponDTO : coupons) {
                int availableCount = count(new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getUserId, userId)
                        .eq(UserCoupon::getCouponId, couponDTO.getCouponId())
                        .eq(UserCoupon::getUseStatus, "UNUSED"));

                if (availableCount < couponDTO.getCouponCount()) {
                    log.error("优惠券{}数量不足，需要：{}，可用：{}",
                            couponDTO.getCouponId(), couponDTO.getCouponCount(), availableCount);
                    return false;
                }
            }

            // 2. 验证通过后，标记使用
            for (OrderSubmitDTO.OrderCouponDTO couponDTO : coupons) {
                // 查询要标记的具体优惠券
                List<UserCoupon> couponsToUse = list(new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getUserId, userId)
                        .eq(UserCoupon::getCouponId, couponDTO.getCouponId())
                        .eq(UserCoupon::getUseStatus, "UNUSED")
                        .orderByAsc(UserCoupon::getCreateTime)
                        .last("LIMIT " + couponDTO.getCouponCount()));

                // 批量更新状态
                List<Long> idsToUpdate = couponsToUse.stream()
                        .map(UserCoupon::getId)
                        .collect(Collectors.toList());

                boolean result = update(new LambdaUpdateWrapper<UserCoupon>()
                        .in(UserCoupon::getId, idsToUpdate)
                        .set(UserCoupon::getUseStatus, "USED")
                        .set(UserCoupon::getUseTime, LocalDateTime.now())
                        .set(UserCoupon::getOrderNo, orderNo));

                if (!result) {
                    log.error("标记优惠券{}使用失败", couponDTO.getCouponId());
                    throw new RuntimeException("优惠券使用失败");
                }

                log.info("优惠券{}标记使用成功，数量：{}，券IDs：{}",
                        couponDTO.getCouponId(), couponDTO.getCouponCount(), idsToUpdate);
            }

            log.info("所有优惠券标记使用完成，订单号：{}", orderNo);
            return true;

        } catch (Exception e) {
            log.error("标记优惠券使用状态失败，订单号：{}", orderNo, e);
            throw e;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean revokeCoupons(String orderNo) {
        try {
            // 恢复优惠券状态
            boolean result = update(new LambdaUpdateWrapper<UserCoupon>()
                    .eq(UserCoupon::getOrderNo, orderNo)
                    .eq(UserCoupon::getUseStatus, CouponUseStatusEnum.USED.getCode())
                    .set(UserCoupon::getUseStatus, CouponUseStatusEnum.UNUSED.getCode())
                    .set(UserCoupon::getUseTime, null)
                    .set(UserCoupon::getOrderNo, null));

            if (result) {
                log.info("撤销优惠券成功，订单号：{}", orderNo);
            }
            return result;

        } catch (Exception e) {
            log.error("撤销优惠券失败，订单号：{}", orderNo, e);
            throw e;
        }
    }
}

