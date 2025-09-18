package com.zynn.mrpanda.model.param;

import lombok.Data;

/**
 * @author caibq
 * @date 2025/6/26
 * @description: nfc请求打卡的参数
 */
@Data
public class NfcTaskParam {

    /**
     * userId
     */
    private Long userId;

    /**
     * 打卡商户id
     */
    private Long merchantId;




}
