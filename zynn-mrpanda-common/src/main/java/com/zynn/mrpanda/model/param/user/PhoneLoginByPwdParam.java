package com.zynn.mrpanda.model.param.user;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zynn.mrpanda.common.config.SensitiveFieldSerializer;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 手机号 + 密码登录
 *
 * @author: dingpengkai
 * @date: 2024/9/13 15:47
 */
@Data
public class PhoneLoginByPwdParam {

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


}
