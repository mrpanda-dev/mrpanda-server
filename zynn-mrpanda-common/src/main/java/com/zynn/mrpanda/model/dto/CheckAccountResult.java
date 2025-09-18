package com.zynn.mrpanda.model.dto;

import lombok.Data;

/**
 * @author dingpengkai
 * @date 2024-11-25
 */
@Data
public class CheckAccountResult {

    /**
     * 状态 0：未注册，1：已注册
     */
    private Integer state;
}
