package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 账户统一管理表 - 确保手机号/邮箱全局唯一
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_account")
@AllArgsConstructor
@NoArgsConstructor
public class Account extends Model<Account> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 账户唯一标识
     */
    @TableField("uid")
    private String uid;

    /**
     * 手机号（全局唯一）
     */
    @TableField("phone")
    private String phone;

    /**
     * 邮箱（全局唯一）
     */
    @TableField("email")
    private String email;

    /**
     * 账户类型：USER-普通用户，MERCHANT-商家
     */
    @TableField("account_type")
    private String accountType;

    /**
     * 关联用户ID（当account_type=USER时）
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 关联商家ID（当account_type=MERCHANT时）
     */
    @TableField("merchant_id")
    private Long merchantId;

    /**
     * 账户状态：0-正常，1-冻结，2-注销
     */
    @TableField("status")
    private Integer status;

    /**
     * 密码（MD5加密）
     */
    @TableField("password")
    private String password;

    /**
     * 微信OpenID
     */
    @TableField("wechat_openid")
    private String wechatOpenid;

    /**
     * QQ OpenID
     */
    @TableField("qq_openid")
    private String qqOpenid;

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

    @Override
    protected Serializable pkVal() {
        return this.id;
    }
} 