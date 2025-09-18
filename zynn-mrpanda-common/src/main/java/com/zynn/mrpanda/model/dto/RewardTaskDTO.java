package com.zynn.mrpanda.model.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 积分发放任务
 *
 * @author system
 * @since 2024-12-19
 */
@Data
@Builder
public class RewardTaskDTO {
    private Long userId;
    private Long taskId;
    private Integer points;
    private LocalDateTime createTime;
}
