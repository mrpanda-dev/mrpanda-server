package com.zynn.mrpanda.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.entity.Product;
import com.zynn.mrpanda.model.param.ProductQueryParam;
import com.zynn.mrpanda.model.param.PublishProductParam;
import com.zynn.mrpanda.model.vo.ProductListVO;

import java.util.List;

/**
 * 商品表服务类
 *
 */
public interface ProductService extends IService<Product> {

    /**
     * 发布商品
     */
    Boolean publishProduct(PublishProductParam param);

    /**
     * 获取商家商品列表
     */
    List<ProductListVO> getProductList(Long merchantId, Long id);

    /**
     * 根据商品ID列表批量获取商品信息
     * @param itemIds 商品ID列表
     * @return 商品信息列表
     */
    List<Product> getProductsByIds(List<Long> itemIds);
}
