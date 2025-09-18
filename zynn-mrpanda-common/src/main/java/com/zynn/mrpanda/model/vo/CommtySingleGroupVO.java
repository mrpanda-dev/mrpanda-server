package com.zynn.mrpanda.model.vo;

import cn.hutool.core.annotation.Alias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 社区聊天—群信息 VO
 * @author xingweilei
 * @date 2025-06-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommtySingleGroupVO {

    /**
     * 群ID
     */
    @Alias("id")
    private Long groupId;

    /**
     * 群名称
     */
    @Alias("name")
    private String groupName;
    /**
     * 群分类：关联分类表- type
     */
    private Integer groupType;
    /**
     * 群主账号ID
     */
    private Long ownerId;
    /**
     * 群公告
     */
    private String notice;

    /**
     * 群成员数
     */
    private Integer groupUserNum;

    /**
     * 群头像
     */
    private String fileUrl;

    /**
     * 群成员信息
     */
    private CommtyGroupMembersVO memberInfo;
}
