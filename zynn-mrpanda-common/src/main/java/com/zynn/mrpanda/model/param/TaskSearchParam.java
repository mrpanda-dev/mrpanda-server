package com.zynn.mrpanda.model.param;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 任务搜索参数
 */
@Data
public class TaskSearchParam extends PageOrderParam{

    /**
     * 搜索关键词（任务标题、商家名称）
     */
    private String keyword;

    /**
     * 任务状态：1-进行中 查询当前时间在游戏时间 并且没有删除 ，2-已结束 查询当前时间大于结束时间或者 已经提前删除的
     */
    private Integer status;

    /**
     * 排序字段：createTime-时间，distance-距离，
     */
    private String orderBy = "createTime";

    /**
     * 排序方向：asc-升序，desc-降序
     */
    private String orderType = "desc";

    /**
     * 用户当前经度（用于计算距离）
     */
    private BigDecimal userLongitude;

    /**
     * 用户当前纬度（用于计算距离）
     */
    private BigDecimal userLatitude;

    /**
     * 我的任务中按照商家类型进行筛选  商家类型：FOOD美食、ENTERTAINMENT娱乐、TRAVEL出行、LIFESTYLE生活（可不传）
     */
    private String merchantType;

    /**
     * 用户账户id  看别人的任务的时候传递
     */
    private Long targetUserAccountId;


}
