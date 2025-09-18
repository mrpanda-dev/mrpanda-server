package com.zynn.mrpanda.model.param;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * @author caibq
 * @date 2025/7/7
 * @description: 优惠券列表查询参数
 */
@Data
public class CouponListParam {

    /**
     * 页码
     */
    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码必须大于0")
    private Integer pageNum = 1;

    /**
     * 每页大小
     */
    @NotNull(message = "每页大小不能为空")
    @Min(value = 1, message = "每页大小必须大于0")
    private Integer pageSize = 10;

//    /**
//     * 优惠券类型（可选）
//     * 不传则返回所有类型，当前主要是AMOUNT
//     * 预留：PERCENTAGE、GIFT等
//     */
//    private String couponType;
//
//    /**
//     * 商家ID（可选）
//     * 0或不传：查询平台券
//     * >0：查询指定商家券
//     */
//    private Long merchantId;
//
//    /**
//     * 是否只显示可兑换的券
//     */
//    private Boolean onlyExchangeable;
//
//    /**
//     * 排序方式
//     * POINTS_ASC：兑换积分升序
//     * POINTS_DESC：兑换积分降序
//     * VALUE_ASC：面额升序
//     * VALUE_DESC：面额降序
//     */
//    private String orderBy = "VALUE_ASC";
//


}
