package com.zynn.mrpanda.service.task.strategy;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zynn.mrpanda.dao.mapper.OrderItemMapper;
import com.zynn.mrpanda.dao.mapper.OrderMapper;
import com.zynn.mrpanda.dao.mapper.TaskMapper;
import com.zynn.mrpanda.model.dto.OrderDTO;
import com.zynn.mrpanda.model.dto.OrderItemDTO;
import com.zynn.mrpanda.model.entity.Order;
import com.zynn.mrpanda.model.entity.TaskParticipation;
import com.zynn.mrpanda.model.vo.TaskListVO;
import com.zynn.mrpanda.service.TaskParticipationService;
import com.zynn.mrpanda.service.TaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 支付消费任务完成策略
 * 任务类型：1 - 支付消费
 */
@Slf4j
@Component
public class PaymentTaskCompletionStrategy {

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private OrderItemMapper orderItemMapper;

    @Resource
    private TaskParticipationService taskParticipationService;

    @Resource
    private TaskMapper taskMapper;

    @Resource
    private TaskService taskService;


    /**
     * 判断一笔订单是否完成任务
     * @param order
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean isTaskCompleted(Order order) {

        OrderDTO orderDTO = orderMapper.selectOneByOrderNo(order.getOrderNo());
        List<OrderItemDTO> orderItems = orderDTO.getOrderItems();
        Long userId = order.getUserId();
        for (OrderItemDTO orderItem : orderItems) {

            //商品id
            Long itemId = orderItem.getItemId();
            //商品数量
            Integer itemCount = orderItem.getItemCount();
            List<TaskListVO> taskListVOS = taskMapper.selectUserParticipatedTasks(order.getUserId(), itemId);

            if (taskListVOS.isEmpty()){
                continue;
            }

            int remainingCount = itemCount; // 剩余待分配数量

            for (TaskListVO task : taskListVOS) {
                if (remainingCount <= 0) {
                    break;
                }

                //计算当前任务还需要多少数量才能完成
                int currentCompleted = task.getCompletedQuantity() != null ? task.getCompletedQuantity() : 0;
                int required = task.getProductQuantity();
                int needed = required - currentCompleted; // 当前任务还需要的数量

                if (needed <= 0) {
                    continue; // 任务已完成，跳过
                }

                //计算本次分配给当前任务的数量
                int allocatedCount = Math.min(remainingCount, needed);

                //更新任务的完成数量
                int newCompletedQuantity = currentCompleted + allocatedCount;
                updateTaskCompletedQuantity(userId, task.getId(), newCompletedQuantity);

                //减少剩余数量
                remainingCount -= allocatedCount;


                if (newCompletedQuantity == required) {
                    taskParticipationService.handleTaskCompletion(userId, task.getId());
                }
            }


        }


        return true;
    }


    /**
     * 更新任务参与记录的完成数量
     * @param userId 用户ID
     * @param taskId 任务ID
     * @param completedQuantity 新的完成数量
     */
    private void updateTaskCompletedQuantity(Long userId, Long taskId, int completedQuantity) {
        try {
            // 查询用户的任务参与记录
            LambdaQueryWrapper<TaskParticipation> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(TaskParticipation::getUserId, userId)
                    .eq(TaskParticipation::getTaskId, taskId)
                    .eq(TaskParticipation::getStatus, 1); // 进行中状态

            TaskParticipation participation = taskParticipationService.getOne(wrapper);
            if (participation != null) {
                participation.setCompleteQuantity(completedQuantity);
                taskParticipationService.updateById(participation);

                log.debug("更新任务完成数量成功 - 用户：{}，任务：{}，完成数量：{}",
                        userId, taskId, completedQuantity);
            } else {
                log.warn("找不到用户 {} 的任务 {} 参与记录", userId, taskId);
            }

        } catch (Exception e) {
            log.error("更新任务完成数量时发生异常", e);
        }
    }

//    /**
//     * 处理任务完成逻辑
//     * @param userId 用户ID
//     * @param taskId 任务ID
//     */
//    private void handleTaskCompletion(Long userId, Long taskId) {
//        try {
//            // 查询任务参与记录
//            LambdaQueryWrapper<TaskParticipation> wrapper = new LambdaQueryWrapper<>();
//            wrapper.eq(TaskParticipation::getUserId, userId)
//                    .eq(TaskParticipation::getTaskId, taskId)
//                    .eq(TaskParticipation::getStatus, 1);
//
//            TaskParticipation participation = taskParticipationService.getOne(wrapper);
//            if (participation != null) {
//                // 更新参与记录状态为已完成
//                participation.setStatus(2); // 2-任务完成待领奖励
//                participation.setCompleteTime(LocalDateTime.now());
//                taskParticipationService.updateById(participation);
//
//                // 更新任务的完成人数
//                taskService.incrementCompletedParticipants(taskId,userId);
//
//                log.info("任务完成处理成功 - 用户：{}，任务：{}", userId, taskId);
//            }
//
//        } catch (Exception e) {
//            log.error("处理任务完成时发生异常", e);
//        }
//    }
}
