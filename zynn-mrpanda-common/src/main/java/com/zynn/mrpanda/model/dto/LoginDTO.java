package com.zynn.mrpanda.model.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author dingpengkai
 * @description: Login数据传输对象
 * @date 2024-05-31
 */
@Data
public class LoginDTO {
    /**
     * token
     */
    private String token;

    /**
     * 用户信息
     */
    private UserInfo user;

    @Data
    public static class UserInfo {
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
         * 微信openid
         */
        private String wechatOpenid;

        /**
         * 姓名
         */
        private String name;

        /**
         * 昵称
         */
        private String nickname;

        /**
         * 本地头像文件id
         */
        private Long thum;

        /**
         * 本地头像文件
         */
        private SimpleFileDTO thumFile;

        /**
         * 外部头像url
         */
        private String head;

        /**
         * 职位ID
         */
        private Long jobId;
        /**
         * 金币余额
         */
        private BigDecimal points;
    }
}
