package com.zynn.mrpanda.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.entity.SessionElimination;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 场次淘汰记录Mapper接口
 */
@Mapper
public interface SessionEliminationMapper extends BaseMapper<SessionElimination> {

    @Select("select * from zynn_session_elimination where area_id = #{areaId} and session_id = #{sessionId}")
    SessionElimination selectElimination(Long areaId, Long sessionId);
}
