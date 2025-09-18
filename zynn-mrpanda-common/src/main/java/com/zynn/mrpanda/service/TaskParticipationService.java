package com.zynn.mrpanda.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.entity.TaskParticipation;
import com.zynn.mrpanda.model.param.TaskParam;
import com.zynn.mrpanda.model.param.TaskQueryParam;
import com.zynn.mrpanda.model.param.TaskSearchParam;
import com.zynn.mrpanda.model.vo.ShareVO;
import com.zynn.mrpanda.model.vo.TaskDetailVO;
import com.zynn.mrpanda.model.vo.TaskListVO;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

/**
 * 任务参与服务接口
 */
public interface TaskParticipationService extends IService<TaskParticipation> {
    /**
     * 用户领取任务参与任务
     * @param taskId
     * @param userId
     * @return
     */
    Boolean participateTask(Long taskId, Long userId);

    /**
     * 获取任务列表
     */
    Page<TaskListVO> getTaskList(TaskSearchParam param, Long currentUserId);

    /**
     * 获取任务详情
     */
    TaskDetailVO getTaskDetail(Long taskId, Long currentUserId, BigDecimal userLongitude, BigDecimal userLatitude);


    /**
     * 获取商户的任务列表
     * @param  taskQueryParam
     * @return
     */
    List<TaskListVO> getTaskListByMerchantId(TaskQueryParam taskQueryParam);

    /**
     * 关闭用户的任务状态
     */
    Integer updateExpiredTaskStatus();

    /**
     * 领取任务奖励
     * @param param
     * @param userId
     * @return
     */
    void receiveReward(TaskParam param, Long userId);

    void handleTaskCompletion(Long userId, Long taskId);

    ShareVO shareTask(@Valid TaskParam param, Long userId);
}
