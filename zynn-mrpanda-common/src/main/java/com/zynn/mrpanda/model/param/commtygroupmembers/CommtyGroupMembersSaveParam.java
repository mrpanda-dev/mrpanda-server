package com.zynn.mrpanda.model.param.commtygroupmembers;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Set;

/**
 * @author xingweilei
 * @date 2025-06-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommtyGroupMembersSaveParam {
        
    /**
     * 群ID
     */
    @NotNull(message = "{param.commty.group.id}")
    private Long groupId;

    @NotNull(message = "{param.commty.add.member.ids}")
    @Size(max = 100, message = "{param.commty.group.once.member.limit}")
    private Set<Long> memberIds;
}
