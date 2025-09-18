package com.zynn.mrpanda.model.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 社区聊天-好友关系表
 *
 * @author xingweilei
 * @since 2025-06-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommtyFriendshipDTO {
    /**
     * 发送人ID
     */
    private Long fromId;
    /**
     * 目标人ID
     */
    private Long accountId;
    /**
     * 账号名
     */
    private String userName;
    /**
     * 好友昵称-默认用户昵称
     */
    private String nickName;
    /**
     * 免打扰：0-关闭、1-开启
     */
    private Boolean dontDisturb;
    /**
     * 置顶：0-关闭、1-开启
     */
    private Boolean isTop;
    /**
     * 头像
     */
    private String fileUrl;
}
