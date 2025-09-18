package com.zynn.mrpanda.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.entity.Merchant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商家表 Mapper 接口
 *
 */
@Mapper
public interface MerchantMapper extends BaseMapper<Merchant> {

    /**
     * 查询指定坐标半径内的商家
     *
     * @param longitude 经度
     * @param latitude 纬度
     * @param radius 半径（公里）
     * @param merchantType 商家类型（可为空）
     * @return 商家列表
     */
    List<Merchant> findMerchantsWithinRadius(@Param("longitude") BigDecimal longitude,
                                             @Param("latitude") BigDecimal latitude,
                                             @Param("radius") BigDecimal radius,
                                             @Param("merchantType") String merchantType);

} 