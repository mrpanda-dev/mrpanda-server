package com.zynn.mrpanda.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.entity.ProductCategory;
import com.zynn.mrpanda.model.vo.ProductCategoryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 商品分类表 Mapper 接口
 *
 */
@Mapper
public interface ProductCategoryMapper extends BaseMapper<ProductCategory> {

    /**
     * 根据商户ID查询该商户的所有分类
     */
    @Select("SELECT * FROM zynn_product_category " +
            "WHERE parent_id = #{merchantId} " +
            "AND is_deleted = 0 " +
            "ORDER BY create_time ASC")
    List<ProductCategoryVO> selectCategoriesByMerchantId(@Param("merchantId") Long merchantId);

    /**
     * 查询该商户分类的最大排序权重
     */
    @Select("SELECT COALESCE(MAX(sort_order), 0) FROM zynn_product_category " +
            "WHERE parent_id = #{merchantId} AND is_deleted = 0")
    Integer selectMaxSortOrderByMerchantId(@Param("merchantId") Long merchantId);

    /**
     * 检查分类名称在该商户下是否重复
     */
    @Select("SELECT COUNT(1) FROM zynn_product_category " +
            "WHERE parent_id = #{merchantId} AND category_name = #{categoryName} " +
            "AND is_deleted = 0 AND id != #{excludeId}")
    int checkCategoryNameExists(@Param("merchantId") Long merchantId,
                                @Param("categoryName") String categoryName,
                                @Param("excludeId") Long excludeId);

    /**
     * 验证分类是否属于指定商户
     */
    @Select("SELECT COUNT(1) FROM zynn_product_category " +
            "WHERE id = #{categoryId} AND parent_id = #{merchantId} AND is_deleted = 0")
    int validateCategoryBelongsToMerchant(@Param("categoryId") Long categoryId,
                                          @Param("merchantId") Long merchantId);
}
