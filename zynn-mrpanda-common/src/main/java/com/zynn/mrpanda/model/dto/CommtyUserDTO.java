package com.zynn.mrpanda.model.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

/**
 * 社区聊天-个人信息表
 *
 * @author xingweilei
 * @since 2025-06-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommtyUserDTO {
    /**
     * 主键
     */
    private Long id;
    /**
     * 账号ID
     */
    private Long accountId;
    /**
     * 用户已建群数量
     */
    private Integer groupNum;
    /**
     * 用户可建上限
     */
    private Integer groupLimit;
    /**
     * 用户连接IM token，默认永久有效
     */
    private String token;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
