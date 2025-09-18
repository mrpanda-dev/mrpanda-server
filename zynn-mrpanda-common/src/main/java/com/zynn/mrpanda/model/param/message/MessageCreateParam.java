package com.zynn.mrpanda.model.param.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * @author dingpengkai
 * @date 2024-10-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class MessageCreateParam {

    /**
     * 分类 BIZ:业务消息 ，SYSTEM:系统消息
     */
    @NotBlank(message = "消息类型不能为空")
    private String type;

    /**
     * 分类名称
     */
    @NotBlank(message = "类型名称不能为空")
    private String typeName;

    /**
     * 标题
     */
    @NotBlank(message = "标题不能为空")
    private String title;

    /**
     * 内容
     */
    @NotBlank(message = "内容不能为空")
    private String content;

}
