package com.zynn.mrpanda.model.param.usermessage;

import com.zynn.mrpanda.model.param.PageOrderParam;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author dingpengkai
 * @date 2024-10-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class UserMessageListPageParam extends PageOrderParam {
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
}
