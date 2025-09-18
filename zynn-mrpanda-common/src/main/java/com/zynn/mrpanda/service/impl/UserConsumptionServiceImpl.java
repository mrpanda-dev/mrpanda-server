package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.dao.mapper.UserConsumptionMapper;
import com.zynn.mrpanda.model.entity.UserConsumption;
import com.zynn.mrpanda.service.UserConsumptionService;
import org.springframework.stereotype.Service;

/**
 * @author caibq
 * @date 2025/6/17
 * @description: 用户消费统计
 */
@Service
public class UserConsumptionServiceImpl extends ServiceImpl<UserConsumptionMapper, UserConsumption> implements UserConsumptionService {
}
