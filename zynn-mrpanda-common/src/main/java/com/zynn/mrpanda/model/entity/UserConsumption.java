package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author caibq
 * @date 2025/6/16
 * @description: 用户消费统计
 */
@Data
@TableName("zynn_user_consumption")
public class UserConsumption {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private BigDecimal totalAmount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Integer isDeleted;

    @Version
    private Integer version;

}
