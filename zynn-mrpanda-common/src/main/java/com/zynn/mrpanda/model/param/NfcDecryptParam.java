package com.zynn.mrpanda.model.param;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author caibq
 * @date 2025/7/10
 * @description: NFC解密请求参数
 */
@Data
public class NfcDecryptParam {

    /**
     * 加密后的数据
     */
    private String data;
}
