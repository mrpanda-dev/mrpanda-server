//package com.zynn.mrpanda.service.task.strategy;
//
//import com.zynn.mrpanda.model.entity.Task;
//import com.zynn.mrpanda.model.entity.TaskParticipation;
//
///**
// * @author caibq
// * @date 2025/6/24
// * @description: 任务完成判定策略
// */
//public interface TaskCompletionStrategy {
//
//
//    /**
//     * 判断任务是否完成
//     * @param task 任务信息
//     * @param participation 用户参与记录
//     * @return true-已完成，false-未完成
//     */
//    boolean isTaskCompleted(Task task, TaskParticipation participation);
//
//    /**
//     * 获取策略支持的任务类型
//     * @return 任务类型
//     */
//    Integer getSupportedTaskType();
//
//    /**
//     * 获取策略名称
//     * @return 策略名称
//     */
//    String getStrategyName();
//
//
//}
