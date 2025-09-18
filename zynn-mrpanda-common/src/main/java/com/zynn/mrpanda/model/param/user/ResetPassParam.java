package com.zynn.mrpanda.model.param.user;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zynn.mrpanda.common.config.SensitiveFieldSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * @author dingpengkai
 * @date 2024-06-07
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ResetPassParam extends RetrievePassParam {
    /**
     * 新密码
     */
    @JsonSerialize(using = SensitiveFieldSerializer.class)
    @NotBlank(message = "新密码不能为空")
    private String password;

}
