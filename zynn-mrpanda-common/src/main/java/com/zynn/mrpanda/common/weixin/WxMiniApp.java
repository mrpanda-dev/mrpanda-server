package com.zynn.mrpanda.common.weixin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author dingpengkai
 * @description: 小程序配置
 * @date 2024-07-29
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WxMiniApp {
    private String appName;
    private String appId;
    private String appSecret;
}
