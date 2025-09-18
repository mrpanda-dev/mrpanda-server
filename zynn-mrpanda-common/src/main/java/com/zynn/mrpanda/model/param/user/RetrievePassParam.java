package com.zynn.mrpanda.model.param.user;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author dingpengkai
 * @description: 忘记密码参数
 * @date 2024-06-07
 */
@Data
public class RetrievePassParam {
    /**
     * 邮箱
     */
    private String email;
    /**
     * 手机号
     */
    private String phone;
    /**
     * 验证码
     */
    @NotBlank(message = "验证码不能为空")
    private String captcha;
}
