package com.zynn.mrpanda.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.dto.UserInfoDTO;
import com.zynn.mrpanda.model.entity.UserInfo;
import org.apache.commons.lang3.tuple.Pair;

import java.math.BigDecimal;

/**
 * 人员信息表 服务类
 *
 * @author dingpengkai
 * @since 2024-06-06
 */
public interface UserInfoService extends IService<UserInfo> {
    UserInfoDTO getUserInfo(Long userId);

    /**
     * 扣减金币
     *
     * @param userId 用户id
     * @param points 扣减金币数
     * @param reason 扣减原因
     * @return Pair<扣减前金币数, 扣减后金币数>
     */
    Pair<BigDecimal, BigDecimal> deductPoints(Long userId, BigDecimal points, String reason);


    /**
     * 返还金币
     *
     * @param userId 用户id
     * @param points 返还金币数
     * @param reason 返还原因
     * @return Pair<返还前金币数, 返还后金币数>
     */
    Pair<BigDecimal, BigDecimal> returnPoints(Long userId, BigDecimal points, String reason);
}
