package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.dao.mapper.ProductCategoryMapper;
import com.zynn.mrpanda.dao.mapper.ProductMapper;
import com.zynn.mrpanda.model.dto.ProductCategoryAddDTO;
import com.zynn.mrpanda.model.entity.ProductCategory;
import com.zynn.mrpanda.model.param.ProductQueryParam;
import com.zynn.mrpanda.model.vo.ProductCategoryVO;
import com.zynn.mrpanda.service.ProductCategoryService;
import com.zynn.mrpanda.service.ProductService;
import com.zynn.mrpanda.service.UnifiedAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;


/**
 * 商品分类服务类
 */
@Service
@Slf4j
public class ProductCategoryServiceImpl extends ServiceImpl<ProductCategoryMapper, ProductCategory> implements ProductCategoryService {

    @Autowired
    private ProductMapper productMapper;



    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addCategory(ProductCategoryAddDTO addDTO) {
        // 1. 验证分类名称重复
        validateCategoryNameUnique(addDTO.getMerchantId(), addDTO.getCategoryName(), null);

        // 2. 生成分类编码
        String categoryCode = generateCategoryCode(addDTO);

        // 3. 计算排序权重
        Integer sortOrder = calculateSortOrder(addDTO.getMerchantId(), addDTO.getSortOrder());

        // 4. 创建分类对象
        ProductCategory category = new ProductCategory()
                .setParentId(addDTO.getMerchantId())  // parentId就是商户ID
                .setCategoryName(addDTO.getCategoryName())
                .setCategoryCode(categoryCode)
                .setSortOrder(sortOrder)
                .setLevel(1)  // 固定为1级分类
                .setIsActive(1)
                .setIsDeleted(0);

        // 5. 保存到数据库
        this.save(category);
        return category.getId();
    }

    @Override
    public List<ProductCategoryVO> getCategoriesByMerchantId(Long merchantId) {
        List<ProductCategoryVO> productCategories = baseMapper.selectCategoriesByMerchantId(merchantId);
        for (ProductCategoryVO productCategory : productCategories) {
            productCategory.setProducts(productMapper.selectProductList(merchantId,  productCategory.getId()));
        }
        return  productCategories;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCategory(Long categoryId, Long merchantId) {
        // 1. 验证分类是否属于当前商户
        if (baseMapper.validateCategoryBelongsToMerchant(categoryId, merchantId) == 0) {
            throw new RuntimeException("无权限删除该分类");
        }

        // 2. 执行软删除
        ProductCategory updateCategory = new ProductCategory();
        updateCategory.setId(categoryId);
        updateCategory.setIsDeleted(1);


        return this.updateById(updateCategory);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCategory(Long categoryId, ProductCategoryAddDTO updateDTO) {
        // 1. 验证分类是否属于当前商户
        if (baseMapper.validateCategoryBelongsToMerchant(categoryId, updateDTO.getMerchantId()) == 0) {
            throw new RuntimeException("分类不存在或无权限修改");
        }

        // 2. 验证分类名称重复（排除自己）
        validateCategoryNameUnique(updateDTO.getMerchantId(), updateDTO.getCategoryName(), categoryId);

        // 3. 更新分类信息
        ProductCategory updatedCategory = new ProductCategory();
        updatedCategory.setId(categoryId);
        updatedCategory.setCategoryName(updateDTO.getCategoryName());

        if (updateDTO.getSortOrder() != null) {
            updatedCategory.setSortOrder(updateDTO.getSortOrder());
        }

        boolean result = this.updateById(updatedCategory);

        if (result) {
            log.info("成功更新商品分类: merchantId={}, categoryId={}, categoryName={}",
                    updateDTO.getMerchantId(), categoryId, updateDTO.getCategoryName());
        }

        return result;
    }

    @Override
    public ProductCategory getCategoryById(Long categoryId, Long merchantId) {
        // 验证权限并获取分类
        if (baseMapper.validateCategoryBelongsToMerchant(categoryId, merchantId) == 0) {
            return null;
        }
        return this.getById(categoryId);
    }

    /**
     * 验证分类名称唯一性
     */
    private void validateCategoryNameUnique(Long merchantId, String categoryName, Long excludeId) {
        Long excludeIdValue = excludeId != null ? excludeId : -1L;
        int count = baseMapper.checkCategoryNameExists(merchantId, categoryName, excludeIdValue);
        if (count > 0) {
            throw new RuntimeException("该分类名称已存在");
        }
    }

    /**
     * 生成分类编码
     */
    private String generateCategoryCode(ProductCategoryAddDTO addDTO) {
        if (addDTO.getCategoryCode() != null && !addDTO.getCategoryCode().isEmpty()) {
            return addDTO.getCategoryCode();
        }

        // 自动生成编码：商户ID-时间戳后4位
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(9);
        return addDTO.getMerchantId() + "-" + timestamp;
    }

    /**
     * 计算排序权重
     */
    private Integer calculateSortOrder(Long merchantId, Integer inputSortOrder) {
        if (inputSortOrder != null && inputSortOrder > 0) {
            return inputSortOrder;
        }


        Integer maxSortOrder = baseMapper.selectMaxSortOrderByMerchantId(merchantId);
        return maxSortOrder + 10;
    }





}
