package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author caibq
 * @date 2025/7/23
 * @description:
 */

@Data
@TableName("zynn_mall_goods")
public class MallGoods {

    @TableId
    private Long id;

    private String name;

    private Integer points;

    private String clientType; // app/h5

    private String currency;   // HKD/USDT/ETH等

    private BigDecimal price;

    private Integer status;    // 0下架 1上架

    private Integer sort;

    private Date createTime;

    private Date updateTime;

}
