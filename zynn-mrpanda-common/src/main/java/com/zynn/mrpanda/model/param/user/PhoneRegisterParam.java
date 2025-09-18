package com.zynn.mrpanda.model.param.user;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zynn.mrpanda.common.config.SensitiveFieldSerializer;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author:  dingpengkai
 * @date:  2024/8/7 15:39
 */
@Data
public class PhoneRegisterParam {

    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空")
    private String phone;
    
    /**
     * 密码
     */
    @JsonSerialize(using = SensitiveFieldSerializer.class)
    @NotBlank(message = "密码不能为空")
    private String password;

    /**
     * 重复密码
     */
    @JsonSerialize(using = SensitiveFieldSerializer.class)
    @NotBlank(message = "重复密码不能为空")
    private String repeatPassword;

    /**
     * 验证码
     */
    @NotBlank(message = "验证码不能为空")
    private String captcha;



}
