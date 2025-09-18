package com.zynn.mrpanda.model.param.auth;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zynn.mrpanda.common.config.SensitiveFieldSerializer;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 统一注册参数
 *
 * @author dingpengkai
 * @since 2024-12-26
 */
@Data
public class UnifiedRegisterParam {

    /**
     * 账户类型：USER-普通用户，MERCHANT-商家
     */
    @NotBlank(message = "账户类型不能为空")
    @Pattern(regexp = "^(USER|MERCHANT)$", message = "账户类型只能是USER或MERCHANT")
    private String accountType;

    /**
     * 手机号
     */
//    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 邮箱
     */
    @Pattern(regexp = "^.+@.+$", message = "邮箱格式不正确")
    private String email;

    /**
     * 密码
     */
    @JsonSerialize(using = SensitiveFieldSerializer.class)
    @NotBlank(message = "密码不能为空")
    @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d)[a-zA-Z\\d]{8,12}$",
            message = "密码必须由8-12位的字母和数字组成")
    private String password;

    /**
     * 确认密码
     */
    @JsonSerialize(using = SensitiveFieldSerializer.class)
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;

    /**
     * 验证码
     */
    @NotBlank(message = "验证码不能为空")
    private String captcha;
} 