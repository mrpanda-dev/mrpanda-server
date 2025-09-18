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
 * 商家表
 *
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("zynn_merchant")
@AllArgsConstructor
@NoArgsConstructor
public class Merchant extends Model<Merchant> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 商家唯一标识
     */
    @TableField("uid")
    private String uid;

    /**
     * 关联账户ID
     */
    @TableField("account_id")
    private Long accountId;

    /**
     * 商家名称
     */
    @TableField("merchant_name")
    private String merchantName;

    /**
     * 联系人姓名
     */
    @TableField("contact_name")
    private String contactName;

    /**
     * 商家类型：FOOD美食、ENTERTAINMENT 娱乐、TRAVEL 出行、LIFESTYLE 生活
     */
    @TableField("merchant_type")
    private String merchantType;

    /**
     * 营业执照号
     */
    @TableField("business_license")
    private String businessLicense;

    /**
     * 商家地址
     */
    @TableField("address")
    private String address;

    /**
     * 商家简介
     */
    @TableField("description")
    private String description;

    /**
     * 商家Logo文件ID
     */
    @TableField("logo_file_id")
    private Long logoFileId;

    /**
     * 商家状态：0-未激活，1-已激活
     */
    @TableField("status")
    private Integer status;

    /**
     * 审核备注
     */
    @TableField("audit_remark")
    private String auditRemark;

    /**
     * 审核时间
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
     * 商家电话
     */
    @TableField("phone")
    private String phone;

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
     * 营业时间（格式：08:00-22:00）
     */
    @TableField("business_hours")
    private String businessHours;

    /**
     * 图片文件ID集合（逗号分隔）
     */
    @TableField("image_file_ids")
    private String imageFileIds;

//    /**
//     * 理事编号
//     * @return
//     */
//    @TableField("director")
//    private String director;

    /**
     * 商家首图文件ID
     * @return
     */
    @TableField("cover_image")
    private Integer coverImage;

    /**
     * 审核状态  0  审核中  1  审核通过  -1  审核失败  2 发布商家信息有待审核状态
     * @return
     */
    @TableField("audit_status")
    private Integer auditStatus;

    /**
     * 理事码
     * @return
     */
    @TableField("director_code")
    private String directorCode;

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