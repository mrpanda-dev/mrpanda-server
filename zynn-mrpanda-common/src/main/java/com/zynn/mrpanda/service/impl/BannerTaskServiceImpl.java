package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.dao.mapper.BannerTaskMapper;
import com.zynn.mrpanda.model.entity.BannerTask;
import com.zynn.mrpanda.service.BannerTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * BannerTask服务实现类
 */
@Slf4j
@Service
public class BannerTaskServiceImpl extends ServiceImpl<BannerTaskMapper, BannerTask> implements BannerTaskService {
}
