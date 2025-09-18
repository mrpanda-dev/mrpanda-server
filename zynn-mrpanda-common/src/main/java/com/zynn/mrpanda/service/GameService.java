package com.zynn.mrpanda.service;



import com.zynn.mrpanda.model.dto.UserGameStatusDTO;
import com.zynn.mrpanda.model.param.GameParam;
import com.zynn.mrpanda.model.vo.activity.ActivityAreaVO;
import com.zynn.mrpanda.model.vo.RoundAreaVO;

import java.util.List;

/**
 * 游戏服务接口
 */
public interface GameService {

    /**
     * 进入游戏
     * @param userId 用户ID
     * @param sessionId 场次ID
     * @return 用户游戏状态
     */
    Boolean enterGame(Long userId, Long sessionId);

    /**
     * 获取游戏区域列表
     * @param sessionId 场次ID
     * @return 区域列表
     */
    List<ActivityAreaVO> getGameAreas(Long sessionId);

    /**
     * 获取用户当前游戏状态
     *
     * @param userId     用户ID
     * @param sessionId  场次ID
     * @param activityId
     * @return 用户游戏状态
     */
    UserGameStatusDTO getUserGameStatus(Long userId, Long sessionId, Long activityId);

    /**
     * 锁定用户位置
     * @return 用户游戏状态
     */
    Boolean lockUserLocation(Long userId, GameParam param);


    /**
     * 直接淘汰用户
     * @param userId
     * @param sessionId
     * @return
     */
    Boolean eliminateUser(Long userId, Long sessionId);


    /**
     * 杀死区域
     */
    Boolean killArea(RoundAreaVO roundAreaVO);


}