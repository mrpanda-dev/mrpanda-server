package com.zynn.mrpanda.event.listener;

import com.zynn.mrpanda.common.enums.TaskParticipationStatusEnum;
import com.zynn.mrpanda.event.EndUserTaskEvent;
import com.zynn.mrpanda.event.UserTaskSuccessEvent;
import com.zynn.mrpanda.model.entity.TaskParticipation;
import com.zynn.mrpanda.service.TaskParticipationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;


/**
 * @author caibq
 * @date 2025/7/2
 * @description:
 */
@Slf4j
@Component
public class EndUserTaskEventListener {
    @Autowired
    private TaskParticipationService taskParticipationService;

    @Async
    @EventListener(classes = EndUserTaskEvent.class)
    public void endUserTaskStatus(EndUserTaskEvent event) {
        TaskParticipation taskParticipation = event.getTaskParticipation();
        if (taskParticipation.getStatus() == 1){
            taskParticipationService.lambdaUpdate().set(TaskParticipation::getStatus, TaskParticipationStatusEnum.FAILED.getCode()).eq(TaskParticipation::getId, taskParticipation.getId()).update();
        }
    }

    @Async
    @EventListener(classes = UserTaskSuccessEvent.class)
    public void userTaskStatusSuccess(UserTaskSuccessEvent event) {
        TaskParticipation taskParticipation = event.getTaskParticipation();
        taskParticipationService.lambdaUpdate().set(TaskParticipation::getStatus, TaskParticipationStatusEnum.COMPLETED.getCode())
                .eq(TaskParticipation::getTaskId, taskParticipation.getTaskId())
                .eq(TaskParticipation::getUserId, taskParticipation.getUserId())
                .update();

    }

}
