package com.zynn.mrpanda.model.dto.activity;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 核销凭证dto
 */
@Data
public class VerifyVoucherDTO {
    @NotBlank(message = "凭证编号不能为空")
    private String voucherCode;

}
