package com.zynn.mrpanda.service;


import com.zynn.mrpanda.model.dto.activity.ActivityDTO;

import java.util.List;

/**
 * 活动Service接口
 */
public interface ActivityService {

    /**
     * 获取活动列表
     * @return 活动列表
     */
    List<ActivityDTO> getActivityList();

    /**
     * 获取活动详情
     * @param activityId 活动ID
     * @return 活动详情
     */
    ActivityDTO getActivityDetail(Long activityId);

    /**
     * 获取活动规则
     * @param activityId 活动ID
     * @return 活动规则
     */
    String getActivityRules(Long activityId);
} 