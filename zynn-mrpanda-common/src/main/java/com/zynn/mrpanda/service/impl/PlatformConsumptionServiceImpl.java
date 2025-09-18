package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.dao.mapper.PlatformConsumptionMapper;
import com.zynn.mrpanda.model.entity.PlatformConsumption;
import com.zynn.mrpanda.service.PlatformConsumptionService;
import org.springframework.stereotype.Service;

/**
 * @author caibq
 * @date 2025/6/17
 * @description: 平台消费统计
 */
@Service
public class PlatformConsumptionServiceImpl extends ServiceImpl<PlatformConsumptionMapper, PlatformConsumption> implements PlatformConsumptionService{
}
