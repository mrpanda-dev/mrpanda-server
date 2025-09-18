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
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 人员信息表
 *
 * @author dingpengkai
 * @since 2024-06-06
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_user_info")
@AllArgsConstructor
@NoArgsConstructor
public class UserInfo extends Model<UserInfo> {

    private static final long serialVersionUID=1L;

    /**
     * 主键，唯一标识每条记录
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 归属用户id
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 姓名
     */
    @TableField("name")
    private String name;

    /**
     * 昵称
     */
    @TableField("nickname")
    private String nickname;

    /**
     * 头像 (文件id)
     */
    @TableField("thum")
    private Long thum;

    /**
     * 外部头像url
     */
    @TableField("head")
    private String head;

    /**
     * 职位ID
     */
    @TableField("job_id")
    private Long jobId;

    /**
     * 金币余额
     */
    @TableField("points")
    private BigDecimal points;

    /**
     * 创建时间
     */
    @TableField("add_time")
    private LocalDateTime addTime;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
