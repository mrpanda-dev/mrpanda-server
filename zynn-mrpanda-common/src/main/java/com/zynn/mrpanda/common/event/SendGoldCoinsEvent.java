package com.zynn.mrpanda.common.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class SendGoldCoinsEvent extends ApplicationEvent {
    public SendGoldCoinsEvent(Object source) {
        super(source);
    }
}
