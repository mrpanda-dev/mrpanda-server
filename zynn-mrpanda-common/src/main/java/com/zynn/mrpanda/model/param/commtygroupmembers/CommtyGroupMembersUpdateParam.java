package com.zynn.mrpanda.model.param.commtygroupmembers;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.validation.constraints.Max;
import javax.validation.constraints.NotEmpty;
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
public class CommtyGroupMembersUpdateParam {

    /**
     * 群ID
     */
    @NotNull(message = "{param.commty.group.id}")
    private Long groupId;

    @Size(max = 16, message = "{param.commty.group.name.size}")
    private String name;

    /**
     * 免打扰：0-关闭、1-开启
     */
    private Boolean dontDisturb;

    /**
     * 置顶：0-关闭、1-开启
     */
    private Boolean isTop;

    /**
     * 保存通讯录：0-关闭、1-开启
     */
    private Boolean saveAddrList;

    /**
     * 群公告
     */
    @Size(max = 1024, message = "{param.commty.group.notice.size}")
    private String notice;

    /**
     * 群备注
     */
    @Size(max = 16, message = "{param.commty.group.notes.size}")
    private String notes;

    public String getName() {
        if (ObjectUtil.isNotNull(name)) {
            String newName = name.trim();
            if (ObjectUtil.isEmpty(newName)) {
                return null;
            }
        }
        return name;
    }

    public String getNotice() {
        if (ObjectUtil.isNotNull(notice)) {
            String newNotice = notice.trim();
            if (ObjectUtil.isEmpty(newNotice)) {
                return StrUtil.EMPTY;
            }
        }
        return notice;
    }

    public String getNotes() {
        if (ObjectUtil.isNotNull(notes)) {
            String newNotes = notes.trim();
            if (ObjectUtil.isEmpty(newNotes)) {
                return StrUtil.EMPTY;
            }
        }
        return notes;
    }
}
