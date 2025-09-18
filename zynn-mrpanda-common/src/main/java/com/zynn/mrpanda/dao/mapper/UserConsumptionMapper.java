package com.zynn.mrpanda.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.entity.UserConsumption;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author caibq
 * @date 2025/6/16
 * @description: 用户消费表
 */
@Mapper
public interface UserConsumptionMapper extends BaseMapper<UserConsumption> {
}
