package com.zynn.mrpanda.model.param;

import lombok.Data;


/**
 * 订单列表查询参数
 */
@Data
public class OrderListQueryParam extends PageOrderParam{

    /**
     *
     *  订单状态 (可选) UNVERIFIED 未核销 , COMPLETED 已完成
     */
    private String orderStatus;

    /**
     * 开始时间 六位数字 202506
     */
    private String timeValue;

    /**
     * 不用传递
     */
    private Long userId;


    /**
     * 商品名称（可选，支持模糊搜索）
     */
    private String productName;


    /**
     * 用户端搜索  商家名称 商品名称
     */
    private String keyword;


}
