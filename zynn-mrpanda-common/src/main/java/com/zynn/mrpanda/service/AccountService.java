package com.zynn.mrpanda.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.entity.Account;

/**
 * 账户统一管理表服务类
 *
 * @author dingpengkai
 * @since 2024-12-26
 */
public interface AccountService extends IService<Account> {

    /**
     * 检查手机号是否已被注册
     * @param phone 手机号
     * @return true-已注册，false-未注册
     */
    boolean isPhoneRegistered(String phone);

    /**
     * 检查邮箱是否已被注册
     * @param email 邮箱
     * @return true-已注册，false-未注册
     */
    boolean isEmailRegistered(String email);

    /**
     * 检查手机号是否已被指定类型账户注册
     * @param phone 手机号
     * @param accountType 账户类型
     * @return true-已注册，false-未注册
     */
    boolean isPhoneRegisteredByType(String phone, String accountType);

    /**
     * 检查邮箱是否已被指定类型账户注册
     * @param email 邮箱
     * @param accountType 账户类型
     * @return true-已注册，false-未注册
     */
    boolean isEmailRegisteredByType(String email, String accountType);

    /**
     * 根据账号和类型查找账户
     * @param account 账号（手机号或邮箱）
     * @param accountType 账户类型
     * @return 账户信息
     */
    Account findByAccountAndType(String account, String accountType);
} 