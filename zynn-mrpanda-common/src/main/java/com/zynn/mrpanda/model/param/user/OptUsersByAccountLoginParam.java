package com.zynn.mrpanda.model.param.user;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zynn.mrpanda.common.config.SensitiveFieldSerializer;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author dingpengkai
 * @date 2024-06-06
 */
@Data
public class OptUsersByAccountLoginParam {
    /**
     * 手机号
     */
    @NotBlank(message = "账号名不能为空")
    private String username;
    /**
     * 验证码
     */
    @JsonSerialize(using = SensitiveFieldSerializer.class)
    @NotBlank(message = "密码不能为空")
    private String password;

    /**
     * 1:邮箱 2:手机号
     */
    @NotNull(message = "标识不能为空")
    private int flag;
}
