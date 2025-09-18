package com.zynn.mrpanda.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @Description: 检索用户信息响应
 * @Author: XingWeiLei
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommtySearchUserVO {

    private Long accountId;
    private Long userId;
    private String userName;
    private String nickName;
    private String fileUrl;
    // 是否是好友
    private Boolean isFriend;
    // 是否被申请
    private Boolean isApply;
    // 包装甲方个人信息接口
    @Deprecated
    private Object extendObj;

}
