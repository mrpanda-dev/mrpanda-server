package com.zynn.mrpanda.model.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

/**
 * 社区聊天-好友申请记录表
 *
 * @author xingweilei
 * @since 2025-06-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommtyApplysDTO {
    /**
     * 主键
     */
    private Long id;
    /**
     * 发送人ID
     */
    private Long fromId;
    /**
     * 目标人ID
     */
    private Long targetId;
    /**
     * 附加信息
     */
    private String extra;
    /**
     * 申请状态：0-未通过、1-已添加、2-可查看
     */
    private Integer status;
    /**
     * 昵称
     */
    private String nickName;

    /**
     * 头像
     */
    private String fileUrl;
}
