package com.zynn.mrpanda.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.dto.order.OrderSubmitDTO;
import com.zynn.mrpanda.model.entity.Coupon;
import com.zynn.mrpanda.model.entity.UserCoupon;
import com.zynn.mrpanda.model.vo.AvailableCouponVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface UserCouponService extends IService<UserCoupon> {

    /**
     * 获取当前用户可用优惠券列表
     * @return 可用优惠券列表
     */
    List<AvailableCouponVO> getAvailableCoupons();

    /**
     * 使用优惠券（订单模块调用）
     * @param
     * @param orderNo 订单号
     * @return 是否成功
     */
    Boolean useCoupons(List<OrderSubmitDTO.OrderCouponDTO> coupons, String orderNo);

    /**
     * 撤销优惠券   取消订单的时候用
     */
    Boolean revokeCoupons(String orderNo);

}
