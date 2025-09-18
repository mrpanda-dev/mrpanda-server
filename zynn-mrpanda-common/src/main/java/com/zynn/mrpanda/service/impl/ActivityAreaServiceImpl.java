package com.zynn.mrpanda.service.impl;

import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.generator.GameRoundGenerator;
import com.zynn.mrpanda.dao.mapper.ActivityAreaMapper;
import com.zynn.mrpanda.dao.mapper.ActivitySessionMapper;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import com.zynn.mrpanda.model.entity.ActivityArea;
import com.zynn.mrpanda.model.entity.ActivitySession;
import com.zynn.mrpanda.model.entity.GameRoundConfig;
import com.zynn.mrpanda.model.vo.activity.ActivityAreaVO;
import com.zynn.mrpanda.service.ActivityAreaService;
import com.zynn.mrpanda.service.FileService;
import com.zynn.mrpanda.service.GameRoundConfigService;
import com.zynn.mrpanda.service.SessionEliminationService;
import com.zynn.mrpanda.service.config.GameConfig;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;
;

/**
 * 活动区域服务实现类
 */
@Service
public class ActivityAreaServiceImpl implements ActivityAreaService {

    @Resource
    private ActivityAreaMapper activityAreaMapper;
    
    @Resource
    private ActivitySessionMapper activitySessionMapper;

    @Resource
    private SessionEliminationService sessionEliminationService;

    @Resource
    private GameRoundConfigService gameRoundConfigService;

    @Resource
    private FileService fileService;
    
    private static final int GAME_DURATION_MINUTES = 10; // 每轮游戏时长
    private static final int DEATH_ANIMATION_SECONDS = 4; // 死神动画时长（秒）

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ActivityArea> createActivityAreas(Long activityId, Long sessionId, List<ActivityArea> areas) {
        // 验证活动场次是否存在
        ActivitySession session = activitySessionMapper.selectById(sessionId);
        if (session == null || session.getIsDeleted() == 1) {
            throw AppException.ofInternal("场次不存在");
        }
        
        if (!session.getActivityId().equals(activityId)) {
            throw AppException.ofInternal("活动ID与场次不匹配");
        }
        
        // 批量保存区域信息
        Date now = new Date();
        for (ActivityArea area : areas) {
            area.setActivityId(activityId);
            area.setCreateTime(now);
            area.setUpdateTime(now);
            area.setIsDeleted(0);
            activityAreaMapper.insert(area);
        }
        
        return areas;
    }

    @Override
    public boolean setupAreaTimes(Long sessionId) {
        // 获取场次信息
        ActivitySession session = activitySessionMapper.selectById(sessionId);
        if (session == null || session.getIsDeleted() == 1) {
            throw AppException.ofInternal("场次不存在");
        }
        List<ActivityArea> activityAreas = activityAreaMapper.selectList(null);
        List<Long> availableAreaIds = activityAreas.stream()
                .map(ActivityArea::getId)
                .collect(Collectors.toList());
        //给场次分配
        // 配置测试数据
        GameConfig config = new GameConfig();
        config.setSessionId(session.getId());
        config.setSessionStartTime(session.getStartTime());
        // 假设有10个可用的区域ID
        config.setAvailableAreaIds(availableAreaIds);
        config.setInitialAreaCount(3);
        config.setTotalRounds(2);
        config.setRoundDurationMinutes(5);
        List<GameRoundConfig> rounds = GameRoundGenerator.generateGameRoundsSimple(config);

        return gameRoundConfigService.saveBatch(rounds);
    }

    @Override
    public ActivityAreaVO getAreaById(Long areaId) {
        ActivityArea activityArea = activityAreaMapper.selectById(areaId);
        ActivityAreaVO activityAreaVO = new ActivityAreaVO();
        activityAreaVO.setName(activityArea.getName());
        activityAreaVO.setAddress(activityArea.getAddress());
        String headerImage = activityArea.getHeaderImage();
        SimpleFileDTO simpleFile = fileService.getSimpleFile(Long.valueOf(headerImage));
        activityAreaVO.setAreaImage(simpleFile);
        return activityAreaVO;
    }
}