package com.zynn.mrpanda.service;

import cn.hutool.crypto.digest.DigestUtil;
import com.zynn.mrpanda.common.IConsts;
import com.zynn.mrpanda.model.dto.AccountCancelDTO;
import com.zynn.mrpanda.model.dto.UnifiedLoginDTO;
import com.zynn.mrpanda.model.entity.Merchant;
import com.zynn.mrpanda.model.param.auth.UnifiedLoginParam;
import com.zynn.mrpanda.model.param.auth.UnifiedRegisterParam;
import com.zynn.mrpanda.model.param.auth.UnifiedResetPasswordParam;

/**
 * 统一认证服务接口
 *
 */
public interface UnifiedAuthService {

    /**
     * 统一注册
     * @param param 注册参数
     * @return 注册结果信息
     */
    String register(UnifiedRegisterParam param);

    /**
     * 统一登录
     * @param param 登录参数
     * @return 登录结果
     */
    UnifiedLoginDTO login(UnifiedLoginParam param);

    /**
     * 重置密码
     * @param param 重置密码参数
     * @return 操作结果
     */
    String resetPassword(UnifiedResetPasswordParam param);

    /**
     * 发送验证码
     * @param account 账号（手机号或邮箱）
     * @param type 验证码类型：1-注册，2-重置密码
     * @return 发送结果
     */
    String sendCaptcha(String account, Integer type);

    /**
     * 检查账号是否可用
     * @param account 账号（手机号或邮箱）
     * @param accountType 账户类型
     * @return true-可用，false-不可用
     */
    boolean checkAccountAvailable(String account, String accountType);

    default String encryptPassword(String password) {
        return DigestUtil.md5Hex(IConsts.PASS_SALT + password + IConsts.PASS_SALT);
    }

    /**
     * 查询当前账号是否商家激活
     */
    Merchant merchantByActive(Long merchantId);

    /**
     * 获取用户id
     */
    Long currentUserId();

    /**
     *   账号注销
     */
    void cancelAccount(Long accountId, AccountCancelDTO dto);
}