package com.zynn.mrpanda.model.param.orderitem;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * @author dingpengkai
 * @date 2024-08-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemUpdateParam {

    /**
     * 订单行id
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 商品ID
     */
    private Long itemId;

    /**
     * 商品名称
     */
    private String itemName;

    /**
     * 商品skuId
     */
    private Long skuId;

    /**
     * 商品数量
     */
    private Integer itemCount;

    /**
     * 商品单价
     */
    private BigDecimal itemPrice;

    /**
     * 商品类别
     */
    private String itemType;

    /**
     * 商品总价，单位元 保留两位小数
     */
    private BigDecimal totalPrice;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
