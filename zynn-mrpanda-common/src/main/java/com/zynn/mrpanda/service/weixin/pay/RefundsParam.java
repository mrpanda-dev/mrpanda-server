package com.zynn.mrpanda.service.weixin.pay;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author dingpengkai
 * @date 2024-07-19
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class RefundsParam {

    @NotNull(message = "订单号不能为空")
    private String orderNo;

    @NotBlank(message = "openId不能为空")
    private String openId;
}
