package com.zynn.mrpanda.service;

import com.zynn.mrpanda.model.dto.CommtyFriendshipDTO;
import com.zynn.mrpanda.model.entity.CommtyFriendship;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.param.commtyfriendship.CommtyFriendshipUpdateParam;

import java.util.List;

/**
 * 社区聊天-好友关系表 服务类
 *
 * @author xingweilei
 * @since 2025-06-23
 */
public interface CommtyFriendshipService extends IService<CommtyFriendship> {

    Boolean update(CommtyFriendshipUpdateParam param);

    String delete(Long id);

    List<CommtyFriendshipDTO> queryList();

    Boolean saveFriendship(Long fromId, Long targetId, String nickName, String extra);

    Boolean queryIsFriend(Long targetId);
}
