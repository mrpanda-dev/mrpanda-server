package com.zynn.mrpanda.service;


import com.zynn.mrpanda.model.param.GameParam;
import com.zynn.mrpanda.model.vo.GameVO;
import com.zynn.mrpanda.model.vo.activity.ActivityAreaVO;

import java.util.List;

/**
 * @author caibq
 * @date 2025/7/25
 * @description:
 */
public interface Game2Service {

    /**
     * 进入游戏
     * @param userId
     * @param sessionId
     * @return
     */
    Boolean enterGame(Long userId, Long sessionId);

    /**
     *
     * 获取用户区域状态
     * @param sessionId
     * @return
     */
    List<ActivityAreaVO> getGameAreas(Long sessionId);

    /**
     * 用户扫码维修
     * @param userId
     * @param param
     * @return
     */
    GameVO lockUserLocation(Long userId, GameParam param);

    /**
     * 获取区域信息
     *
     * @param areaId
     * @param sessionId
     * @return
     */
    ActivityAreaVO getAreaById(Long areaId, Long sessionId);

    /**
     * 用户完成场次信息
     * @param sessionId
     * @return
     */
    GameVO getUserSessionInfo(Long sessionId);

    /**
     * 当天是否获取过奖励
     * @param userId
     * @return
     */
    Boolean isGetReward(Long userId);
}
