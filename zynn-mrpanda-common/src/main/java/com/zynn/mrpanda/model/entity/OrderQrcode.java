package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author caibq
 * @date 2025/7/22
 * @description: 订单二维码
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("zynn_order_qrcode")
public class OrderQrcode implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private String qrcodeContent;

    private Date expireTime;
    /**
     * 0未使用 1已核销 2已过期
     */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
