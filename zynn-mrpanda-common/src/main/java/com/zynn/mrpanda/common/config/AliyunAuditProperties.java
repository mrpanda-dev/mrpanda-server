package com.zynn.mrpanda.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author caibq
 * @date 2025/6/18
 * @description: 阿里云内容审核配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "aliyun.content.audit")
public class AliyunAuditProperties {
    /**
     * AccessKey ID
     */
    private String accessKeyId;

    /**
     * AccessKey Secret
     */
    private String accessKeySecret;

    /**
     * 区域节点
     */
    private String endpoint = "xxxxxxx";

    /**
     * 连接超时时间（毫秒）
     */
    private Integer connectTimeout = 5000;

    /**
     * 读取超时时间（毫秒）
     */
    private Integer readTimeout = 10000;
}
