package com.zynn.mrpanda.model.vo;

import lombok.Data;

import java.util.List;

/**
 * 商品分类VO
 */
@Data
public class ProductCategoryVO {

    /**
     * 分类ID
     */
    private Long id;

    /**
     * 父分类ID
     */
    private Long parentId;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 分类编码
     */
    private String categoryCode;

    /**
     * 分类图标URL
     */
    private String categoryIcon;

    /**
     * 分类层级
     */
    private Integer level;

    /**
     * 排序权重
     */
    private Integer sortOrder;

    /**
     * 商品列表
     */
    private List<ProductListVO> products;

}
