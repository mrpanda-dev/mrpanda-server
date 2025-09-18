package com.zynn.mrpanda.api.controller;

import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.dao.mapper.ProductCategoryMapper;
import com.zynn.mrpanda.model.dto.ProductCategoryAddDTO;
import com.zynn.mrpanda.model.entity.ProductCategory;
import com.zynn.mrpanda.model.vo.ProductCategoryVO;
import com.zynn.mrpanda.service.ProductCategoryService;
import com.zynn.mrpanda.service.UnifiedAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;


/**
 * 商品分类
 */
@Slf4j
@RestController
@RequestMapping("/product/category")
public class ProductCategoryController {
    @Autowired
    private ProductCategoryService productCategoryService;
    @Autowired
    private UnifiedAuthService unifiedAuthService;

    @Autowired
    private ProductCategoryMapper baseMapper;

    /**
     * 添加商品分类
     */
    @PostMapping("/add")
    public R<Long> addCategory(@Valid @RequestBody ProductCategoryAddDTO addDTO) {
        try {
            Long merchantId = unifiedAuthService.currentUserId();
            addDTO.setMerchantId(merchantId);
            Long result = productCategoryService.addCategory(addDTO);
            return R.ok(result);
        } catch (Exception e) {
            return R.error(null);
        }
    }

    /**
     * 获取商户的所有分类
     */
    @GetMapping("/list")
    public R<List<ProductCategoryVO>> getCategoriesByMerchant(@RequestParam(required = false) Long merchantId) {

        if (merchantId == null) {
            merchantId = unifiedAuthService.currentUserId();
        }
        List<ProductCategoryVO> productCategories = baseMapper.selectCategoriesByMerchantId(merchantId);
        return R.ok(productCategories);
    }
    /**
     * 删除分类
     */
    @GetMapping("/delete")
    public R<Boolean> deleteCategory(@RequestParam Long categoryId) {
        try {
            Long merchantId = unifiedAuthService.currentUserId();
            boolean result = productCategoryService.deleteCategory(categoryId, merchantId);
            return R.ok(result);
        } catch (Exception e) {
            log.error("删除分类失败", e);
            return R.ok(false);
        }
    }

    /**
     * 更新分类信息
     */
    @PostMapping("/update")
    public R<Boolean> updateCategory(@Valid @RequestBody ProductCategoryAddDTO updateDTO) {
        try {
            Long merchantId = unifiedAuthService.currentUserId();
            updateDTO.setMerchantId(merchantId);
            boolean result = productCategoryService.updateCategory(updateDTO.getCategoryId(), updateDTO);
            return R.ok(result);
        } catch (Exception e) {
            log.error("更新分类失败", e);
            return R.ok(false);
        }
    }








}
