package com.zynn.mrpanda.model.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

/**
 * 社区聊天-个人信息表 VO
 * @author xingweilei
 * @date 2025-06-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommtyUserVO {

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
     * 用户昵称
     */
    private String nickName;
    /**
     * 用户头像
     */
    private String fileUrl;
}
