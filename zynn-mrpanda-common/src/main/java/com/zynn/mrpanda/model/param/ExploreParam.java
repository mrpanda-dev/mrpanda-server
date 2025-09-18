package com.zynn.mrpanda.model.param;

import lombok.Data;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * @author caibq
 * @date 2025/6/12
 * @description:
 */
@Data
public class ExploreParam {
    /**
     * 商家类型：FOOD美食、ENTERTAINMENT娱乐、TRAVEL出行、LIFESTYLE生活（可不传）
     */
    private String merchantType;

    /**
     * 经度
     */
    @NotNull(message = "经度不能为空")
    @DecimalMin(value = "-180.0", message = "经度范围-180~180")
    @DecimalMax(value = "180.0", message = "经度范围-180~180")
    private BigDecimal longitude;

    /**
     * 纬度
     */
    @NotNull(message = "纬度不能为空")
    @DecimalMin(value = "-90.0", message = "纬度范围-90~90")
    @DecimalMax(value = "90.0", message = "纬度范围-90~90")
    private BigDecimal latitude;

}
