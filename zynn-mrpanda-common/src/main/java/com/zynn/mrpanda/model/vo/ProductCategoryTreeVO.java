package com.zynn.mrpanda.model.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品分类树形结构VO
 */
@Data
public class ProductCategoryTreeVO {

    private Long id;
    private Long parentId;
    private String categoryName;
    private String categoryCode;
    private String categoryIcon;
    private String categoryImage;
    private String description;
    private Integer sortOrder;
    private Integer level;
    private Integer isActive;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /**
     * 子分类列表
     */
    private List<ProductCategoryTreeVO> children;
}