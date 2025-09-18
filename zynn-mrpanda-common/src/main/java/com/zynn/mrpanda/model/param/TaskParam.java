package com.zynn.mrpanda.model.param;

import lombok.Data;

/**
 * @author caibq
 * @date 2025/7/8
 * @description:
 */
@Data
public class TaskParam {

    private Long taskId;

    /***
     * 商家id
     */
    private Long merchantId;

    /**
     * 分享平台
     */
    private String platform; // "twitter" 或 "instagram"


}
