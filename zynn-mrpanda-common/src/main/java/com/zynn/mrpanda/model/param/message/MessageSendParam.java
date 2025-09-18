package com.zynn.mrpanda.model.param.message;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.Set;

/**
 * @author dingpengkai
 * @date 2024-10-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class MessageSendParam {

    /**
     * 接收人ID集合
     */
    @NotEmpty(message = "用户ID不能为空")
    private Set<Long> userIds;

    /**
     * 消息ID (跟下面消息内容 二选一)
     */
    private Long messageId;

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

}
