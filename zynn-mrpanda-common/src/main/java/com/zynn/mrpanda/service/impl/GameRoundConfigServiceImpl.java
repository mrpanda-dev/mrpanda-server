package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.dao.mapper.GameRoundConfigMapper;
import com.zynn.mrpanda.model.entity.GameRoundConfig;
import com.zynn.mrpanda.service.GameRoundConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@Transactional
public class GameRoundConfigServiceImpl extends ServiceImpl<GameRoundConfigMapper, GameRoundConfig>
        implements GameRoundConfigService {}
