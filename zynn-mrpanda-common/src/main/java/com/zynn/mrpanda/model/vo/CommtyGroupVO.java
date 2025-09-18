package com.zynn.mrpanda.model.vo;

import cn.hutool.core.annotation.Alias;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

/**
 * 社区聊天—群列表 VO
 * @author xingweilei
 * @date 2025-06-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommtyGroupVO {

    /**
     * 群ID
     */
    @Alias("id")
    private Long groupId;

    /**
     * 群名称
     */
    @Alias("name")
    private String groupName;
    /**
     * 群分类：关联分类表- type
     */
    private Integer groupType;
    /**
     * 群主账号ID
     */
    private Long ownerId;
    /**
     * 群公告
     */
    private String notice;
    /**
     * 群状态：0-已解散、1-正常、2-待开放(世界-可看)
     */
    private Integer status;
    /**
     * 群成员数
     */
    private Integer groupUserNum;

    /**
     * 群头像
     */
    private String fileUrl;
}
