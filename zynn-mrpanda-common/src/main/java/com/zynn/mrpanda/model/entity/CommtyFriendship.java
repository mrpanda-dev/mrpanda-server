package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;

import java.io.Serializable;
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
@TableName("zynn_commty_friendship")
@AllArgsConstructor
@NoArgsConstructor
public class CommtyFriendship extends Model<CommtyFriendship> {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 发送人ID
     */
    @TableField("from_id")
    private Long fromId;

    /**
     * 目标人ID
     */
    @TableField("target_id")
    private Long targetId;

    /**
     * 好友昵称-默认用户昵称
     */
    @TableField(value = "nick_name", updateStrategy = FieldStrategy.IGNORED)
    private String nickName;

    /**
     * 免打扰：0-关闭、1-开启
     */
    @TableField("dont_disturb")
    private Boolean dontDisturb;

    /**
     * 置顶：0-关闭、1-开启
     */
    @TableField("is_top")
    private Boolean isTop;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
