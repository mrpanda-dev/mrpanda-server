package com.zynn.mrpanda.model.vo;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品列表VO
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductListVO {

    /**
     * 商品ID
     */
    private Long id;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 商品分类id
     */
    private Long categoryId;

    /**
     * 商品分类名称
     */
    private String categoryName;

    /**
     * 商品价格
     */
    private BigDecimal productPrice;

    /**
     * 原价
     */
    private BigDecimal originalPrice;

    /**
     * 主图URL
     */
    private String mainImageUrl;

    /**
     * 库存数量
     */
    private Integer stockQuantity;

    /**
     * 销量
     */
    private Integer salesCount;

    /**
     * 商品状态：0-待审核，1-在售，2-售罄，3-下架，4-审核失败
     */
    private Integer productStatus;

    /**
     * 商品状态描述
     */
    private String productStatusDesc;

    /**
     * 审核状态：0-待审核，1-审核通过，2-审核失败
     */
    private Integer auditStatus;

    /**
     * 审核状态描述
     */
    private String auditStatusDesc;

    /**
     * 商品标签列表
     */
    private List<String> productTags;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 商品主图文件信息
     */
    private SimpleFileDTO productImage;

    private BigDecimal productValue;
}
