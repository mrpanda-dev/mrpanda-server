package com.zynn.mrpanda.service.schedule;

import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @author dingpengkai
 * @description: 文件定时任务
 * @date 2024-08-15
 */
@Slf4j
@Component
@ConditionalOnExpression(
        "#{@environment.getProperty('biz.segment').contains('file')}"
)
public class FileSchedule extends BaseSchedule {

    @Autowired
    private FileService fileService;

    /**
     * 已删除文件定时清理
     */
//    @Async
//    @Scheduled(cron = "0 1 * * * ?")
    @Override
    public void run() {
        wrapRun(RedisConsts.LockEnum.file_cleanup_lock.getKey(), "清理已删除文件", 2L, TimeUnit.MINUTES, () -> {
            fileService.cleanup(null);
        });
    }


}
