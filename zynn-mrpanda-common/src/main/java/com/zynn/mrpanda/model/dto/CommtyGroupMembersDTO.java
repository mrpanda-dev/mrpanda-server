package com.zynn.mrpanda.model.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 社区聊天—群成员表
 *
 * @author xingweilei
 * @since 2025-06-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommtyGroupMembersDTO {

    /**
     * 群ID
     */
    private Long groupId;
    /**
     * 账号ID
     */
    private Long accountId;
    /**
     * 账号名
     */
    private String userName;
    /**
     * 群成员名称
     */
    private String nickName;
    /**
     * 群成员类型：1-群主、2-普通成员
     */
    private Integer userType;
    /**
     * 群成员状态：1-已入群、
     */
    private Integer joinType;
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
     * 用户头像
     */
    private String fileUrl;

    /**
     * 群备注
     */
    private String notes;
}
