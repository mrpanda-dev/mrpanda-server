package com.zynn.mrpanda.api.scheduled;

import com.zynn.mrpanda.service.TaskParticipationService;
import com.zynn.mrpanda.service.TaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 定时检查任务状态
 */
@Slf4j
@Component
public class TaskScheduledTask {

    @Autowired
    private TaskParticipationService taskParticipationService;



    @Scheduled(cron = "0 */1 * * * ?")
    public void updateExpiredTaskStatus() {
        log.info("定时检查任务状态开始");
        Integer count = taskParticipationService.updateExpiredTaskStatus();
        log.info("定时检查任务状态结束，关闭{}个任务",count);
    }
}
