package com.zynn.mrpanda.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.enums.AccountTypeEnum;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.util.CacheUtil;
import com.zynn.mrpanda.common.util.SendMessageUtil;
import com.zynn.mrpanda.dao.mapper.AccountCancelLogMapper;
import com.zynn.mrpanda.model.dto.AccountCancelDTO;
import com.zynn.mrpanda.model.dto.UnifiedLoginDTO;
import com.zynn.mrpanda.model.entity.*;
import com.zynn.mrpanda.model.param.auth.UnifiedLoginParam;
import com.zynn.mrpanda.model.param.auth.UnifiedRegisterParam;
import com.zynn.mrpanda.model.param.auth.UnifiedResetPasswordParam;
import com.zynn.mrpanda.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * 统一认证服务实现类
 *
 * @author dingpengkai
 * @since 2024-12-26
 */
@Slf4j
@Service
public class UnifiedAuthServiceImpl implements UnifiedAuthService {

    @Autowired
    private AccountService accountService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private MerchantService merchantService;
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private SendMessageUtil sendMessageUtil;

    @Autowired
    private CacheUtil cacheUtil;

    @Autowired
    private PointsService pointsService;

    @Autowired
    private AccountCancelLogMapper accountCancelLogMapper;

    @Autowired
    @Lazy
    private TaskService taskService;

    private static final String PREFIX = "MP";

    @Autowired
    private CommtyGroupService commitGroupService;

    private static final String PHONE_PATTERN = "^1[3-9]\\d{9}$";
    private static final String EMAIL_PATTERN = "^.+@.+$";
    


    @Override
    @Transactional(rollbackFor = Exception.class)
    public String register(UnifiedRegisterParam param) {
        // 参数校验
        validateRegisterParam(param);
        
        String accountType = param.getAccountType();
        String phone = param.getPhone();
        String email = param.getEmail();
        String captcha = param.getCaptcha();
        
        // 确定使用的账号类型（手机号或邮箱）
        String account = StringUtils.isNotBlank(phone) ? phone : email;
        
        // 检查账号是否已被注册
        if (accountService.isPhoneRegistered(phone) || accountService.isEmailRegistered(email)) {
            throw AppException.ofInternal(ResponseEnum.ACCOUNT_ALREADY_EXISTS);
        }
        
        // 验证验证码
        validateCaptcha(account, captcha, 1);
        
        // 创建账户
        Account newAccount = createAccount(param);
        
        // 根据账户类型创建对应的用户或商家信息
        if (AccountTypeEnum.USER.getCode().equals(accountType)) {
            createUserProfile(newAccount, param);
        } else if (AccountTypeEnum.MERCHANT.getCode().equals(accountType)) {
            createMerchantProfile(newAccount, param);
        }

        Points points = new Points();
        points.setUserId(newAccount.getId());
        points.setTotalPoints(new BigDecimal(0));
        points.setAvailablePoints(new BigDecimal(0));
        points.setFrozenPoints(new BigDecimal(0));
        points.setCreateTime(LocalDateTime.now());
        pointsService.save(points);

        log.info("用户注册成功: accountType={}, account={}", accountType, account);
        return "success";
    }

