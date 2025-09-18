package com.zynn.mrpanda.model.param;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @Description:
 * @Author: XingWeiLei
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommtyConversationParam {
    /**
     * 要查询的用户id列表
     */
    private List<Long> userIds;

    /**
     * 要查询的群组id列表
     */
    private List<Long> groupIds;

}
