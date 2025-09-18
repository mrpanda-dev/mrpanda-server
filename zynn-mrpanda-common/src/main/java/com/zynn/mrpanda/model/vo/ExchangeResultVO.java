package com.zynn.mrpanda.model.vo;

import lombok.Data;

/**
 * 兑换结果VO
 */
@Data
public class ExchangeResultVO {

    /**
     * 兑换ID
     */
    private Long id;

    /**
     * 兑换码
     */
    private String exchangeCode;

    /**
     * 奖品名称
     */
    private String prizeName;

    /**
     * 消耗积分
     */
    private Integer pointsUsed;

    /**
     * 状态：0-未兑换，1-已兑换
     */
    private Integer status;
    
    /**
     * 兑换二维码URL
     */
    private String qrCodeUrl;
} 