package com.zynn.mrpanda.api.controller;

import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.entity.Points;
import com.zynn.mrpanda.model.mq.PointsChangeMessage;
import com.zynn.mrpanda.service.PointsService;
import com.zynn.mrpanda.service.UnifiedAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * @author caibq
 * @date 2025/6/13
 * @description: 积分控制器
 */
@RestController
@RequestMapping("/point")
@Slf4j
public class PointController {

    @Resource
    private PointsService pointsService;

    @Resource
    private UnifiedAuthService unifiedAuthService;

    /**
     * 查看用户当前积分
     */
    @GetMapping("/account-points")
    public R<Points> getPointsBalance() {
        Long userId = unifiedAuthService.currentUserId();
        Points result = pointsService.getPointsBalance(userId);
        return R.ok(result);
    }

    /**
     * 增加/减少用户积分
     */
    @PostMapping("/change")
    public String changePoints(@RequestBody PointsChangeMessage message) {
        try {
            pointsService.addPoints(message);
            return "积分操作成功";
        } catch (Exception e) {
            return "积分操作失败: " + e.getMessage();
        }
    }


}
