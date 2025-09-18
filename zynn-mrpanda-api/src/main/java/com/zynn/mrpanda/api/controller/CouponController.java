package com.zynn.mrpanda.api.controller;



import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.param.CouponParam;
import com.zynn.mrpanda.model.vo.AvailableCouponVO;
import com.zynn.mrpanda.model.vo.CouponListVO;
import com.zynn.mrpanda.service.UnifiedAuthService;
import com.zynn.mrpanda.service.UserCouponService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.zynn.mrpanda.service.CouponService;
import java.util.List;

/**
 * 优惠券控制器
 */
@RestController
@RequestMapping("/coupon")
@Slf4j
public class CouponController {

    @Autowired
    private UserCouponService userCouponService;

    @Autowired
    private CouponService couponService;

    @Autowired
    private UnifiedAuthService unifiedAuthService;

    /**
     * 获取当前用户可用优惠券列表
     */
    @GetMapping("/coupons/available")
    public R<List<AvailableCouponVO>> getAvailableCoupons() {
        try {
            List<AvailableCouponVO> result = userCouponService.getAvailableCoupons();

            log.info("获取可用优惠券完成，券种数：{}，总张数：{}",
                    result.size(),
                    result.stream().mapToInt(AvailableCouponVO::getAvailableCount).sum());

            return R.ok(result);
        } catch (Exception e) {
            log.error("获取可用优惠券失败", e);
            throw AppException.ofInternal("获取可用优惠券失败");
        }
    }

    /**
     * 获取商城可兑换优惠券列表
     */
    @GetMapping("/exchange-list")
    public R<List<CouponListVO>> getExchangeableCouponList() {
        try {
            Long userId = unifiedAuthService.currentUserId();
            List<CouponListVO> result = couponService.getExchangeableCouponList(userId);
            return R.ok(result);
        } catch (Exception e) {
            log.error("获取可兑换优惠券列表失败", e);
            throw AppException.ofInternal();
        }
    }


    /**
     * 兑换优惠券
     */
    @PostMapping("/exchange")
    public R<Void> exchangeCoupon(@RequestBody CouponParam param) {
        Long userId = unifiedAuthService.currentUserId();
        couponService.exchangeCoupon(userId, param);
        return R.ok(null);
    }


}
