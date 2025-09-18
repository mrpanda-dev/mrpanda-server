package com.zynn.mrpanda.dao.mapper;

import com.zynn.mrpanda.model.dto.CommtyApplysDTO;
import com.zynn.mrpanda.model.entity.CommtyApplys;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 社区聊天-好友申请记录表 Mapper 接口
 *
 * @author xingweilei
 * @since 2025-06-23
 */
@Mapper
public interface CommtyApplysMapper extends BaseMapper<CommtyApplys> {

    List<CommtyApplysDTO> queryApplyInfo(@Param("accountId") long accountId);
    Boolean removeApply(@Param("accountId") long accountId, @Param("targetId") long targetId);
}
