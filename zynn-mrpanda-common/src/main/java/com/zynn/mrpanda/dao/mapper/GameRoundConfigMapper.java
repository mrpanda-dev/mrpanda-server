package com.zynn.mrpanda.dao.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.dto.GameDTO;
import com.zynn.mrpanda.model.entity.GameRoundConfig;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 游戏轮次配置Mapper接口
 *
 */
@Mapper
public interface GameRoundConfigMapper extends BaseMapper<GameRoundConfig>{

    List<GameDTO> selectRoundAreas(Long sessionId);
}
