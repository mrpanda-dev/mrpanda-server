package com.zynn.mrpanda.model.param.commtyapplys;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * @author xingweilei
 * @date 2025-06-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommtyApplysSaveParam {
        
    /**
     * 发送人ID
     */
    private Long fromId;

    /**
     * 目标人ID
     */
    @NotNull(message = "{param.commty.friend.id}")
    private Long targetId;

    /**
     * 附加信息
     */
    @Size(max = 50, message = "{param.commty.apply.extra.size}")
    private String extra;

    public String getExtra() {
        if (ObjectUtil.isNotNull(extra)) {
            String newExtra = extra.trim();
            if (ObjectUtil.isEmpty(newExtra)) {
                return StrUtil.EMPTY;
            }
        }
        return extra;
    }
}
