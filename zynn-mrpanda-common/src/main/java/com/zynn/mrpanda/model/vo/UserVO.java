package com.zynn.mrpanda.model.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import lombok.Data;

/**
 * 用户资料VO
 * 包含用户完整的个人信息和积分状态
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserVO {


    /**
     * 昵称
     */
    private String nickname;


    /**
     * 头像文件id
     */
    private Long avatarFileId;



    /**
     * 头像文件
     */
    private SimpleFileDTO avatarFile;


    /**
     * 账户类型
     */
    private String accountType;



}
