package com.zynn.mrpanda.service.task.strategy;

import com.zynn.mrpanda.dao.mapper.TaskParticipationMapper;
import com.zynn.mrpanda.model.entity.TaskParticipation;
import com.zynn.mrpanda.model.param.NfcTaskParam;
import com.zynn.mrpanda.service.TaskParticipationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;

/**
 * NFC打卡任务完成策略
 * 任务类型  2 - NFC打卡
 */
@Slf4j
@Component
public class NFCTaskCompletionStrategy {


    @Resource
    private TaskParticipationMapper taskParticipationMapper;

    @Resource
    private TaskParticipationService taskParticipationService;


    public boolean isTaskCompleted(NfcTaskParam param) {
        Long userId = param.getUserId();
        Long merchantId = param.getMerchantId();
        TaskParticipation taskParticipation=taskParticipationMapper.selectUserMerchantTask(userId, merchantId);
        if (taskParticipation != null){
            taskParticipationService.handleTaskCompletion(userId, taskParticipation.getTaskId());
        }
        return true;
    }


    public Integer getSupportedTaskType() {
        return 2; // NFC打卡类型
    }


    public String getStrategyName() {
        return "NFC打卡任务策略";
    }
}
