package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;

import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 社区聊天—群成员表
 *
 * @author xingweilei
 * @since 2025-06-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_commty_group_members")
@AllArgsConstructor
@NoArgsConstructor
public class CommtyGroupMembers extends Model<CommtyGroupMembers> {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 群ID
     */
    @TableField("group_id")
    private Long groupId;

    /**
     * 账号ID
     */
    @TableField("account_id")
    private Long accountId;

    /**
     * 群成员类型：1-群主、2-普通成员
     */
    @TableField("user_type")
    private Integer userType;

    /**
     * 群成员状态：1-已入群、
     */
    @TableField("join_type")
    private Integer joinType;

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

    /**
     * 保存通讯录：0-关闭、1-开启
     */
    @TableField("save_addr_list")
    private Boolean saveAddrList;

    /**
     * 群备注
     */
    @TableField(value = "notes", updateStrategy = FieldStrategy.IGNORED)
    private String notes;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 加入时间
     */
    @TableField(value = "join_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime joinTime;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
