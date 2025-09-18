package com.zynn.mrpanda.model.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 添加商品分类DTO
 */
@Data
public class ProductCategoryAddDTO {

    /**
     * 分类id
     */
    private Long categoryId;


    /**
     * 商户ID  账户id 不需要前端传递
     */
    private Long merchantId;

    /**
     * 分类名称
     */
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 100, message = "分类名称长度不能超过100字符")
    private String categoryName;

    /**
     * 分类编码（可选）
     */
    @Size(max = 50, message = "分类编码长度不能超过50字符")
    private String categoryCode;

    /**
     * 排序权重（可选，默认自动分配）
     */
    private Integer sortOrder;


}
