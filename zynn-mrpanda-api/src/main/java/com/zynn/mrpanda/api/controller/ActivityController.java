package com.zynn.mrpanda.api.controller;

import cn.hutool.core.bean.BeanUtil;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.dto.activity.ActivityDTO;
import com.zynn.mrpanda.model.vo.activity.ActivityVO;
import com.zynn.mrpanda.service.ActivityService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.*;

/**
 * 活动控制器
 */
@RestController
@RequestMapping("/activity")
public class ActivityController {

    @Resource
    private ActivityService activityService;

    /**
     * 获取活动列表
     * @return 活动列表
     */
    @GetMapping("/list")
    public R<List<ActivityVO>> getActivityList() {
        List<ActivityDTO> activityList = activityService.getActivityList();
        return R.ok(BeanUtil.copyToList(activityList, ActivityVO.class));
    }

    /**
     * 获取活动详情
     * @param activityId 活动ID
     * @return 活动详情
     */
    @GetMapping("/detail")
    public R<ActivityVO> getActivityDetail(@RequestParam Long activityId) {
        ActivityDTO activityDetail = activityService.getActivityDetail(activityId);
        ActivityVO activityVO = BeanUtil.toBean(activityDetail, ActivityVO.class);
        return R.ok(activityVO);
    }


} 