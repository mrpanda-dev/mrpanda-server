package com.zynn.mrpanda.api.service;

import cn.hutool.core.util.RandomUtil;
import com.zynn.mrpanda.BaseTest;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * @author caibq
 * @date 2025/6/23
 * @description:
 */
@Slf4j
public class DirectorTest extends BaseTest {


    /**
     * 生成理事编码 - 方案一：时间戳 + 随机数
     * 格式：D + YYMMDD + 3位随机数 (总长度10位)
     * 示例：D24123001
     */
    @Test
    public void generateByTimeAndRandom() {
        String timeStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        int randomNum = RandomUtil.randomInt(900)+ 100;
        String directorCode = "D" + timeStr + randomNum;
        log.info("生成理事编码：{}", directorCode);
    }

}
