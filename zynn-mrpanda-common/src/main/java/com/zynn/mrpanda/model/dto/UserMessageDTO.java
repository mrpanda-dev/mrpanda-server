package com.zynn.mrpanda.model.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户消息记录表
 *
 * @author dingpengkai
 * @since 2024-10-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class UserMessageDTO {
    /**
     * 用户消息记录id
     */
    private Long id;
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 消息id
     */
    private Long messageId;
    /**
     * 是否已读 0：未读，1：已读
     */
    private Integer isRead;
    /**
     * 已读时间
     */
    private LocalDateTime readTime;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 消息
     */
    private MessageDTO message;
}
