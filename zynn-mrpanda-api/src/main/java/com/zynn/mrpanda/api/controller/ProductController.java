package com.zynn.mrpanda.api.controller;

import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.entity.Product;
import com.zynn.mrpanda.model.param.PublishProductParam;
import com.zynn.mrpanda.model.vo.ProductCategoryVO;
import com.zynn.mrpanda.service.ProductCategoryService;
import com.zynn.mrpanda.service.UnifiedAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.zynn.mrpanda.service.ProductService;
import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品相关接口
 */
@Slf4j
@RestController
@RequestMapping("/merchant/product")
public class ProductController {

    @Resource
    private ProductService productService;
    @Autowired
    private ProductCategoryService productCategoryService;
    @Autowired
    private UnifiedAuthService unifiedAuthService;
    /**
     * 发布商品
     */
    @PostMapping("/publish")
    public R<Boolean> publishProduct(@Valid @RequestBody PublishProductParam param) {
        Boolean result = productService.publishProduct(param);
        return R.ok(result);
    }

    /**
     * 获取商户的商品
     */
    @GetMapping("/list")
    public R<List<ProductCategoryVO>> getCategoriesByMerchant(@RequestParam(required = false) Long merchantId) {
        try {
            if (merchantId == null){
                merchantId = unifiedAuthService.currentUserId();
            }
            List<ProductCategoryVO> categories = productCategoryService.getCategoriesByMerchantId(merchantId);
            return R.ok(categories);
        } catch (Exception e) {
            log.error("获取分类列表失败", e);
            return R.ok(null);
        }
    }

    /**
     * 删除商品
     */
    @GetMapping("/delete")
    public R<Boolean> deleteProduct(@RequestParam Long productId) {
        try {
            // 手动更新deleted字段
            boolean result = productService.lambdaUpdate()
                    .eq(Product::getId, productId)
                    .set(Product::getIsDeleted, 1)
                    .set(com.zynn.mrpanda.model.entity.Product::getUpdateTime, LocalDateTime.now())
                    .update();

            return R.ok(result);
        } catch (Exception e) {
            log.error("删除商品失败", e);
            return R.ok(false);
        }
    }



}
