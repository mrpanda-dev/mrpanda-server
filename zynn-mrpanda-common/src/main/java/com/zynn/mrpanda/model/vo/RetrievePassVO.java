package com.zynn.mrpanda.model.vo;

import lombok.Data;

import java.util.Set;

/**
 * @author dingpengkai
 * @description: 视图对象
 * @date 2024-06-07
 */
@Data
public class RetrievePassVO {
    /**
     * 用户ID
     */
    private Set<Long> userIds;
}
