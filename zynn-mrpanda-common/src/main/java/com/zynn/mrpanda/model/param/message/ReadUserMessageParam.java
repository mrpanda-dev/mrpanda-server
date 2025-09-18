package com.zynn.mrpanda.model.param.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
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
public class ReadUserMessageParam {

    /**
     * 用户消息记录ID集合 (集合中只传入 -1 代表全部)
     */
    @NotEmpty(message = "用户消息记录ID不能为空")
    private Set<Long> ids;

    /**
     * 读状态 0：未读，1：已读
     */
    @NotNull(message = "读状态不能为空")
    private Integer isRead;

}
