package com.zynn.mrpanda.model.param.user;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author dingpengkai
 * @date 2024-11-25
 */
@Data
public class CheckAccountParam {

    /**
     * 账号
     */
    @NotBlank(message = "账号不能为空")
    private String account;

    /**
     * 类型 1：手机号，2：邮箱
     */
    @NotNull(message = "类型不能为空")
    private Integer type;
}
