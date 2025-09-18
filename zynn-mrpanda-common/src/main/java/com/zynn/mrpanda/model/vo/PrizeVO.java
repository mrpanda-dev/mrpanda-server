package com.zynn.mrpanda.model.vo;

import lombok.Data;

/**
 * 奖品VO
 */
@Data
public class PrizeVO {

    /**
     * 奖品ID
     */
    private Long id;

    /**
     * 奖品名称
     */
    private String name;

    /**
     * 奖品描述
     */
    private String description;

    /**
     * 奖品图片URL
     */
    private String imageUrl;

    /**
     * 所需积分
     */
    private Integer requiredPoints;

    /**
     * 库存数量
     */
    private Integer stock;

    /**
     * 状态：0-下架，1-上架
     */
    private Integer status;
} 