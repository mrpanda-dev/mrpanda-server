package com.zynn.mrpanda.api.service;


import com.zynn.mrpanda.BaseTest;
import com.zynn.mrpanda.common.consts.RedisConsts;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import javax.annotation.Resource;

/**
 * @author caibq
 * @date 2025/8/7
 * @description:
 */
@Slf4j
public class ShareTest extends BaseTest {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private RedisTemplate<String,Object> redisTemplate;

    @Test
    public void testShare() {


        stringRedisTemplate.opsForValue().set("twitter:oauth1:requestTokenSecret:" , "oauthTokenSecret", 10, TimeUnit.MINUTES);
        stringRedisTemplate.opsForValue().set("twitter:oauth1:user:" + "oauthToken", "userId", 10, TimeUnit.MINUTES);


        String userId = stringRedisTemplate.opsForValue().get("twitter:oauth1:user:" + "oauthToken");
        String requestTokenSecret = stringRedisTemplate.opsForValue().get("twitter:oauth1:requestTokenSecret:" + "oauthToken");

        System.out.println(userId);
        System.out.println(requestTokenSecret);
        String key = RedisConsts.TwitterEnum.TWITTER_AUTH_PARAM_KEY.getKey() + "oauthToken";
        Map<String, Object> map = new HashMap<>(2);
        map.put("userId", userId);
        map.put("taskId", 1);
        redisTemplate.opsForHash().putAll(key, map);
        redisTemplate.expire(key, 10, TimeUnit.MINUTES);


    }

}
