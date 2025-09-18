package com.zynn.mrpanda.service;

import com.zynn.mrpanda.model.entity.CommtyGroupMembers;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.param.commtygroupmembers.CommtyGroupMembersDeleteParam;
import com.zynn.mrpanda.model.param.commtygroupmembers.CommtyGroupMembersSaveParam;
import com.zynn.mrpanda.model.param.commtygroupmembers.CommtyGroupMembersUpdateParam;
import com.zynn.mrpanda.model.dto.CommtyGroupMembersDTO;
import java.util.List;
import java.util.Set;

/**
 * 社区聊天—群成员表 服务类
 *
 * @author xingweilei
 * @since 2025-06-23
 */
public interface CommtyGroupMembersService extends IService<CommtyGroupMembers> {

    Boolean save(CommtyGroupMembersSaveParam param);

    Boolean update(CommtyGroupMembersUpdateParam param);

    Boolean delete(Long id);

    List<CommtyGroupMembersDTO> groupMemberList(Long groupId);

    void saveMemberBatch(Long groupId, Set<Long> memberIds);

    Boolean joinGroup(Long groupId);

    Boolean kickOutGroup(Long groupId);

    List<CommtyGroupMembersDTO> groupNoJoinedMemberList(Long groupId);

    Boolean kickUsersOutGroup(CommtyGroupMembersDeleteParam param);
}
