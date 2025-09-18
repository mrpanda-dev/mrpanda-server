package com.zynn.mrpanda.dao.mapper;

import com.zynn.mrpanda.model.dto.CommtyFriendshipDTO;
import com.zynn.mrpanda.model.entity.CommtyFriendship;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.vo.CommtySearchUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 社区聊天-好友关系表 Mapper 接口
 *
 * @author xingweilei
 * @since 2025-06-23
 */
public interface CommtyFriendshipMapper extends BaseMapper<CommtyFriendship> {

    List<CommtyFriendshipDTO> queryList(@Param("accountId") Long accountId);

    List<CommtySearchUser> queryUserByName(@Param("userName") String userName, @Param("currentUserId") Long currentUserId);
}
