package com.zynn.mrpanda.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.entity.UserActivityRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户活动记录Mapper接口
 */
@Mapper
public interface UserActivityRecordMapper extends BaseMapper<UserActivityRecord> {
} 