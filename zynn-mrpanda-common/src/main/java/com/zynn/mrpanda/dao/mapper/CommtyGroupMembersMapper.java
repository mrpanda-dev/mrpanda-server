package com.zynn.mrpanda.dao.mapper;

import com.zynn.mrpanda.model.dto.CommtyGroupMembersDTO;
import com.zynn.mrpanda.model.entity.CommtyGroupMembers;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.vo.CommtyGroupVO;
import com.zynn.mrpanda.model.vo.CommtySearchGroupUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * 社区聊天—群成员表 Mapper 接口
 *
 * @author xingweilei
 * @since 2025-06-23
 */
public interface CommtyGroupMembersMapper extends BaseMapper<CommtyGroupMembers> {

    List<CommtyGroupMembersDTO> groupMemberList(@Param("accountId") Long accountId, @Param("groupId") Long groupId);

    List<CommtyGroupMembersDTO> queryGroupNoJoinedMemberList(@Param("accountId") Long accountId, @Param("groupId") Long groupId);

    void saveOrUpdateJoinMembersBatch(@Param("joinMembers") List<CommtyGroupMembers> joinMembers);

    List<CommtySearchGroupUser> queryUserByName(@Param("userName") String userName, @Param("currentUserId") Long currentUserId, @Param("groupIds") Set<Long> keySet);

    List<CommtyGroupVO> searchGroupByGroupIds(@Param("currentUserId") Long currentUserId, @Param("groupIds") List<Long> groupIds);
}
