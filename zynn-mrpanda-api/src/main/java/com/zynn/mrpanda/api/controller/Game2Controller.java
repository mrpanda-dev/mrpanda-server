package com.zynn.mrpanda.api.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.google.zxing.WriterException;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.common.util.AesUtil;
import com.zynn.mrpanda.common.util.QRCodeUtil;
import com.zynn.mrpanda.model.entity.RewardVoucher;
import com.zynn.mrpanda.model.param.GameParam;
import com.zynn.mrpanda.model.vo.GameVO;
import com.zynn.mrpanda.model.vo.RewardVO;
import com.zynn.mrpanda.model.vo.activity.ActivityAreaVO;
import com.zynn.mrpanda.service.Game2Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * @author caibq
 * @date 2025/7/25
 * @description:
 */
@RestController
@RequestMapping("/v2/game")
public class Game2Controller {


    @Autowired
    private Game2Service game2Service;

    /**
     * 进入游戏
     * @param param 场次ID
     * @return 用户游戏状态
     */
    @PostMapping("/enter")
    public R<Boolean> enterGame(@RequestBody GameParam param) {
        Long userId = StpUtil.getLoginIdAsLong();
        Boolean gameStatus = game2Service.enterGame(userId, param.getSessionId());
        return R.ok(gameStatus);
    }

    /**
     * 获取区域列表    固定几个点位    根据场次id 与用户的打卡信息来查询区域信息   两个sql
     */
    @GetMapping("/areas")
    public R<List<ActivityAreaVO>> getGameAreas(@RequestParam Long sessionId) {
        List<ActivityAreaVO> areas = game2Service.getGameAreas(sessionId);
        return R.ok(areas);
    }


    /**
     * 扫码维修   用户扫码打卡区域
     */
    @PostMapping("/lock-location")
    public R<GameVO> lockUserLocation(@RequestBody GameParam param) {
        Long userId = StpUtil.getLoginIdAsLong();
        return R.ok(game2Service.lockUserLocation(userId,param));
    }

    /**
     * 根据区域id获取区域信息
     */
    @GetMapping("/area-by-id")
    public R<ActivityAreaVO> getAreaById(@RequestParam Long areaId,@RequestParam Long sessionId) {
        ActivityAreaVO area = game2Service.getAreaById(areaId,sessionId);
        return R.ok(area);
    }


    /**
     * 领取奖励
     */
    @GetMapping("/user-session-info")
    public R<GameVO> getUserSessionInfo(@RequestParam Long sessionId){
        GameVO gameVO=game2Service.getUserSessionInfo(sessionId);
        return R.ok(gameVO);
    }

    /***
     * 当天是否获取过奖励
     */
    @GetMapping("/is-get-reward")
    public R<Boolean> isGetReward(){
        Long userId = StpUtil.getLoginIdAsLong();
        return R.ok(game2Service.isGetReward(userId));
    }

}
