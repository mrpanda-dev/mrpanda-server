package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.dao.mapper.AccountMapper;
import com.zynn.mrpanda.model.entity.Account;
import com.zynn.mrpanda.service.AccountService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 账户统一管理表服务实现类
 *
 * @author dingpengkai
 * @since 2024-12-26
 */
@Service
public class AccountServiceImpl extends ServiceImpl<AccountMapper, Account> implements AccountService {

    @Override
    public boolean isPhoneRegistered(String phone) {
        if (StringUtils.isBlank(phone)) {
            return false;
        }
        return lambdaQuery().eq(Account::getPhone, phone).count() > 0;
    }

    @Override
    public boolean isEmailRegistered(String email) {
        if (StringUtils.isBlank(email)) {
            return false;
        }
        return lambdaQuery().eq(Account::getEmail, email).count() > 0;
    }

    @Override
    public boolean isPhoneRegisteredByType(String phone, String accountType) {
        if (StringUtils.isBlank(phone) || StringUtils.isBlank(accountType)) {
            return false;
        }
        return lambdaQuery()
                .eq(Account::getPhone, phone)
                .eq(Account::getAccountType, accountType)
                .count() > 0;
    }

    @Override
    public boolean isEmailRegisteredByType(String email, String accountType) {
        if (StringUtils.isBlank(email) || StringUtils.isBlank(accountType)) {
            return false;
        }
        return lambdaQuery()
                .eq(Account::getEmail, email)
                .eq(Account::getAccountType, accountType)
                .count() > 0;
    }

    @Override
    public Account findByAccountAndType(String account, String accountType) {
        if (StringUtils.isBlank(account) || StringUtils.isBlank(accountType)) {
            return null;
        }
        
        return lambdaQuery()
                .and(wrapper -> wrapper
                        .eq(Account::getPhone, account)
                        .or()
                        .eq(Account::getEmail, account)
                )
                .eq(Account::getAccountType, accountType)
                .one();
    }
} 