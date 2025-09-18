package com.zynn.mrpanda.model.param.commtyapplys;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.zynn.mrpanda.model.param.PageOrderParam;
import java.time.LocalDateTime;

/**
 * @author xingweilei
 * @date 2025-06-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommtyApplysListPageParam extends PageOrderParam {
    /**
     * 发送人ID
     */
    private Long fromId;
}
