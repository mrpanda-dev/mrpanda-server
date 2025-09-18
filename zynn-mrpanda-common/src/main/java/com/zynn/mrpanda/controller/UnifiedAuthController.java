package com.zynn.mrpanda.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.dev33.satoken.stp.StpUtil;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.dto.AccountCancelDTO;
import com.zynn.mrpanda.model.dto.UnifiedLoginDTO;
import com.zynn.mrpanda.model.param.auth.UnifiedLoginParam;
import com.zynn.mrpanda.model.param.auth.UnifiedRegisterParam;
import com.zynn.mrpanda.model.param.auth.UnifiedResetPasswordParam;
import com.zynn.mrpanda.service.UnifiedAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 统一认证控制器
 *
 * @author caibq
 * @since 2025-5-23
 */
@RestController
@RequestMapping("/auth")
public class UnifiedAuthController {

    @Autowired
    private UnifiedAuthService unifiedAuthService;

    /**
     * 统一注册接口
     * 支持用户和商家注册，手机号/邮箱全局唯一
     *
     * @param param 注册参数
     * @return 注册结果
     */
    @SaIgnore
    @PostMapping("/register")
    public R<String> register(@Validated @RequestBody UnifiedRegisterParam param) {
        String result = unifiedAuthService.register(param);
        return R.ok(result);
    }

    /**
     * 统一登录接口
     * 支持用户和商家登录
     *
     * @param param 登录参数
     * @return 登录结果
     */
    @SaIgnore
    @PostMapping("/login")
    public R<UnifiedLoginDTO> login(@Validated @RequestBody UnifiedLoginParam param) {
        UnifiedLoginDTO result = unifiedAuthService.login(param);
        return R.ok(result);
    }

    /**
     * 重置密码接口
     *
     * @param param 重置密码参数
     * @return 操作结果
     */
    @SaIgnore
    @PostMapping("/reset-password")
    public R<String> resetPassword(@Validated @RequestBody UnifiedResetPasswordParam param) {
        String result = unifiedAuthService.resetPassword(param);
        return R.ok(result);
    }

    /**
     * 发送验证码接口
     *
     * @param account 账号（手机号或邮箱）
     * @param type 验证码类型：1-注册，2-重置密码
     * @return 发送结果
     */
    @SaIgnore
    @GetMapping("/send-captcha")
    public R<String> sendCaptcha(@RequestParam String account, @RequestParam Integer type) {
        String result = unifiedAuthService.sendCaptcha(account, type);
        return R.ok(result);
    }

    /**
     * 检查账号是否可用
     *
     * @param account 账号（手机号或邮箱）
     * @param accountType 账户类型：USER-普通用户，MERCHANT-商家
     * @return 是否可用
     */
    @SaIgnore
    @GetMapping("/check-account")
    public R<Boolean> checkAccountAvailable(@RequestParam String account, @RequestParam String accountType) {
        boolean available = unifiedAuthService.checkAccountAvailable(account, accountType);
        return R.ok(available);
    }


    /**
     * 登出
     *
     * @return
     */
    @PostMapping("/logout")
    public R<Boolean> logout() {
        StpUtil.logout();
        return R.ok(true);
    }
    /**
     *  账号注销   记录注销原因 注销的账号还能再次注册登录 新建一张表保存账号注销信息 删除账户表 ，
     */

    @PostMapping("/cancelAccount")
    public R<Boolean> cancelAccount(@RequestBody AccountCancelDTO dto) {
        Long accountId = unifiedAuthService.currentUserId();
        unifiedAuthService.cancelAccount(accountId, dto);
        return R.ok(true);
    }


} 