package com.zynn.mrpanda.service;

import com.zynn.mrpanda.model.entity.ActivityArea;
import com.zynn.mrpanda.model.vo.activity.ActivityAreaVO;

import java.util.List;

/**
 * 活动区域服务接口
 */
public interface ActivityAreaService {

    /**
     * 创建活动区域
     * @param activityId 活动ID
     * @param sessionId 场次ID
     * @param areas 区域列表
     * @return 创建的区域列表
     */
    List<ActivityArea> createActivityAreas(Long activityId, Long sessionId, List<ActivityArea> areas);
    
    /**
     * 设置区域淘汰时间
     * @param sessionId 场次ID
     * @return 区域列表
     */
    boolean setupAreaTimes(Long sessionId);

    /**
     * 区域信息
     * @param areaId
     * @return
     */
    ActivityAreaVO getAreaById(Long areaId);
}