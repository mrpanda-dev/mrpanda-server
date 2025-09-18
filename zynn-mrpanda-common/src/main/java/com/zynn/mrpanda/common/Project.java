package com.zynn.mrpanda.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author dingpengkai
 * @description: 项目信息
 * @date 2024-08-23
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class Project {
    /**
     * 项目名称
     */
    private String name;
    /**
     * 项目描述
     */
    private String desc;

    /**
     * 订单代号
     */
    private String orderCode;
}
