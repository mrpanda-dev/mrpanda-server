package com.zynn.mrpanda.service;

import com.zynn.mrpanda.model.param.CouponParam;
import com.zynn.mrpanda.model.vo.CouponListVO;

import java.util.List;

/**
 * @author caibq
 * @date 2025/7/7
 * @description:
 */
public interface CouponService {


    /**
     * 兑换优惠券
     */
    void exchangeCoupon(Long userId, CouponParam param);


    /**
     * 商城优惠券列表
     */
    List<CouponListVO> getExchangeableCouponList(Long userId);
}
