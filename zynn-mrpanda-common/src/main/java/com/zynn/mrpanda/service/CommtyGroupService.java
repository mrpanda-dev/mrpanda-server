package com.zynn.mrpanda.service;

import com.zynn.mrpanda.model.entity.CommtyGroup;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.param.commtygroup.CommtyGroupSaveParam;
import com.zynn.mrpanda.model.param.commtygroup.CommtyGroupListPageParam;
import com.zynn.mrpanda.model.dto.CommtyGroupDTO;
import com.zynn.mrpanda.model.vo.CommtyGroupVO;
import com.zynn.mrpanda.model.vo.CommtySingleGroupVO;

import java.util.List;

/**
 * 社区聊天—群列表 服务类
 *
 * @author xingweilei
 * @since 2025-06-23
 */
public interface CommtyGroupService extends IService<CommtyGroup> {

    CommtyGroupVO save(CommtyGroupSaveParam param);

    List<CommtyGroupDTO> list(CommtyGroupListPageParam param);

    List<CommtyGroupVO> officialList();

    List<CommtyGroupDTO> worldList(CommtyGroupListPageParam param);

    CommtySingleGroupVO querySingleGroupInfo(Long groupId);

    List<CommtyGroupVO> addrBookGroupList();

    Boolean disbandGroup(Long groupId);

    Boolean openGroup(Long groupId);

    List<CommtyGroupVO> searchListPage(CommtyGroupListPageParam param);

    Boolean cancelDisbandGroup();
}
