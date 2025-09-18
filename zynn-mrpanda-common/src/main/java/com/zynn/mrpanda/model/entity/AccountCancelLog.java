package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @author caibq
 * @date 2025/7/18
 * @description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_account_cancel_log")
@AllArgsConstructor
@NoArgsConstructor
public class AccountCancelLog {

    private static final long serialVersionUID = 1L;
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long accountId;

    private String reason;

    private Date cancelTime;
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
}
