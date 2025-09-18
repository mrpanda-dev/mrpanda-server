package com.zynn.mrpanda.model.vo;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Banner VO
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BannerVO {

    /**
     * Banner ID
     */
    private Long id;

    /**
     * Banner名称
     */
    private String bannerName;

    /**
     * banner图片地址
     */
    private String imageUrl;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}