package com.zynn.mrpanda.model.param;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 积分变动请求参数
 */
@Data
public class PointsChangeParam {

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 商家ID（可选）
     */
    private Long merchantId;

    /**
     * 积分变动数量（正数为增加，负数为减少）
     */
    @NotNull(message = "积分变动数量不能为空")
    private BigDecimal pointsChange;

    /**
     * 记录类型
     */
    @NotNull(message = "记录类型不能为空")
    private Integer recordType;

    /**
     * 积分来源类型
     */
    @NotNull(message = "积分来源类型不能为空")
    private String sourceType;

    /**
     * 来源ID
     */
    private Long sourceId;

    /**
     * 记录标题
     */
    @NotNull(message = "记录标题不能为空")
    private String title;

    /**
     * 详细描述
     */
    private String description;

    /**
     * 备注信息
     */
    private String remark;


}
