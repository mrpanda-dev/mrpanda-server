package com.zynn.mrpanda.model.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 人员信息表
 *
 * @author dingpengkai
 * @since 2024-06-06
 */
@Data
public class UserInfoDTO {

     static final long serialVersionUID=1L;

    /**
     * 主键，唯一标识每条记录
     */
    private Long id;

    /**
     * 归属用户id
     */
    private Long userId;

    /**
     * 姓名
     */
    private String name;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像
     */
    private String thum;

    /**
     * 职位ID
     */
    private Long jobId;

    /**
     * 金币余额
     */
    private BigDecimal points;

    /**
     * 创建时间
     */
    private LocalDateTime addTime;




}
