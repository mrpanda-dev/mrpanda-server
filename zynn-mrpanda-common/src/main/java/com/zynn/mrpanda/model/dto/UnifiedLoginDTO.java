package com.zynn.mrpanda.model.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 统一登录响应DTO
 *
 * @author dingpengkai
 * @since 2024-12-26
 */
@Data
public class UnifiedLoginDTO {

    /**
     * 访问令牌
     */
    private String token;

    /**
     * 账户类型：USER-普通用户，MERCHANT-商家
     */
    private String accountType;

    /**
     * 账户信息
     */
    private AccountInfo accountInfo;

    /**
     * 用户信息（当accountType=USER时）
     */
    private UserProfile userProfile;

    /**
     * 商家信息（当accountType=MERCHANT时）
     */
    private MerchantProfile merchantProfile;

    @Data
    public static class AccountInfo {
        private Long accountId;
        private String uid;
        private String phone;
        private String email;
        private Integer status;
        private LocalDateTime createTime;
    }

    @Data
    public static class UserProfile {
        private Long userId;
        private String uid;
        private String name;
        private String nickname;
        private Long thumFileId;
        private String head;
        private Long jobId;
        private LocalDateTime createTime;
    }

    @Data
    public static class MerchantProfile {
        private Long merchantId;
        private String uid;
        private String merchantName;
        private String contactName;
        private String merchantType;
        private String businessLicense;
        private String address;
        private String description;
        private Long logoFileId;
        private Integer status;
        private String auditRemark;
        private LocalDateTime auditTime;
        private LocalDateTime createTime;
        private String directorCode;
    }
} 