package com.zynn.mrpanda.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.entity.Points;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户积分Mapper接口
 */
@Mapper
public interface UserPointsMapper extends BaseMapper<Points> {
} 