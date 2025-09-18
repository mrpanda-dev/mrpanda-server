package com.zynn.mrpanda.model.vo;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 订单表 VO
 * @author dingpengkai
 * @date 2024-08-01
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderVO {
    /**
     * 订单id
     */
    private Long id;
    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 用户id
     */
    private Long userId;
    /**
     * 订单状态 WAITPAY：待支付，CANCEL：已取消，COMPLETED：已完成，REFUND:退款
     */
    private String orderStatus;
    /**
     * 应支付金额
     */
    private BigDecimal paymentAmount;
    /**
     * 货币
     */
    private String currency;

    /**
     * 下单时间
     */
    private LocalDateTime createTime;
    /**
     * 删除标识
     */
    private Integer deleted;


    /**
     * 是否使用 优惠券 判断优惠券标识
     */
    private Boolean isCoupon;

    /**
     * 商家名称
     */
    private String merchantName;

    /**
     * 商品名称
     */
    private String productName;


    /**
     * 用户昵称
     */
    private String userNickname;
    
    /**
     * 商品数量
     */
    private Integer itemCount;
    
    /**
     * 商品图片ID列表（多个用逗号分隔）
     */
    private String productImageIds;
    
    /**
     * 订单商品种类数量
     */
    private Integer itemCategoryCount;

    /**
     * 图片信息
     */
    private List<SimpleFileDTO> productImages;

    /**
     * 商家图片
     */
    private SimpleFileDTO merchantImage;

    /**
     * 订单类型
     */
    private String orderType;

    /**
     * 方法是把productImageIds字符串转成List<Long> 格式
     */
    @JsonIgnore
    public List<Long> getProductImageIdList() {
        return Arrays.stream(productImageIds.split(","))
                .filter(StringUtils::isNotBlank)
                .map(String::trim)
                .map(Long::valueOf)
                .collect(Collectors.toList());
    }


}
