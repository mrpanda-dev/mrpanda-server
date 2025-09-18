package com.zynn.mrpanda.model.entity;

import com.baomidou.mybatisplus.annotation.*;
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
 * @author caibq
 * @date 2025/6/20
 * @description: 商家店铺信息审核信息
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_merchant_audit")
@AllArgsConstructor
@NoArgsConstructor
public class MerchantAudit extends Model<MerchantAudit> {


    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 商家账户ID
     */
    @TableField("merchant_account_id")
    private Long merchantAccountId;

    /**
     * 商家名称
     */
    @TableField("merchant_name")
    private String merchantName;

    /**
     * 商家介绍
     */
    @TableField("description")
    private String description;

    /**
     * 商家电话
     */
    @TableField("phone")
    private String phone;

    /**
     * 营业时间
     */
    @TableField("business_hours")
    private String businessHours;

    /**
     * 经度坐标
     */
    @TableField("longitude")
    private BigDecimal longitude;

    /**
     * 纬度坐标
     */
    @TableField("latitude")
    private BigDecimal latitude;

    /**
     * 图片文件ID集合（逗号分隔）
     */
    @TableField("image_file_ids")
    private String imageFileIds;

    /**
     * 商家首图文件ID
     */
    @TableField("cover_image")
    private Integer coverImage;


    /**
     * 审核状态：0-审核中，1-审核通过，-1-审核失败
     */
    @TableField("audit_status")
    private Integer auditStatus;

    /**
     * 审核失败原因
     */
    @TableField("failure_reason")
    private String failureReason;

    /**
     * 失败的字段名称
     */
    @TableField("failed_field_name")
    private String failedFieldName;

    /**
     * 失败的具体内容
     */
    @TableField("failed_content")
    private String failedContent;

    /**
     * 失败的图片文件ID
     */
    @TableField("failed_image_file_id")
    private Long failedImageFileId;

    /**
     * 审核详细信息(JSON格式)
     */
    @TableField("audit_details")
    private String auditDetails;

    /**
     * 审核完成时间
     */
    @TableField("audit_time")
    private LocalDateTime auditTime;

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
     * 是否删除：0-未删除，1-已删除
     */
    @TableField("is_deleted")
    private Integer isDeleted;

    /**
     * 失败的字段名称列表（逗号分隔）
     */
    @TableField("failed_field_names")
    private String failedFieldNames;

    /**
     * 失败字段详情(JSON格式)
     */
    @TableField("failed_field_details")
    private String failedFieldDetails;

    /**
     * 商家地址
     */
    @TableField("address")
    private String address;

    /**
     * 商家类型
     * @return
     */
    @TableField("merchant_type")
    private String merchantType;

    /**
     * 地区
     * @return
     */
    @TableField("area")
    private String area;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }



}
