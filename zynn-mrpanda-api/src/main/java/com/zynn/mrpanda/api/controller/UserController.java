package com.zynn.mrpanda.api.controller;

import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import com.zynn.mrpanda.model.entity.Account;
import com.zynn.mrpanda.model.entity.User;
import com.zynn.mrpanda.model.vo.UserVO;
import com.zynn.mrpanda.service.AccountService;
import com.zynn.mrpanda.service.FileService;
import com.zynn.mrpanda.service.UnifiedAuthService;
import com.zynn.mrpanda.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * @author caibq
 * @date 2025/7/14
 * @description: 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {


    @Autowired
    private UnifiedAuthService unifiedAuthService;

    @Autowired
    private FileService fileService;

    @Autowired
    private UserService userService;

    @Autowired
    private AccountService accountService;



    /**
     * 获取当前用户完整信息
     * 包含个人信息、积分余额、头像等
     * 对应手机界面顶部的用户信息展示区域
     */
    @GetMapping("/profile")
    public R<UserVO> getUserProfile() {
        try {
            Long userId = unifiedAuthService.currentUserId();
            UserVO profile = new UserVO();
            User user = userService.lambdaQuery().eq(User::getAccountId,userId).one();
            Account accountInfo = accountService.getById(userId);

            if (user != null) {
                profile.setNickname(user.getNickname());
                if (user.getAvatarFileId() != null) {
                    SimpleFileDTO avatarFile = fileService.getSimpleFile(user.getAvatarFileId());
                    profile.setAvatarFile(avatarFile);
                }
                profile.setAccountType(accountInfo.getAccountType());
            }
            return R.ok(profile);
        } catch (Exception e) {
            log.error("获取用户资料失败", e);
            throw AppException.ofInternal("获取用户资料失败");
        }
    }


    /***
     * 修改用户信息
     * @param userVO
     * @return
     */
    @PostMapping("/update-profile")
    public R<Boolean> updateProfile(@RequestBody UserVO userVO) {
        Long userId = unifiedAuthService.currentUserId();
        User user = userService.lambdaQuery().eq(User::getAccountId, userId).one();
        if (user != null) {
            if (!Objects.isNull(userVO.getAvatarFileId())) {
                user.setAvatarFileId(userVO.getAvatarFileId());
            }
            if (StringUtils.isNotBlank(userVO.getNickname())) {

                // 检查本月是否已经修改过昵称
                if (!canModifyNicknameThisMonth(user)) {
                    throw AppException.ofInternal(ResponseEnum.USERNAME_CHANGE_LIMIT);
                }
                user.setModifyNickTime(LocalDateTime.now());
                user.setNickname(userVO.getNickname());
                log.info("用户 {} 修改昵称为: {}", user.getId(), userVO.getNickname());

            }
            return R.ok(user.updateById());
        }
        return R.ok(false);
    }


    /**
     * 检查用户本月是否可以修改昵称
     * 每月第一天重置修改次数
     */
    private boolean canModifyNicknameThisMonth(User user) {
        if (user.getModifyNickTime() == null) {
            return true;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lastModifyTime = user.getModifyNickTime();

        // 检查是否是同一个月
        return !isSameMonth(lastModifyTime, now);
    }

    /**
     * 判断两个时间是否在同一个月
     */
    private boolean isSameMonth(LocalDateTime time1, LocalDateTime time2) {
        return time1.getYear() == time2.getYear() &&
                time1.getMonth() == time2.getMonth();
    }





}
