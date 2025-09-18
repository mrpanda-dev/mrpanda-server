package com.zynn.mrpanda.model.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author dingpengkai
 * @date 2024-06-21
 */
@Data
public class UserCommonDTO {
    /**
     * 用户ID
     */
    private Long userId;

//    /**
//     * 账户唯一ID
//     */
//    private String uid;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 状态 0：在职，1：离职
     */
    private Integer state;

//    /**
//     * 用户详细信息
//     */
//    private UserInfoCommonDTO userInfo;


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
    private Long thum;

    /**
     * 头像文件
     */
    private SimpleFileDTO thumFile;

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
