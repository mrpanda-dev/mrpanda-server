package com.zynn.mrpanda.model.param.auth;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zynn.mrpanda.common.config.SensitiveFieldSerializer;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 统一重置密码参数
 *
 * @author dingpengkai
 * @since 2024-12-26
 */
@Data
public class UnifiedResetPasswordParam {

    /**
     * 账户类型：USER-普通用户，MERCHANT-商家
     */
    @NotBlank(message = "账户类型不能为空")
    @Pattern(regexp = "^(USER|MERCHANT)$", message = "账户类型只能是USER或MERCHANT")
    private String accountType;

    /**
     * 登录账号（手机号或邮箱）
     */
    @NotBlank(message = "登录账号不能为空")
    private String account;

    /**
     * 验证码
     */
    @NotBlank(message = "验证码不能为空")
    private String captcha;

    /**
     * 新密码
     */
    @JsonSerialize(using = SensitiveFieldSerializer.class)
    @NotBlank(message = "新密码不能为空")
    @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d)[a-zA-Z\\d]{8,12}$",
            message = "密码必须由8-12位的字母和数字组成")
    private String newPassword;

    /**
     * 确认新密码
     */
    @JsonSerialize(using = SensitiveFieldSerializer.class)
    @NotBlank(message = "确认新密码不能为空")
    private String confirmNewPassword;
} 