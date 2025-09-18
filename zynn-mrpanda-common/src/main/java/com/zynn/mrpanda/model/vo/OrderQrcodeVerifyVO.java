package com.zynn.mrpanda.model.vo;

import lombok.Data;

/**
 * @author caibq
 * @date 2025/7/23
 * @description:
 */
@Data
public class OrderQrcodeVerifyVO {

    /**
     * 状态码：1核销成功 2已核销 不可重复核销
     */
    private Integer status;

}
