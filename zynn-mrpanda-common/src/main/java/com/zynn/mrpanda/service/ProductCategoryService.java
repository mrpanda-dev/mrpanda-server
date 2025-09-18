package com.zynn.mrpanda.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.dto.ProductCategoryAddDTO;
import com.zynn.mrpanda.model.entity.ProductCategory;
import com.zynn.mrpanda.model.vo.ProductCategoryVO;

import java.util.List;

/**
 * 商品分类服务类
 */
public interface ProductCategoryService extends IService<ProductCategory> {

    /**
     * 添加商品分类
     */
    Long addCategory(ProductCategoryAddDTO addDTO);

    /**
     * 根据商户ID获取该商户的所有分类
     */
    List<ProductCategoryVO> getCategoriesByMerchantId(Long merchantId);

    /**
     * 删除分类（软删除）
     */
    boolean deleteCategory(Long categoryId, Long merchantId);

    /**
     * 更新分类信息
     */
    boolean updateCategory(Long categoryId, ProductCategoryAddDTO updateDTO);

    /**
     * 根据分类ID获取分类详情
     */
    ProductCategory getCategoryById(Long categoryId, Long merchantId);

}

