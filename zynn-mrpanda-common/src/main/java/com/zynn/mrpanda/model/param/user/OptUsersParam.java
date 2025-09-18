package com.zynn.mrpanda.model.param.user;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author dingpengkai
 * @description: 手机号登录参数
 * @date 2024-06-06
 */
@Data
public class OptUsersParam {
    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空")
    private String phone;
    /**
     * 验证码
     */
    @NotBlank(message = "验证码不能为空")
    private String captcha;
}
