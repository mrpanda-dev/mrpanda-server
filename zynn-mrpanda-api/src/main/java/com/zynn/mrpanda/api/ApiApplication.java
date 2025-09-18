package com.zynn.mrpanda.api;

import cn.dev33.satoken.SaManager;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableAsync
@EnableScheduling
@MapperScan(basePackages = "com.zynn.mrpanda.dao.mapper")
@SpringBootApplication(scanBasePackages = "com.zynn.mrpanda")
public class ApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiApplication.class, args);
        System.out.println("【zynn-cartoon-api】 启动成功，Sa-Token 配置如下：" + SaManager.getConfig());
    }
}
