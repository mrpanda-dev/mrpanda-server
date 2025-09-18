package com.zynn.mrpanda.event;

import com.zynn.mrpanda.model.entity.TaskParticipation;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * @author caibq
 * @date 2025/8/12
 * @description:
 */
@Getter
public class UserTaskSuccessEvent extends ApplicationEvent {
    private TaskParticipation taskParticipation;
    public UserTaskSuccessEvent(Object source, TaskParticipation taskParticipation) {
        super(source);
        this.taskParticipation = taskParticipation;
    }
}
