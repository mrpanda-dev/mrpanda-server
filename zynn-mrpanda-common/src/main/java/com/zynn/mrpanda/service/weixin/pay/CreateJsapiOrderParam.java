package com.zynn.mrpanda.service.weixin.pay;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author: dingpengkai
 * @date: 2024/7/17 11:16
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CreateJsapiOrderParam {

//    @NotBlank(message = "订单支付类型不能为空！")
//    private String orderType;//附加数据，回调时可根据这个数据辨别订单类型或其他
//
//    @NotNull(message = "总金额不能为空！")
//    private Integer totalPrice;
//
//    @NotBlank(message = "商品名称不能为空！")
//    private String goodsName;
//
//    @NotBlank(message = "openId不能为空！")
//    private String openId;
//
//    @NotNull(message = "商品订单号不能为空！")
//    private String orderNo;

    @NotNull(message = "订单号不能为空")
    private String orderNo;

    @NotBlank(message = "openId不能为空")
    private String openId;

}
