package com.zynn.mrpanda.model.param.user;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zynn.mrpanda.common.config.SensitiveFieldSerializer;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author dingpengkai
 * @description: 账号登录参数
 * @date 2024-05-31
 */
@Data
public class LoginParam {

    /**
     * 用户名 （邮箱）
     */
    @NotBlank(message = "用户名不能为空")
    private String username;
    /**
     * 密码
     */
    @JsonSerialize(using = SensitiveFieldSerializer.class)
    @NotBlank(message = "密码不能为空")
    private String password;

//    /**
//     * 用户ID
//     */
//    @NotNull(message = "用户ID不能为空")
//    private Long userId;
//
//    /**
//     * 1:邮箱 2:手机号
//     */
//    @NotNull(message = "标识不能为空")
//    private int flag;



}
