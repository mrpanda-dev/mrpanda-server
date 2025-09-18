package com.zynn.mrpanda.model.param;


import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 发布商品参数
 */
@Data
public class PublishProductParam {

    /**
     * 商品名称
     */
    @NotBlank(message = "商品名称不能为空")
    private String productName;

    /**
     * 商品分类ID
     */
    @NotNull(message = "商品分类不能为空")
    private Long categoryId;

    /**
     * 商品价格
     */
    @NotNull(message = "商品价格不能为空")
    @Positive(message = "商品价格必须大于0")
    private BigDecimal productPrice;

    /**
     * 原价
     */
    private BigDecimal originalPrice;

    /**
     * 商品描述
     */
    private String productDescription;

//    /**
//     * 商品图片文件ID列表 后续详情用
//     */
//    private List<Long> productImageIds;

    /**
     * 主图文件ID
     */
    private Long mainImageId;

    /**
     * 商品标签 1新品 2 招牌 3推荐
     */
    private Integer productTagId;
//    private List<String> productTags;

    /**
     * 库存数量
     */
    private Integer stockQuantity;

//    /**
//     * 将图片文件ID列表转换为逗号分隔的字符串
//     */
//    public String getProductImagesAsString() {
//        if (CollectionUtils.isEmpty(productImageIds)) {
//            return null;
//        }
//        return productImageIds.stream()
//                .map(String::valueOf)
//                .collect(Collectors.joining(","));
//    }

//    /**
//     * 将标签列表转换为逗号分隔的字符串
//     */
//    public String getProductTagsAsString() {
//        if (CollectionUtils.isEmpty(productTags)) {
//            return null;
//        }
//        return String.join(",", productTags);
//    }
}
