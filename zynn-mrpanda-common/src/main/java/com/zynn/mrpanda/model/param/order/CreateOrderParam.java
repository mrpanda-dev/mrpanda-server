package com.zynn.mrpanda.model.param.order;

import com.zynn.mrpanda.model.param.orderitem.OrderItemSaveParam;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author dingpengkai
 * @date 2024-08-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrderParam {

    /**
     * 订单号
     */
//    private String orderNo;

    /**
     * 订单类型
     */
    private String orderType;

    /**
     * 订单总金额
     */
    @NotNull(message = "订单总金额不能为空")
    private BigDecimal totalAmount;

    /**
     * 应支付金额
     */
    @NotNull(message = "应支付金额不能为空")
    private BigDecimal paymentAmount;

    /**
     * 货币
     */
    private String currency;

    /**
     * 订单来源
     */
    private String source;

    /**
     * 备注
     */
    private String remark;

    /**
     * 订单项
     */
    @NotEmpty(message = "订单项不能为空")
    private List<OrderItemSaveParam> orderItems;
}
