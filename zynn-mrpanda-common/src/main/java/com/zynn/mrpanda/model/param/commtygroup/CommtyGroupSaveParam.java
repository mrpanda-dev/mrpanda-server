package com.zynn.mrpanda.model.param.commtygroup;
import com.zynn.mrpanda.common.annotation.NotBlankSpaces;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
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
public class CommtyGroupSaveParam {
        
    /**
     * 群名称
     */
    @Size(max = 16, message = "{param.commty.group.name.size}")
    @NotBlankSpaces(message = "{param.commty.group.name}")
    private String name;

    /**
     * 群分类：关联分类表- type
     */
    @NotNull(message = "{param.commty.group.type}")
    @Min(value = 1, message = "{param.commty.group.type.error}")
    private Integer groupType;

    /**
     * 群成员ID
     */
    @Size(max = 30, message = "{param.commty.group.create.member.limit}")
    private Set<Long> memberIds = new HashSet<>();
}
