package com.zynn.mrpanda.model.param.commtygroup;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.zynn.mrpanda.model.param.PageOrderParam;

import javax.validation.constraints.NotNull;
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
public class CommtyGroupListPageParam extends PageOrderParam {

    /**
     * 群名称
     */
    private String name;
    /**
     * 群分类：关联分类表- type
     */
    private Integer groupType;
}
