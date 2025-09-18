package com.zynn.mrpanda.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.dao.mapper.UserInfoMapper;
import com.zynn.mrpanda.model.dto.UserInfoDTO;
import com.zynn.mrpanda.model.entity.UserInfo;
import com.zynn.mrpanda.service.UserInfoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 人员信息表 服务实现类
 *
 * @author dingpengkai
 * @since 2024-06-06
 */
@Slf4j
@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements UserInfoService {

    @Autowired
    private UserInfoMapper userInfoMapper;

    @Override
    public UserInfoDTO getUserInfo(Long userId) {
        UserInfo ui = lambdaQuery().eq(UserInfo::getUserId, userId).oneOpt().orElse(null);
        UserInfo userInfo = ObjectUtils.isEmpty(ui) ? new UserInfo() : ui;
        return BeanUtil.copyProperties(userInfo, UserInfoDTO.class);
    }

    /**
     * 扣减金币
     *
     * @param userId 用户id
     * @param points 扣减金币数
     * @param reason 扣减原因
     * @return Pair<扣减前金币数, 扣减后金币数>
     */
    @Override
    public Pair<BigDecimal, BigDecimal> deductPoints(Long userId, BigDecimal points, String reason) {
        //检查金币是否足够
        UserInfo ui = lambdaQuery().eq(UserInfo::getUserId, userId).select(UserInfo::getPoints).one();
        if (points.compareTo(ui.getPoints()) > 0) {
            throw AppException.ofInternal("金币不足！");
        }

        //扣减金币
        BigDecimal newPoints = ui.getPoints().subtract(points);
        lambdaUpdate().set(UserInfo::getPoints, newPoints).eq(UserInfo::getUserId, userId).update();
        log.info("用户 {} 进行 {} 消耗了 {} 金币", userId, reason, points);
        return Pair.of(ui.getPoints(), newPoints);
    }

    /**
     * 返还金币
     *
     * @param userId 用户id
     * @param points 返还金币数
     * @param reason 返还原因
     * @return Pair<返还前金币数, 返还后金币数>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Pair<BigDecimal, BigDecimal> returnPoints(Long userId, BigDecimal points, String reason) {
        UserInfo ui = lambdaQuery().eq(UserInfo::getUserId, userId).select(UserInfo::getPoints).one();
        if (points.compareTo(BigDecimal.valueOf(0)) > 0) {
            //退回金币
            BigDecimal newPoints = ui.getPoints().add(points);
            lambdaUpdate().set(UserInfo::getPoints, newPoints).eq(UserInfo::getUserId, userId).update();
            log.info("用户 {} {} 返还了 {} 金币", userId, reason, points);
            return Pair.of(ui.getPoints(), newPoints);
        }
        return Pair.of(ui.getPoints(), ui.getPoints());
    }
}
