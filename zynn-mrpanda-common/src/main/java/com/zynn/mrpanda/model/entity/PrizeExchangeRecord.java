package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 奖品兑换记录实体类
 */
@Data
@TableName("zynn_prize_exchange_record")
public class PrizeExchangeRecord {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 奖品ID
     */
    private Long prizeId;

    /**
     * 兑换码
     */
    private String exchangeCode;

    /**
     * 消耗积分
     */
    private Integer pointsUsed;

    /**
     * 状态：0-未兑换，1-已兑换
     */
    private Integer status;

    /**
     * 兑换时间
     */
    private Date exchangeTime;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 是否删除：0-未删除，1-已删除
     */
    private Integer isDeleted;
} 