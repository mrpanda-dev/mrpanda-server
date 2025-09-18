package com.zynn.mrpanda.model.entity;

import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 订单商品表
 *
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_order_item")
@AllArgsConstructor
@NoArgsConstructor
public class OrderItem extends Model<OrderItem> {

    private static final long serialVersionUID=1L;

    /**
     * 订单行id
     * 自增长主键，唯一标识一个订单商品行
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户的账户ID
     * 下单用户的唯一标识，与订单主表保持一致
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 订单号
     * 关联订单主表的业务订单号
     */
    @TableField("order_no")
    private String orderNo;

    /**
     * 商家的账户ID
     * 该商品所属的商家ID
     */
    @TableField("merchant_id")
    private Long merchantId;

    /**
     * 商品ID
     * 商品主表的唯一标识
     */
    @TableField("item_id")
    private Long itemId;

    /**
     * 商品名称
     * 商品的显示名称，冗余存储
     */
    @TableField("item_name")
    private String itemName;

    /**
     * 商品分类ID
     * 商品所属的分类ID
     */
    @TableField("category_id")
    private Long categoryId;

    /**
     * 商品skuId
     * 具体规格的商品ID
     */
    @TableField("sku_id")
    private Long skuId;

    /**
     * SKU规格信息（JSON格式）
     * JSON格式存储的规格信息
     */
    @TableField("sku_spec")
    private String skuSpec;

    /**
     * 商品数量
     * 用户购买该商品的件数
     */
    @TableField("item_count")
    private Integer itemCount;

    /**
     * 商品单价（可能有折扣）
     * 实际销售单价，可能包含商品级别的折扣
     */
    @TableField("item_price")
    private BigDecimal itemPrice;

    /**
     * 商品类别
     * NORMAL：普通商品，VIRTUAL：虚拟商品
     */
    @TableField("item_type")
    private String itemType;

    /**
     * 商品总价
     * 该商品行的总金额
     */
    @TableField("total_price")
    private BigDecimal totalPrice;

    /**
     * 创建时间
     * 订单商品行的创建时间，自动填充
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Override
    protected Serializable pkVal() {
        return this.id;
    }

    /**
     * 判断是否为普通商品
     */
    public boolean isNormalItem() {
        return "NORMAL".equals(this.itemType);
    }

    /**
     * 判断是否为虚拟商品
     */
    public boolean isVirtualItem() {
        return "VIRTUAL".equals(this.itemType);
    }

}
