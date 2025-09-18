package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 人员表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_user")
@AllArgsConstructor
@NoArgsConstructor
public class User extends Model<User> {

    private static final long serialVersionUID=1L;

    /**
     * 主键，唯一标识每条记录
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("uid")
    private String uid;

    /**
     * 手机号
     */
    @TableField("phone")
    private String phone;

    /**
     * 邮箱
     */
    @TableField("email")
    private String email;

    /**
     * 微信
     */
    @TableField(exist = false)
    private String wechatOpenid;

    /**
     * QQ
     */
    @TableField(exist = false)
    private String qqOpenid;

    /**
     * 归属账户ID
     */
    @TableField("account_id")
    private Long accountId;

    /**
     * 密码
     */
    @TableField(exist = false)
    private String password;

    /**
     * 创建时间
     */
    @TableField("add_time")
    private LocalDateTime addTime;

    /**
     * 状态 0：在职，1：离职
     */
    @TableField("state")
    private Integer state;

    /**
     * 昵称
     * @return
     */
    @TableField("nick_name")
    private String nickname;

    /**
     * 头像
     * @return
     */
    @TableField("avatar_file_id")
    private Long avatarFileId ;

    /***
     * 修改昵称时间
     * @return
     */
    @TableField("modify_nick_time")
    private LocalDateTime modifyNickTime;



    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
