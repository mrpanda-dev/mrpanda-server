package com.zynn.mrpanda.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.entity.Task;
import com.zynn.mrpanda.model.param.MerchantTaskQueryParam;
import com.zynn.mrpanda.model.param.TaskSearchParam;
import com.zynn.mrpanda.model.vo.MerchantTaskListVO;
import com.zynn.mrpanda.model.vo.TaskListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务表 Mapper 接口
 *
 */
@Mapper
public interface TaskMapper extends BaseMapper<Task> {
    /**
     * 乐观锁增加参与人数
     */
    @Update("UPDATE zynn_task SET current_participants = current_participants + 1, update_time = NOW() " +
            "WHERE id = #{taskId} AND current_participants = #{currentParticipants} AND current_participants < max_participants")
    int incrementParticipants(@Param("taskId") Long taskId, @Param("currentParticipants") Integer currentParticipants);

    /**
     * 分页查询任务列表
     */
    Page<TaskListVO> selectUserTaskList(Page<TaskListVO> page, @Param("param") TaskSearchParam param, @Param("currentUserId") Long currentUserId);

    /**
     * 根据商户ID查询任务列表
     * @param merchantId
     * @return
     */
    List<TaskListVO> selectTaskListByMerchantId(Long merchantId);

    /**
     * 当面sql的补充-查找用户任务结束但是未领取奖励的方法
     * @return
     */
    List<TaskListVO> selectUserCompletedTasksWithoutReward(@Param("userId") Long userId);



    @Update("UPDATE zynn_task SET status = 2 WHERE status = 1 AND end_time < NOW()")
    int updateExpiredTasks();

    /**
     * 统计指定时间范围内的任务数
     * @param merchantId 商家ID（可选）
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 任务数量
     */
    Integer getTaskCountByTime(Long merchantId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 商家任务列表-分页
     * @param page
     * @param param
     * @return
     */

    Page<MerchantTaskListVO> selectMerchantTaskList(Page<MerchantTaskListVO> page, MerchantTaskQueryParam param);

    /**
     * 统计商家进行中任务数量
     */
    Integer countRunningTasks(@Param("merchantId") Long merchantId);

    /**
     * 统计商家总任务数量
     */
    Integer countTotalTasks(@Param("merchantId") Long merchantId);

    /**
     * 查询用户参与的任务列表 当前有效时间
     */
    List<TaskListVO> selectUserParticipatedTasks(Long userId, Long itemId);

    /**
     * 所有任务列表-分页
     * @param param
     * @return
     */
    Page<TaskListVO> selectTaskList(Page<TaskListVO> page, @Param("param") TaskSearchParam param);
}
