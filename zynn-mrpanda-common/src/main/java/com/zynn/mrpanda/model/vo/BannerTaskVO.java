package com.zynn.mrpanda.model.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;


@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BannerTaskVO {

    /**
     * BannerTask ID
     */
    private Long id;

    /**
     * 分享文本模板
     */
    private String shareTextTemplate;

    /**
     * 分享图片URL
     */
    private String shareImageUrl;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}