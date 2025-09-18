package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author caibq
 * @date 2025/6/16
 * @description:平台消费统计表
 */
@Data
@TableName("zynn_platform_consumption")
public class PlatformConsumption {
    @TableId(type = IdType.AUTO)
    private Long id;

    private BigDecimal totalAmount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @Version
    private Integer version;
}