    @Override
    public UnifiedLoginDTO login(UnifiedLoginParam param) {
        String accountType = param.getAccountType();
        String account = param.getAccount();
        String password = param.getPassword();
        
        // 查找账户
        Account accountEntity = accountService.findByAccountAndType(account, accountType);
        if (ObjectUtils.isEmpty(accountEntity)) {
            throw AppException.ofInternal(ResponseEnum.ACCOUNT_NOT_EXIST);
        }
        
        // 验证密码
        String encryptedPassword = encryptPassword(password);
        if (!encryptedPassword.equals(accountEntity.getPassword())) {
            throw AppException.ofInternal(ResponseEnum.PASSWORD_INCORRECT);
        }
        
//        // 检查账户状态
//        if (accountEntity.getStatus() != 0) {
//            throw AppException.ofInternal("账户已被冻结或注销，请联系客服");
//        }
        
        // 生成登录信息
        UnifiedLoginDTO loginDTO = buildLoginDTO(accountEntity);
        
        // 执行登录
//        if (AccountTypeEnum.USER.getCode().equals(accountType)) {
//            StpUtil.login(accountEntity.getUserId());
//        } else {
//            StpUtil.login(accountEntity.getMerchantId());
//        }
        StpUtil.login(accountEntity.getId());
        loginDTO.setToken(StpUtil.getTokenValue());
        
        log.info("用户登录成功: accountType={}, account={}", accountType, account);
        return loginDTO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String resetPassword(UnifiedResetPasswordParam param) {
        String accountType = param.getAccountType();
        String account = param.getAccount();
        String captcha = param.getCaptcha();
        String newPassword = param.getNewPassword();
        String confirmNewPassword = param.getConfirmNewPassword();
        
        // 检查两次密码是否一致
        if (!newPassword.equals(confirmNewPassword)) {
            throw AppException.ofInternal(ResponseEnum.PASSWORD_MISMATCH);
        }
        if (StringUtils.isBlank(captcha)) {
            throw AppException.ofInternal(ResponseEnum.VERIFICATION_CODE_REQUIRED);
        }
        
        // 查找账户
        Account accountEntity = accountService.findByAccountAndType(account, accountType);
        if (ObjectUtils.isEmpty(accountEntity)) {
            throw AppException.ofInternal(ResponseEnum.ACCOUNT_NOT_EXIST);
        }

        // 验证验证码
        validateCaptcha(account, captcha, 2);

        // 更新密码
        accountEntity.setPassword(encryptPassword(newPassword));
        accountService.updateById(accountEntity);
        
        log.info("密码重置成功: accountType={}, account={}", accountType, account);
        return "success！";
    }

    @Override
    public String sendCaptcha(String account, Integer type) {
        // 验证账号格式
//        boolean validPhone = isValidPhone(account);
        boolean validEmail = isValidEmail(account);
        boolean validPhone=!validEmail;
        // 生成验证码（这里简化为6位数字）
        String captcha = String.valueOf((int)((Math.random() * 9 + 1) * 100000));
        
        // 存储到Redis，5分钟过期
        String redisKey="";
        if (type == 1) { // 注册
            if (validPhone){
                redisKey = RedisConsts.UserEnum.phone_register_captcha.getKey() + account;
            }else if (isValidEmail(account)){
                redisKey = RedisConsts.UserEnum.email_register_captcha.getKey() + account;
            }
        } else if (type == 2) { // 重置密码
            if (validPhone){
                redisKey = RedisConsts.UserEnum.retrieve_pass_captcha_phone.getKey() + account;
            }else{
                redisKey = RedisConsts.UserEnum.retrieve_pass_captcha_email.getKey() + account;
            }
        }

        stringRedisTemplate.opsForValue().set(redisKey, captcha, Duration.ofMinutes(1));


        if (validPhone){
            //发送手机验证码
            if (type==1){
                //发送注册验证码
                sendMessageUtil.sendPhoneCaptcha(account,type);
            }else {
                //发送重置密码验证码
                sendMessageUtil.sendPhoneCaptcha(account,type);
            }
        }else{
            //发送邮件验证码
            if (type==1){
                //发送注册验证码
                sendMessageUtil.sendEmailCaptcha(account,type);

            }else {
                //发送重置密码验证码
                sendMessageUtil.sendEmailCaptcha(account,type);

            }
        }
        log.info("发送验证码: account={}, captcha={}, type={}", account, captcha, type);
        
        return "success";
    }

    @Override
    public boolean checkAccountAvailable(String account, String accountType) {
        boolean validEmail = isValidEmail(account);
        if (!validEmail) {
            return !accountService.isPhoneRegistered(account);
        } else if (isValidEmail(account)) {
            return !accountService.isEmailRegistered(account);
        }
        return false;
    }

    /**
     * 校验注册参数
     */
    private void validateRegisterParam(UnifiedRegisterParam param) {
        String phone = param.getPhone();
        String email = param.getEmail();
        String password = param.getPassword();
        String confirmPassword = param.getConfirmPassword();
        
        // 检查手机号和邮箱至少填一个
        if (StringUtils.isBlank(phone) && StringUtils.isBlank(email)) {
            throw AppException.ofInternal(ResponseEnum.INVALID_PHONE_EMAIL);
        }
        
//        // 检查手机号和邮箱不能同时填写
//        if (StringUtils.isNotBlank(phone) && StringUtils.isNotBlank(email)) {
//            throw AppException.ofInternal("手机号和邮箱只能选择一个进行注册");
//        }
        
        // 检查密码一致性
        if (!password.equals(confirmPassword)) {
            throw AppException.ofInternal(ResponseEnum.PASSWORD_MISMATCH);
        }
    }

    /**
     * 创建账户
     */
    private Account createAccount(UnifiedRegisterParam param) {
        Account account = new Account();
        account.setUid(IdUtil.fastSimpleUUID());
        account.setPhone(param.getPhone());
        account.setEmail(param.getEmail());
        account.setAccountType(param.getAccountType());
        account.setStatus(0); // 正常状态
        account.setPassword(encryptPassword(param.getPassword()));
        account.setCreateTime(LocalDateTime.now());
        account.setUpdateTime(LocalDateTime.now());
        
        accountService.save(account);
        return account;
    }

    /**
     * 创建用户信息
     */
    private void createUserProfile(Account account, UnifiedRegisterParam param) {
        // 创建用户记录
        User user = new User();
        user.setUid(IdUtil.fastSimpleUUID());
        user.setPhone(param.getPhone());
        user.setEmail(param.getEmail());
        user.setAccountId(account.getId());
        user.setState(0);
        user.setAddTime(LocalDateTime.now());
        String name=PREFIX + RandomUtil.randomNumbers(10);
        user.setNickname(name);
        user.setModifyNickTime(LocalDateTime.now());
        userService.save(user);
        // 更新账户关联
        account.setUserId(user.getId());
        accountService.updateById(account);
    }

    /**
     * 创建商家信息
     */
    private void createMerchantProfile(Account account, UnifiedRegisterParam param) {
        String name=PREFIX + RandomUtil.randomNumbers(10);

        Merchant merchant = new Merchant();
        merchant.setUid(IdUtil.fastSimpleUUID());
        merchant.setAccountId(account.getId());
        merchant.setMerchantName(name);
        merchant.setContactName(name);
//        merchant.setMerchantType(param.getMerchantType());
//        merchant.setBusinessLicense(param.getBusinessLicense());
//        merchant.setAddress(param.getAddress());
//        merchant.setDescription(param.getDescription());
        merchant.setStatus(0); // 待审核
        merchant.setCreateTime(LocalDateTime.now());
        merchant.setUpdateTime(LocalDateTime.now());
        merchantService.save(merchant);
        
        // 更新账户关联
        account.setMerchantId(merchant.getId());
        accountService.updateById(account);
    }

    /**
     * 构建登录响应DTO
     */
    private UnifiedLoginDTO buildLoginDTO(Account account) {
        UnifiedLoginDTO dto = new UnifiedLoginDTO();
        dto.setAccountType(account.getAccountType());
        
        // 设置账户信息
        UnifiedLoginDTO.AccountInfo accountInfo = new UnifiedLoginDTO.AccountInfo();
        accountInfo.setAccountId(account.getId());
        accountInfo.setUid(account.getUid());
        accountInfo.setPhone(account.getPhone());
        accountInfo.setEmail(account.getEmail());
        accountInfo.setStatus(account.getStatus());
        accountInfo.setCreateTime(account.getCreateTime());
        dto.setAccountInfo(accountInfo);
        
        // 根据账户类型设置对应的详细信息
        if (AccountTypeEnum.USER.getCode().equals(account.getAccountType())) {
            User user = userService.getById(account.getUserId());
            
            UnifiedLoginDTO.UserProfile userProfile = new UnifiedLoginDTO.UserProfile();
            userProfile.setUserId(account.getId());
            userProfile.setUid(user.getUid());

            userProfile.setNickname(user.getNickname());
            userProfile.setCreateTime(user.getAddTime());
            dto.setUserProfile(userProfile);
            
        } else if (AccountTypeEnum.MERCHANT.getCode().equals(account.getAccountType())) {
            Merchant merchant = merchantService.getById(account.getMerchantId());
            
            UnifiedLoginDTO.MerchantProfile merchantProfile = new UnifiedLoginDTO.MerchantProfile();
            merchantProfile.setMerchantId(account.getId());
            merchantProfile.setUid(merchant.getUid());
            merchantProfile.setMerchantName(merchant.getMerchantName());
            merchantProfile.setContactName(merchant.getContactName());
            merchantProfile.setMerchantType(merchant.getMerchantType());
            merchantProfile.setBusinessLicense(merchant.getBusinessLicense());
            merchantProfile.setAddress(merchant.getAddress());
            merchantProfile.setDescription(merchant.getDescription());
            merchantProfile.setLogoFileId(merchant.getLogoFileId());
            merchantProfile.setStatus(merchant.getStatus());
            merchantProfile.setAuditRemark(merchant.getAuditRemark());
            merchantProfile.setAuditTime(merchant.getAuditTime());
            merchantProfile.setCreateTime(merchant.getCreateTime());
            merchantProfile.setDirectorCode(merchant.getDirectorCode());
            dto.setMerchantProfile(merchantProfile);
        }
        
        return dto;
    }

    /**
     * 验证验证码
     */
    private void validateCaptcha(String account, String captcha, Integer type) {
        boolean validEmail = isValidEmail(account);
        boolean validPhone=!validEmail;
        String redisKey = "";
        if (type == 1) { // 注册
            if (validPhone){
                redisKey = RedisConsts.UserEnum.phone_register_captcha.getKey() + account;
            }else if (isValidEmail(account)){
                redisKey = RedisConsts.UserEnum.email_register_captcha.getKey() + account;
            }
        } else if (type == 2) { // 重置密码
            if (validPhone){
                redisKey = RedisConsts.UserEnum.retrieve_pass_captcha_phone.getKey() + account;
            }else{
                redisKey = RedisConsts.UserEnum.retrieve_pass_captcha_email.getKey() + account;
            }
        }
        
        String storedCaptcha = stringRedisTemplate.opsForValue().get(redisKey);
        if (StringUtils.isBlank(storedCaptcha)) {
            throw AppException.ofInternal(ResponseEnum.VERIFICATION_CODE_EXPIRED);
        }
        
        if (!captcha.equals(storedCaptcha)) {
            throw AppException.ofInternal(ResponseEnum.VERIFICATION_CODE_INCORRECT);
        }
        
        // 验证成功后删除验证码
        stringRedisTemplate.delete(redisKey);
    }


    /**
     * 验证手机号格式
     */
    private boolean isValidPhone(String phone) {
        return StringUtils.isNotBlank(phone) && Pattern.matches(PHONE_PATTERN, phone);
    }

    /**
     * 验证邮箱格式
     */
    private boolean isValidEmail(String email) {
        return StringUtils.isNotBlank(email) && Pattern.matches(EMAIL_PATTERN, email);
    }

    @Override
    public Merchant merchantByActive(Long merchantId) {

        if (Objects.isNull(merchantId)) {
            merchantId = StpUtil.getLoginIdAsLong();
        }

        String key = RedisConsts.AccountEnum.merchant_info.getKey() + merchantId;

        Long finalMerchantId = merchantId;
        return cacheUtil.getCachedData(key, Merchant.class, () ->
                merchantService.getOne(new LambdaQueryWrapper<Merchant>()
                        .eq(Merchant::getAccountId, finalMerchantId)
                        .eq(Merchant::getStatus, 1))
        );
    }

    @Override
    public Long currentUserId() {
        return StpUtil.getLoginIdAsLong();
    }



    @Transactional
    @Override
    public void cancelAccount(Long accountId, AccountCancelDTO dto) {
        try {
            LambdaQueryChainWrapper<Account> eq = accountService.lambdaQuery().eq(Account::getId, accountId);
            Account account = eq.one();
            AccountCancelLog log = new AccountCancelLog();
            log.setAccountId(accountId);
            log.setReason(dto.getReason());
            log.setCancelTime(new Date());
            log.setPhone(account.getPhone());
            log.setEmail(account.getEmail());
            accountCancelLogMapper.insert(log);
            accountService.removeById(accountId);
            if (AccountTypeEnum.MERCHANT.getCode().equals(account.getAccountType())){
                List<Task> list = taskService.lambdaQuery().eq(Task::getMerchantId, accountId).list();
                for (Task task : list) {
                    stringRedisTemplate.delete(RedisConsts.TaskEnum.TASK_PARTICIPANTS_COUNT_KEY.getKey() + task.getId());
                    stringRedisTemplate.delete(RedisConsts.TaskEnum.TASK_PARTICIPANTS_MAX_KEY.getKey() + task.getId());
                }
                taskService.lambdaUpdate().eq(Task::getMerchantId, accountId).set(Task::getEndTime, new Date()).set(Task::getStatus, 2).set(Task::getIsDeleted, 1).update();
            }

            commitGroupService.cancelDisbandGroup();
            StpUtil.logout();
        } catch (Exception e) {
            throw AppException.ofInternal();
        }

    }


}