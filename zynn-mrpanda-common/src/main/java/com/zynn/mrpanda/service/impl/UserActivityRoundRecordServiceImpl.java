package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.dao.mapper.UserActivityRoundRecordMapper;
import com.zynn.mrpanda.model.entity.UserActivityRoundRecord;
import com.zynn.mrpanda.service.UserActivityRoundRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author caibq
 * @date 2025/6/30
 * @description: 用户活动轮次记录服务实现类
 */
@Service
@Slf4j
public class UserActivityRoundRecordServiceImpl extends ServiceImpl<UserActivityRoundRecordMapper, UserActivityRoundRecord>
        implements UserActivityRoundRecordService {
}
