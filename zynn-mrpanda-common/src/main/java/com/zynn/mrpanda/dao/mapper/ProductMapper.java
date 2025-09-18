package com.zynn.mrpanda.dao.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zynn.mrpanda.model.entity.Product;
import com.zynn.mrpanda.model.param.ProductQueryParam;
import com.zynn.mrpanda.model.vo.ProductListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * 商品表 Mapper 接口
 *
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    /**
     * 分页查询商家商品列表
     */
    List<ProductListVO> selectProductList(@Param("accountId") Long accountId, @Param("categoryId") Long categoryId);
}
