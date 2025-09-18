package com.zynn.mrpanda.model.param.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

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
public class DelUserMessageParam {

    /**
     * 用户消息记录ID集合 (集合中只传入 -1 代表全部)
     */
    @NotEmpty(message = "用户消息记录ID不能为空")
    private Set<Long> ids;

}
