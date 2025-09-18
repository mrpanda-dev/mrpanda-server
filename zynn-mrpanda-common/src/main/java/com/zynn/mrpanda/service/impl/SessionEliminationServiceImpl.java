package com.zynn.mrpanda.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.dao.mapper.SessionEliminationMapper;
import com.zynn.mrpanda.model.entity.SessionElimination;
import com.zynn.mrpanda.service.SessionEliminationService;
import org.springframework.stereotype.Service;

@Service
public class SessionEliminationServiceImpl extends ServiceImpl<SessionEliminationMapper, SessionElimination> implements SessionEliminationService {
}
