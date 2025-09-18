package com.zynn.mrpanda.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.entity.Points;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

public interface PointsMapper extends BaseMapper<Points> {

    /**
     * 原子性增加用户积分
     * @param userId 用户ID
     * @param pointsChange 积分变动
     * @return 影响行数
     */
    int atomicAddPoints(@Param("userId") Long userId,
                        @Param("pointsChange") BigDecimal pointsChange);

    /**
     * 插入或更新用户积分（处理用户不存在的情况）
     */
    int insertOrUpdatePoints(@Param("userId") Long userId,
                             @Param("pointsChange") BigDecimal pointsChange);

    Points getPointsForRecord(Long userId);
}
