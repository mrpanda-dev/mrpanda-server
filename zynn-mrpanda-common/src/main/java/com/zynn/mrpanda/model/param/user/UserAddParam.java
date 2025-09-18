package com.zynn.mrpanda.model.param.user;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author dingpengkai
 * @date 2024-06-17
 */
@Data
public class UserAddParam {
    /**
     * 姓名
     */
    @NotBlank(message = "姓名不能为空")
    private String name;
    /**
     * 电话
     */
    @NotBlank(message = "电话不能为空")
    private String phone;
    /**
     * 职位id
     */
    @NotNull(message = "职位id不能为空")
    private Long jobId;

    /**
     * 部门ID
     */
    private Long sectionId;
}
