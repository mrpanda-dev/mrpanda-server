package com.zynn.mrpanda.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.entity.Task;
import com.zynn.mrpanda.model.param.MerchantTaskQueryParam;
import com.zynn.mrpanda.model.param.PublishTaskParam;
import com.zynn.mrpanda.model.param.TaskSearchParam;
import com.zynn.mrpanda.model.vo.MerchantTaskPageVO;
import com.zynn.mrpanda.model.vo.TaskListVO;

import javax.validation.Valid;
import java.util.List;

/**
 * 任务服务类接口
 */
public interface TaskService extends IService<Task> {

    /**
     * 发布任务
     * @param param
     * @return
     */
    Boolean publishTask(@Valid PublishTaskParam param);

    /**
     * 定时更新过期任务
     * @return
     */
    int updateExpiredTasks();

    /**
     * 商家任务列表
     * @param param
     * @return
     */
    MerchantTaskPageVO getMerchantTaskList(MerchantTaskQueryParam param);

    /**
     * 删除任务
     * @param taskIds
     * @param merchantId
     * @return
     */
    boolean deleteTask(List<Long> taskIds, Long merchantId);

    /**
     * 更细任务的完成人数
     *
     * @param taskId
     * @param userId
     */
    void incrementCompletedParticipants(Long taskId, Long userId);

    Page<TaskListVO> getTaskList(@Valid TaskSearchParam param);
}
