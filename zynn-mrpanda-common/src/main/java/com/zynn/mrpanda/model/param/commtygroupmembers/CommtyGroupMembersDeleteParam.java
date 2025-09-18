package com.zynn.mrpanda.model.param.commtygroupmembers;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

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
public class CommtyGroupMembersDeleteParam {
        
    /**
     * 群ID
     */
    @NotNull(message = "{param.commty.group.id}")
    private Long groupId;

    @NotNull(message = "{param.commty.remove.member.ids}")
    @Size(max = 100, message = "{param.commty.group.once.member.limit}")
    private Set<Long> memberIds;
}
