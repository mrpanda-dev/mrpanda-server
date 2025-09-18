package com.zynn.mrpanda.model.vo;

import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商家信息VO
 */
@Data
public class MerchantInfoVO {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 商家唯一标识
     */
    private String uid;

    /**
     * 商家名称
     */
    private String merchantName;

    /**
     * 联系人姓名
     */
    private String contactName;

    /**
     * 商家类型：1-美食，2-娱乐，3-出行，4-生活
     */
    private String merchantType;

    /**
     * 营业执照号
     */
    private String businessLicense;

    /**
     * 商家地址
     */
    private String address;

    /**
     * 商家简介/描述
     */
    private String description;

    /**
     * 商家Logo文件ID
     */
    private Long logoFileId;

    /**
     * 商家状态：0-未激活，1-已激活
     */
    private Integer status;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 商家联系电话
     */
    private String phone;

    /**
     * 经度坐标
     */
    private BigDecimal longitude;

    /**
     * 纬度坐标
     */
    private BigDecimal latitude;

    /**
     * 营业时间（格式：08:00-22:00）
     */
    private String businessHours;

    /**
     * 理事编号
     */
    private String director;

    /**
     * 相册图片
     */
    private List<SimpleFileDTO> imageFiles;

    /**
     * 封面图
     */
    private SimpleFileDTO coverFile;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 失败原因
     */
    private String failureReason;

    /**
     * 审核状态
     */
    private Integer auditStatus;

    /**
     * 地区
     */
    private String area;

}
