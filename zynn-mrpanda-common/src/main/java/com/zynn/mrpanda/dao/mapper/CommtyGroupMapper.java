package com.zynn.mrpanda.dao.mapper;

import com.zynn.mrpanda.model.dto.CommtyGroupDTO;
import com.zynn.mrpanda.model.entity.CommtyGroup;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.param.commtygroup.CommtyGroupListPageParam;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 社区聊天—群列表 Mapper 接口
 *
 * @author xingweilei
 * @since 2025-06-23
 */
public interface CommtyGroupMapper extends BaseMapper<CommtyGroup> {

    List<CommtyGroupDTO> queryWorldList(@Param("pageSize") Integer pageSize, @Param("accountId") Long accountId);

    List<CommtyGroupDTO> queryGroupList(@Param("param") CommtyGroupListPageParam param, @Param("accountId") Long accountId);

    List<CommtyGroupDTO> queryOfficialList();

    List<CommtyGroup> queryJoinedGroupList(@Param("accountId") Long currentUserId);

    List<CommtyGroup> queryAddrBookGroupList(@Param("accountId") Long accountId, @Param("groupIds") List<Long> groupIds);

    List<CommtyGroupDTO> searchListPage(@Param("param") CommtyGroupListPageParam param, @Param("accountId") Long accountId);
}
