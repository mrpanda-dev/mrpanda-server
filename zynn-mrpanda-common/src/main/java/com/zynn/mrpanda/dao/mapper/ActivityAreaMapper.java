package com.zynn.mrpanda.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.zynn.mrpanda.model.entity.ActivityArea;
import com.zynn.mrpanda.model.vo.RoundAreaVO;
import com.zynn.mrpanda.model.vo.activity.ActivityAreaVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 活动区域Mapper接口
 */
@Mapper
public interface ActivityAreaMapper extends BaseMapper<ActivityArea> {
    /**
     * 查询当前时间范围内的轮次并处理区域淘汰逻辑
     * @return 需要淘汰的区域ID，如果没有则返回null
     */
    RoundAreaVO selectAndProcessCurrentRoundArea();

    /**
     * 根据场次id 获取最大轮数
     * @return
     */
    Integer selectMaxRoundBySessionId(Long sessionId);

    /**
     * 查询区域的用户信息
     * @param sessionId
     * @param userId
     * @return
     */
    List<ActivityAreaVO> selectAreaList(Long sessionId, Long userId);
}