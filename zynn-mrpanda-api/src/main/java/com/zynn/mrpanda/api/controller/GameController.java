package com.zynn.mrpanda.api.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.dto.UserGameStatusDTO;
import com.zynn.mrpanda.model.param.GameParam;
import com.zynn.mrpanda.model.vo.activity.ActivityAreaVO;
import com.zynn.mrpanda.model.vo.UserGameStatusVO;
import com.zynn.mrpanda.service.ActivityAreaService;
import com.zynn.mrpanda.service.ActivityService;
import com.zynn.mrpanda.service.GameService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;


/**
 * 游戏控制器
 */
@RestController
@RequestMapping("/v1/game")
public class GameController {

    @Resource
    private GameService gameService;

    @Resource
    private ActivityAreaService activityAreaService;

    /**
     * 进入游戏
     * @param param 场次ID
     * @return 用户游戏状态
     */
    @PostMapping("/enter")
    public R<Boolean> enterGame(@RequestBody GameParam param) {
        Long userId = StpUtil.getLoginIdAsLong();
        Boolean gameStatus = gameService.enterGame(userId, param.getSessionId());
        return R.ok(gameStatus);
    }

    /**
     * 获取游戏区域列表    获取游戏区域列表 第一轮随机分配六个区域  第二轮随机分配五个区域......
     * @param sessionId 场次ID
     * @return 区域列表
     */
    @GetMapping("/areas")
    public R<List<ActivityAreaVO>> getGameAreas(@RequestParam Long sessionId) {
        List<ActivityAreaVO> areas = gameService.getGameAreas(sessionId);
        return R.ok(areas);
    }


    /**
     * 获取用户当前游戏状态
     * @param sessionId 场次ID
     * @return 用户游戏状态
     */
    @GetMapping("/status")
    public R<UserGameStatusVO> getUserGameStatus(@RequestParam Long sessionId,@RequestParam Long activityId) {
        Long userId = StpUtil.getLoginIdAsLong();
        UserGameStatusDTO gameStatus = gameService.getUserGameStatus(userId, sessionId,activityId);
        return R.ok(BeanUtil.toBean(gameStatus, UserGameStatusVO.class));
    }

    /**
     * 锁定用户位置
     * @return 用户游戏状态
     */
    @PostMapping("/lock-location")
    public R<Boolean> lockUserLocation(@RequestBody GameParam param) {
        Long userId = StpUtil.getLoginIdAsLong();
        return R.ok(gameService.lockUserLocation(userId,param));
    }

    /**
     * 根据区域id获取区域信息
     */
    @GetMapping("/area-by-id")
    public R<ActivityAreaVO> getAreaById(@RequestParam Long areaId) {
        ActivityAreaVO area = activityAreaService.getAreaById(areaId);
        return R.ok(area);
    }





}