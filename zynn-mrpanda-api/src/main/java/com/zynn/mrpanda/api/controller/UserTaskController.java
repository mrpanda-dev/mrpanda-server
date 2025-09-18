package com.zynn.mrpanda.api.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.param.TaskParam;
import com.zynn.mrpanda.model.param.TaskQueryParam;
import com.zynn.mrpanda.model.param.TaskSearchParam;
import com.zynn.mrpanda.model.vo.ShareVO;
import com.zynn.mrpanda.model.vo.TaskDetailVO;
import com.zynn.mrpanda.model.vo.TaskListVO;
import com.zynn.mrpanda.service.TaskParticipationService;
import com.zynn.mrpanda.service.UnifiedAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

/**
 * 用户任务控制器
 *
 */
@Slf4j
@RestController
@RequestMapping("/user/task")
public class UserTaskController {

    @Autowired
    private TaskParticipationService taskParticipationService;

    @Resource
    private UnifiedAuthService unifiedAuthService;


    /**
     * 获取-我的任务列表
     */
    @PostMapping("/my-list")
    public R<Page<TaskListVO>> getTaskList(@Valid @RequestBody TaskSearchParam param) {
        try {
            Long userId = unifiedAuthService.currentUserId();
            Page<TaskListVO> result = taskParticipationService.getTaskList(param, userId);
            return R.ok(result);
        } catch (Exception e) {
            log.error("获取任务列表失败", e);
            throw AppException.ofInternal("获取任务列表失败");
        }
    }

    /**
     * 获取任务详情
     */
    @GetMapping("/detail")
    public R<TaskDetailVO> getTaskDetail(@RequestParam(required = false) Long taskId,@RequestParam(required = false) BigDecimal userLongitude, @RequestParam(required = false) BigDecimal userLatitude) {
        try {
            Long userId = unifiedAuthService.currentUserId();
            TaskDetailVO result = taskParticipationService.getTaskDetail(taskId, userId,userLongitude,  userLatitude);
            return R.ok(result);
        } catch (Exception e) {
            log.error("获取任务详情失败", e);
            throw AppException.ofInternal("获取任务详情失败");
        }
    }

    /**
     * 用户参与任务
     */
    @PostMapping("/participate")
    public R<Boolean> participateTask(@RequestParam Long taskId) {
        try {
            Long userId = unifiedAuthService.currentUserId();
            Boolean result = taskParticipationService.participateTask(taskId, userId);
            return R.ok(result);
        } catch (Exception e) {
            log.error("参与任务失败", e);
            throw AppException.ofInternal(ResponseEnum.PARTICIPATE_TASK_FAIL);
        }
    }

    /**
     * 商家的任务列表
     * @param taskQueryParam
     * @return
     */
    @PostMapping("/list-by-merchant-id")
    public R<List<TaskListVO>> getTaskListByMerchantId(@RequestBody TaskQueryParam taskQueryParam) {
        try {
            List<TaskListVO> taskList = taskParticipationService.getTaskListByMerchantId(taskQueryParam);
            return R.ok(taskList);
        } catch (Exception e) {
            log.error("获取任务列表失败", e);
            return R.ok(null);
        }
    }

    /**
     * 领取奖励
     */
    @PostMapping("/receive-reward")
    public R<Void> receiveReward(@RequestBody TaskParam param) {
        try {
            Long userId = unifiedAuthService.currentUserId();
            taskParticipationService.receiveReward(param, userId);
            return R.ok(null);
        } catch (Exception e) {
            throw AppException.ofInternal();
        }

    }

    /**
     * 用户分享任务
     * @param param 分享参数
     * @return 分享结果
     */
    @PostMapping("/share")
    public R<ShareVO> shareTask(@RequestBody TaskParam param) {
        try {
            Long userId = unifiedAuthService.currentUserId();
            ShareVO result = taskParticipationService.shareTask(param, userId);
            return R.ok(result);
        } catch (Exception e) {
            log.error("分享任务失败，用户ID: {}, 任务ID: {}, 平台: {}",
                    unifiedAuthService.currentUserId(), param.getTaskId(), param.getPlatform(), e);
            throw AppException.ofInternal();
        }
    }








}
