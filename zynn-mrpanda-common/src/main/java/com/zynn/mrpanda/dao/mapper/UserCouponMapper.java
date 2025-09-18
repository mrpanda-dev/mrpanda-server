package com.zynn.mrpanda.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.entity.UserCoupon;
import com.zynn.mrpanda.model.vo.AvailableCouponVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 用户优惠券表 Mapper接口
 *
 */
@Mapper
public interface UserCouponMapper extends BaseMapper<UserCoupon> {

    List<AvailableCouponVO> selectAvailableCoupons(Long userId);

    List<AvailableCouponVO> selectCouponByOrderNo(String orderNo);


} 