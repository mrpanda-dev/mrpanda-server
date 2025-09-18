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
import java.time.LocalDateTime;

/**
 * 分享记录表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_share_record")
@AllArgsConstructor
@NoArgsConstructor
public class ShareRecord extends Model<ShareRecord> {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 任务ID
     */
    @TableField("task_id")
    private Long taskId;

    /**
     * 分享平台：TWITTER, INSTAGRAM
     */
    @TableField("platform")
    private String platform;

    /**
     * 分享ID（用于验证）
     */
    @TableField("share_id")
    private String shareId;

    /**
     * 分享URL
     */
    @TableField("share_url")
    private String shareUrl;

    /**
     * 分享内容
     */
    @TableField("share_content")
    private String shareContent;

    /**
     * 分享状态：1-有效 0-无效
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;

}
