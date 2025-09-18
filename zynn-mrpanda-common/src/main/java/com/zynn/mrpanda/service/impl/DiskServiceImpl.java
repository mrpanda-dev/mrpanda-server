package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.dao.mapper.DiskMapper;
import com.zynn.mrpanda.model.entity.Disk;
import com.zynn.mrpanda.service.DiskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * 磁盘表 服务实现类
 *
 * @author dingpengkai
 * @since 2024-05-28
 */
@Service
public class DiskServiceImpl extends ServiceImpl<DiskMapper, Disk> implements DiskService {

    @Autowired
    private DiskMapper diskMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

}
