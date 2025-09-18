package com.zynn.mrpanda.api.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.param.MerchantTaskQueryParam;
import com.zynn.mrpanda.model.param.PublishTaskParam;
import com.zynn.mrpanda.model.param.TaskSearchParam;
import com.zynn.mrpanda.model.vo.MerchantTaskListVO;
import com.zynn.mrpanda.model.vo.MerchantTaskPageVO;
import com.zynn.mrpanda.model.vo.TaskListVO;
import com.zynn.mrpanda.service.TaskService;
import com.zynn.mrpanda.service.UnifiedAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 任务管理控制器
 *
 */
@Slf4j
@RestController
@RequestMapping("/task")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @Autowired
    private UnifiedAuthService unifiedAuthService;


    /**
     * 商家发布任务
     */
    @PostMapping("/publish")
    public R<Boolean> publishTask(@Valid @RequestBody PublishTaskParam param) {
        Boolean res = taskService.publishTask(param);
        return R.ok(res);
    }

    /**
     * 管理任务-商家查询任务列表
     */
    @PostMapping("/list")
    public R<MerchantTaskPageVO> getTaskList(@RequestBody MerchantTaskQueryParam param) {
        // 获取当前商家ID
        Long merchantId = unifiedAuthService.currentUserId();
        param.setMerchantId(merchantId);
        MerchantTaskPageVO result = taskService.getMerchantTaskList(param);

        return R.ok(result);
    }


    /**
     * 管理任务-商家删除任务
     */
    @PostMapping("/remove-ides")
    public R<Boolean> deleteTask(@RequestBody List<Long> taskIds) {
        // 获取当前商家ID
        Long merchantId = unifiedAuthService.currentUserId();
        boolean result = taskService.deleteTask(taskIds, merchantId);
        return R.ok(result);
    }

    /**
     * 用户-所有任务列表
     */
    @PostMapping("/all-list")
    @SaIgnore
    public R<Page<TaskListVO>> getTaskList(@Valid @RequestBody TaskSearchParam param) {
        try {
            Page<TaskListVO> result = taskService.getTaskList(param);
            return R.ok(result);
        } catch (Exception e) {
            log.error("获取任务列表失败", e);
            throw AppException.ofInternal("获取任务列表失败");
        }
    }


}
