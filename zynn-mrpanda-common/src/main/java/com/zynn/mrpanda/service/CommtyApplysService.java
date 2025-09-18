package com.zynn.mrpanda.service;

import com.zynn.mrpanda.model.entity.CommtyApplys;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.param.commtyapplys.CommtyApplysSaveParam;
import com.zynn.mrpanda.model.param.commtyapplys.CommtyApplysUpdateParam;
import com.zynn.mrpanda.model.param.commtyapplys.CommtyApplysListPageParam;
import com.zynn.mrpanda.model.dto.CommtyApplysDTO;
import java.util.List;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
/**
 * 社区聊天-好友申请记录表 服务类
 *
 * @author xingweilei
 * @since 2025-06-23
 */
public interface CommtyApplysService extends IService<CommtyApplys> {

    String save(CommtyApplysSaveParam param);

    String update(CommtyApplysUpdateParam param);

    Boolean delete(Long id);

    Page<CommtyApplysDTO> listPage(CommtyApplysListPageParam param);

    List<CommtyApplysDTO> queryApplyInfo();

    Boolean queryIsApply(Long targetId);
}
