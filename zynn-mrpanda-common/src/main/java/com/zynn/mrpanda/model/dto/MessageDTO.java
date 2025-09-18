package com.zynn.mrpanda.model.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * 消息
 *
 * @author dingpengkai
 * @since 2024-10-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class MessageDTO {
    /**
     * 消息id
     */
    private Long id;
    /**
     * 分类 BIZ:业务消息 ，SYSTEM:系统消息
     */
    private String type;
    /**
     * 分类名称
     */
    private String typeName;
    /**
     * 标题
     */
    private String title;
    /**
     * 内容
     */
    private String content;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
