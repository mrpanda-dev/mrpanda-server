package com.zynn.mrpanda.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.entity.Coupon;
import com.zynn.mrpanda.model.param.CouponListParam;
import com.zynn.mrpanda.model.vo.CouponListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 优惠券表 Mapper接口
 *
 */
@Mapper
public interface CouponMapper extends BaseMapper<Coupon> {

    /**
     * 查询用户持有的优惠券列表
     */
    List<CouponListVO> selectUserCouponList(@Param("userId") Long userId);


    /**
     * 商城列表
     */
    List<CouponListVO> selectExchangeableCoupons(@Param("userId") Long userId);

} 