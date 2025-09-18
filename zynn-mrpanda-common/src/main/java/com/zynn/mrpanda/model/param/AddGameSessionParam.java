package com.zynn.mrpanda.model.param;

import lombok.Data;

/**
 * @author caibq
 * @date 2025/7/17
 * @description:
 */
@Data
public class AddGameSessionParam {

    /**
     * 日期
     */
    private String sessionDate;

    /**
     * 每场多长时间
     */
    private Integer sessionTime;

}
