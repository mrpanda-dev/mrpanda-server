package com.zynn.mrpanda.model.param.user;

import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author dingpengkai
 * @date 2024-06-17
 */
@Builder
@Data
public class UserUpdateParam {

    /**
     * 用户id
     */
    @NotNull(message = "用户id不能为空")
    private Long id;

    /**
     * 姓名
     */
    private String name;
    /**
     * 电话
     */
    private String phone;
    /**
     * 职位id
     */
    private Long jobId;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像 (文件id)
     */
    private Long thum;

    /**
     * 头像 url
     */
    private String head;
}
