package com.zynn.mrpanda.model.param.commtyfriendship;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author xingweilei
 * @date 2025-06-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommtyFriendshipUpdateParam {


    /**
     * 目标人ID
     */
    @NotNull(message = "{param.commty.user.id}")
    private Long targetId;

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

    public String getNickName() {
        if (ObjectUtil.isNotNull(nickName)) {
            String newNickName = nickName.trim();
            if (ObjectUtil.isEmpty(newNickName)) {
                return StrUtil.EMPTY;
            }
        }
        return nickName;
    }
}
