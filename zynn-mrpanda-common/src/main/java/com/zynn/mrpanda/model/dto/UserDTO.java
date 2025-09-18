package com.zynn.mrpanda.model.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author dingpengkai
 * @date 2024-06-06
 */
@Data
public class UserDTO {

    /**
     * token
     */
    private String token;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 账户唯一ID
     */
    private String uid;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 归属账户ID
     */
    private Long accountId;

    /**
     * 创建时间
     */
    private LocalDateTime addTime;

    /**
     * 姓名
     */
    private String name;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像 (文件id)
     */
    private Long thum;

    /**
     * 头像
     */
    private FileDTO thumFile;

    /**
     * 外部头像url
     */
    private String head;

    /**
     * 职位ID
     */
    private Long jobId;

}



