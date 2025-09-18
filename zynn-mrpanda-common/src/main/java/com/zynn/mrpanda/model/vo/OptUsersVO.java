package com.zynn.mrpanda.model.vo;

import lombok.Data;

/**
 * @author dingpengkai
 * @date 2024-06-06
 */
@Data
public class OptUsersVO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 账户唯一ID
     */
    private String uid;
    /**
     * 邮箱
     */
    private String email;

    /**
     * 昵称
     */
    private String nickname;
    /**
     * 用户名
     */
    private String name;
    /**
     * 账户名
     */
    private String accountName;

}
