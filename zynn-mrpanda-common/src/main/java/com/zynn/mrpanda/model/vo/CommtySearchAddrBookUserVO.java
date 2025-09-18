package com.zynn.mrpanda.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @Description: 从用户通讯录检索的用户信息
 * @Author: XingWeiLei
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class CommtySearchAddrBookUserVO {

    private List<CommtySearchUser> userList;
    private List<CommtySearchGroupUser> groupList;


}
