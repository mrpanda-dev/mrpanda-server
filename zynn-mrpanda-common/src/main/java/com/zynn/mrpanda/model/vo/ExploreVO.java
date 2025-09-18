package com.zynn.mrpanda.model.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author caibq
 * @date 2025/6/12
 * @description:
 */
@Data
public class ExploreVO {

    /**
     * 商家ID
     */
    private Long merchantId;

    /**
     * 商家名称
     */
    private String merchantName;

    /**
     * 商家类型
     */
    private String merchantType;

    /**
     * 经度
     */
    private BigDecimal longitude;

    /**
     * 纬度
     */
    private BigDecimal latitude;


}
