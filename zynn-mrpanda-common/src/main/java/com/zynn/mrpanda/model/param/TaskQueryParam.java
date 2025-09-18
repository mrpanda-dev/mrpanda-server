package com.zynn.mrpanda.model.param;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 任务查询参数
 *
 * @author
 * @since 2024-12-19
 */
@Data
public class TaskQueryParam {

    private Long merchantId;
    private Integer status;
    private String taskType;
    private String orderBy = "createTime";
    private String orderType = "desc";
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private BigDecimal userLongitude;
    private BigDecimal userLatitude;
}