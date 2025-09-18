package com.zynn.mrpanda.event;

import com.zynn.mrpanda.model.entity.TaskParticipation;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * @author caibq
 * @date 2025/7/2
 * @description:
 */
@Getter
public class EndUserTaskEvent extends ApplicationEvent {
    private TaskParticipation taskParticipation;
    public EndUserTaskEvent(Object source, TaskParticipation taskParticipation) {
        super(source);
        this.taskParticipation = taskParticipation;
    }
}
