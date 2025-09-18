package com.zynn.mrpanda.model.param.order;
import com.zynn.mrpanda.model.param.PageOrderParam;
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
public class OrderListPageParam extends PageOrderParam {
    /**
     * 订单id
     */
    private Long id;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 商品项数量
     */
    private Integer itemCategoryCount;
    private Long userId;
    /**
     * 订单状态 WAITPAY：待支付，CANCEL：手动取消，COMPLETED：已支付，CANCELLED：超时未支付，SHIPPED:已发货,FROZEN:已冻结，REFUND:已退款
     */
    private String orderStatus;
    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;
    /**
     * 应支付金额
     */
    private BigDecimal paymentAmount;
    /**
     * 支付方式
     */
    private String paymentChannel;
    /**
     * 第三方支付订单号
     */
    private String outTradeNo;
    /**
     * 支付时间
     */
    private LocalDateTime paymentTime;
    /**
     * 订单来源  PC, WAP,MINIAPP 等
     */
    private String source;
    /**
     * 下单时间
     */
    private LocalDateTime createTime;
    /**
     * 删除标识
     */
    private Integer deleted;
    /**
     * 备注
     */
    private String remark;
}
