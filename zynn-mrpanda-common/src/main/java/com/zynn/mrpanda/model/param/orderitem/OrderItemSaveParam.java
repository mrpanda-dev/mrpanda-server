package com.zynn.mrpanda.model.param.orderitem;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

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
public class OrderItemSaveParam {
        
    /**
     * 商品ID
     */
//    @NotNull(message = "商品ID不能为空")
    private Long itemId;

    /**
     * 商品名称
     */
//    @NotBlank(message = "商品名称不能为空")
    private String itemName;

    /**
     * 商品skuId
     */
    private Long skuId;

    /**
     * 商品数量
     */
//    @NotNull(message = "商品数量不能为空")
    private Integer itemCount;

    /**
     * 商品单价
     */
//    @NotNull(message = "商品单价不能为空")
    private BigDecimal itemPrice;

    /**
     * 商品类别
     */
    private String itemType;

    /**
     * 商品总价，单位元 保留两位小数
     */
//    @NotNull(message = "商品总价不能为空")
    private BigDecimal totalPrice;

}
