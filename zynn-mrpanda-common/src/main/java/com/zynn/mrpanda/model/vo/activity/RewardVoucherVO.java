package com.zynn.mrpanda.model.vo.activity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 奖励凭证响应VO
 * 用于返回给前端的凭证信息
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RewardVoucherVO {

    /**
     * 凭证主键ID
     */
    private Long id;

    /**
     * 凭证编号（唯一标识）
     * 用于生成二维码和核销验证
     */
    private String voucherCode;

    /**
     * 凭证状态
     * 0-未使用，1-已使用，2-已过期
     */
    private Integer status;

    /**
     * 凭证状态描述
     * 如：未使用、已使用、已过期
     */
    private String statusDesc;

    /**
     * 奖励类型
     * 如：小礼品、优惠券、积分等
     */
    private String rewardType;

    /**
     * 奖励描述
     * 具体的奖励内容说明
     */
    private String rewardDesc;

    /**
     * 凭证过期时间
     * 超过此时间凭证将无法使用
     */
    private LocalDateTime expireTime;

    /**
     * 二维码图片URL
     * 前端可直接使用此URL显示二维码
     */
    private String qrCodeUrl;

    /**
     * 凭证创建时间
     * 用户获得奖励的时间
     */
    private LocalDateTime createTime;


    /**
     * 日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date sessionDate;

    /**
     * 场次序号
     */
    private Integer sessionSort;

    /**
     * 开始时间
     */
    @JsonFormat(pattern = "HH:mm:ss")
    private Date startTime;

    /**
     * 结束时间
     */
    @JsonFormat(pattern = "HH:mm:ss")
    private Date endTime;


    /**
     * 核验 1领取成功  0身份验证失败 2 凭证已被领取
     */
    private Integer verifyStatus;
}