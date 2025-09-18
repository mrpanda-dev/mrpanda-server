package com.zynn.mrpanda.model.param;


import lombok.Data;

/**
 * 商品列表查询参数
 */
@Data
public class ProductQueryParam {

//    /**
//     * 商品名称（模糊查询）
//     */
//    private String productName;

    /**
     * 商品分类ID
     */
    private Long categoryId;

//    /**
//     * 商品状态：0-待审核，1-在售，2-售罄，3-下架，4-审核失败
//     */
//    private Integer productStatus;

    /**
     * 商家id
     */
    private Long merchantId;

}
