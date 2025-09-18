package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 举报记录
 *
 * @author xingweilei
 * @since 2025-08-05
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_commty_report")
@AllArgsConstructor
@NoArgsConstructor
public class CommtyReport extends Model<CommtyReport> {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 举报人账号ID
     */
    @TableField("account_id")
    private Long accountId;

    /**
     * 举报类型ID：群ID/人员ID
     */
    @TableField("report_id")
    private Long reportId;

    /**
     * 举报类型：1-群、2-单聊
     */
    @TableField("report_type")
    private Integer reportType;

    /**
     * 举报理由：1-政治敏感、2-、、、、
     */
    @TableField("report_reason")
    private Integer reportReason;

    /**
     * 举报描述
     */
    @TableField("report_desc")
    private String reportDesc;

    /**
     * 举报图片地址
     */
    @TableField("report_images")
    private String reportImages;

    /**
     * 举报状态：0-未处理、1-已处理。。。
     */
    @TableField("status")
    private Integer status;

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
