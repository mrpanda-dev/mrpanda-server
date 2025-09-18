package com.zynn.mrpanda.model.param.user;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author dingpengkai
 * @date 2024-06-07
 */
@Data
public class ModifyPassParam {
    /**
     * 旧密码
     */
    @NotBlank(message = "旧密码不能为空")
    private String oldPass;

    /**
     * 新密码
     */
    @NotBlank(message = "新密码不能为空")
    private String newPass;

}
