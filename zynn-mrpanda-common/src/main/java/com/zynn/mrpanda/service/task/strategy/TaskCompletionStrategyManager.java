//package com.zynn.mrpanda.service.task.strategy;
//
//
//import com.zynn.mrpanda.common.exception.AppException;
//import com.zynn.mrpanda.model.entity.TaskParticipation;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Component;
//import com.zynn.mrpanda.model.entity.Task;
//import javax.annotation.PostConstruct;
//import javax.annotation.Resource;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
///**
// * 任务完成策略管理器
// */
//@Slf4j
//@Component
//public class TaskCompletionStrategyManager {
//
//    @Resource
//    private List<TaskCompletionStrategy> strategies;
//
//    private Map<Integer, TaskCompletionStrategy> strategyMap = new HashMap<>();
//
//    /**
//     * 初始化策略映射
//     */
//    @PostConstruct
//    public void initStrategies() {
//        for (TaskCompletionStrategy strategy : strategies) {
//            strategyMap.put(strategy.getSupportedTaskType(), strategy);
//            log.info("注册任务完成策略: {} -> {}",
//                    strategy.getSupportedTaskType(), strategy.getStrategyName());
//        }
//    }
//
//    /**
//     * 判断任务是否完成
//     * @param task 任务信息
//     * @param participation 参与记录
//     * @return 是否完成
//     */
//    public boolean isTaskCompleted(Task task, TaskParticipation participation) {
//        TaskCompletionStrategy strategy = getStrategy(task.getTaskType());
//        return strategy.isTaskCompleted(task, participation);
//    }
//
//    /**
//     * 获取策略
//     * @param taskType 任务类型
//     * @return 对应的策略
//     */
//    public TaskCompletionStrategy getStrategy(Integer taskType) {
//        TaskCompletionStrategy strategy = strategyMap.get(taskType);
//        if (strategy == null) {
//            throw AppException.ofInternal("不支持的任务类型: " + taskType);
//        }
//        return strategy;
//    }
//
//    /**
//     * 获取所有支持的任务类型
//     * @return 任务类型列表
//     */
//    public Map<Integer, String> getSupportedTaskTypes() {
//        Map<Integer, String> result = new HashMap<>();
//        for (TaskCompletionStrategy strategy : strategies) {
//            result.put(strategy.getSupportedTaskType(), strategy.getStrategyName());
//        }
//        return result;
//    }
//
//
//
//
//}
