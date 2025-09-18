package com.zynn.mrpanda.model.param;

import lombok.Data;

/**
 * @author caibq
 * @date 2025/6/23
 * @description:  商家任务查询参数
 */
@Data
public class MerchantTaskQueryParam {

    /**
     * 页码
     */
    private Integer pageNum = 1;

    /**
     * 页大小
     */
    private Integer pageSize = 10;

    /**
     * 商家ID
     */
    private Long merchantId;

    /**
     * 任务标题（模糊搜索）
     */
    private String taskCondition;

//    /**
//     * 任务类型：1 支付消费 2 NFC打卡
//     */
//    private Integer taskType;

    /**
     * 任务状态：1-进行中,2-已结束
     */
    private Integer status;

//    /**
//     * 排序字段：create_time, end_time, current_participants
//     */
//    private String orderBy = "create_time";
//
//    /**
//     * 排序方式：asc, desc
//     */
//    private String orderType = "desc";
}
