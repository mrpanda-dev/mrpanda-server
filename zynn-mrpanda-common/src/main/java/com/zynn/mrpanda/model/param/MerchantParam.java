package com.zynn.mrpanda.model.param;


import lombok.Data;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 商家信息更新参数
 */
@Data
public class MerchantParam {

    /**
     * 商家名称
     */
    @NotBlank(message = "商家名称不能为空")
    private String merchantName;



    /**
     * 商家类型：1 美食、2 娱乐、3 出行、4 生活
     */
    private String merchantType; // 商家类型：美食、娱乐、出行、生活


    /**
     * 商家地址
     */
    @NotBlank(message = "商家地址不能为空")
    private String address;

    /**
     * 商家介绍
     */
    private String description; // 商家介绍

    /**
     * 商家首图 id
     */
    private Integer coverImage;

    /**
     * 商家电话
     */
    @NotBlank(message = "商家电话不能为空")
    private String phone;

    /**
     * 商家经度
     */
    private BigDecimal longitude; // 经度

    /**
     * 商家纬度
     */
    private BigDecimal latitude; // 纬度

    /**
     * 营业时间
     */
    @NotBlank(message = "营业时间不能为空")
    private String businessHours; // 营业时间 07:00-15:00

    /**
     * 商家相册ids
     */
    private List<Long> imageFileIds; // 图片文件ID列表

    /**
     * 理事编号
     */
    private String director; // 理事编号

    /**
     * 商家地区
     */
    @NotBlank(message = "地区不能为空")
    private String area;

    /**
     * 将图片文件ID列表转换为逗号分隔的字符串
     * @return 逗号分隔的文件ID字符串，如果列表为空则返回null
     */
    public String getImageFileIdsAsString() {
        if (CollectionUtils.isEmpty(imageFileIds)) {
            return null;
        }
        return imageFileIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }







}
