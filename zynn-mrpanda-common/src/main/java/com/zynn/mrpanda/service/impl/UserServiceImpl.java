package com.zynn.mrpanda.service.impl;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Lists;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.config.MailManager;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.event.SendGoldCoinsEvent;
import com.zynn.mrpanda.common.util.JacksonUtil;
import com.zynn.mrpanda.dao.mapper.UserMapper;
import com.zynn.mrpanda.model.dto.*;
import com.zynn.mrpanda.model.entity.User;
import com.zynn.mrpanda.model.entity.UserInfo;
import com.zynn.mrpanda.model.param.user.*;
import com.zynn.mrpanda.service.FileService;
import com.zynn.mrpanda.service.UserInfoService;
import com.zynn.mrpanda.service.UserService;
import com.zynn.mrpanda.service.aliyun.SmsManager;
import com.zynn.mrpanda.service.aliyun.SmsTemplate;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 人员表 服务实现类
 *
 * @author dingpengkai
 * @since 2024-05-31
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private MailManager mailManager;
    @Value("${spring.profiles.active}")
    private String activeProfile;
    @Autowired
    private UserInfoService userInfoService;
    @Autowired
    private FileService fileService;
    @Value("${server.servlet.context-path}")
    public String apiPrefix;
    @Autowired
    private SmsManager smsManager;

    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User register(RegisterParam param) {
        String password = param.getPassword();
        if (!password.equals(param.getRepeatPassword())) {
            throw AppException.ofInternal("两次密码输入不一致");
        }
        return executeRegister(param.getEmail(), null, param.getCaptcha(), param.getPassword());
    }

    private User executeRegister(String email, String phone, String captcha, String password) {
        if (StringUtils.isBlank(email) && StringUtils.isBlank(phone)) {
            throw AppException.ofInternal("手机号邮箱不能同时为空");
        }
        if (StringUtils.isNotBlank(email) && StringUtils.isNotBlank(phone)) {
            throw AppException.ofInternal("手机号邮箱只能选一个");
        }
        String uid = IdUtil.fastSimpleUUID();
        //检查当前账号是否注册
        User u = lambdaQuery().eq(User::getUid, uid).oneOpt().orElse(null);
        if (ObjectUtils.isNotEmpty(u)) {
            throw AppException.ofInternal("服务忙，请稍后重试！");
        }
        String redisCaptcha;
        if (StringUtils.isNotBlank(email)) {
            redisCaptcha =
                    stringRedisTemplate.opsForValue().get(RedisConsts.UserEnum.email_register_captcha.getKey() + email);
            User u1 = lambdaQuery().eq(User::getEmail, email).oneOpt().orElse(null);
            if (ObjectUtils.isNotEmpty(u1)) {
                throw AppException.ofInternal("邮箱已注册");
            }
        } else {
            redisCaptcha =
                    stringRedisTemplate.opsForValue().get(RedisConsts.UserEnum.sms_captcha_login.getKey() + phone);
            List<User> list = lambdaQuery().eq(User::getPhone, phone).list();
            if (CollectionUtil.isNotEmpty(list)) {
                throw AppException.ofInternal("手机号已注册");
            }
        }
        if (!captcha.equals(redisCaptcha)) {
            throw AppException.ofError(ResponseEnum.VERIFY_CODE_FAIL);
        }

        //新增用户信息
        User user = new User();
        if (StringUtils.isNotBlank(password)) {
            user.setPassword(encryptPassword(password));
        }
        user.setEmail(email);
        user.setUid(uid);
        user.setPhone(phone);
        save(user);

        UserInfo userInfo = new UserInfo();
        userInfo.setUserId(user.getId());
        String name;
        if (StringUtils.isNotBlank(email)) {
            name = email.substring(0, email.lastIndexOf("@"));
        } else {
            name = phone;
        }
        userInfo.setName(name);
        userInfo.setNickname(name);
        userInfoService.save(userInfo);
        applicationEventPublisher.publishEvent(new SendGoldCoinsEvent(user));
        return user;
    }

    /**
     * 邮件激活方法中完成用户账户信息入库
     *
     * @param dateStr
     * @param code
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String emailConfirm(String dateStr, String code) {
        String val =
                stringRedisTemplate.opsForValue().get(RedisConsts.UserEnum.email_verify_key.getKey() + dateStr + ":" + code);
        if (StringUtils.isBlank(val)) {
            return "链接已失效";
        }
        Map<String, String> map = JacksonUtil.parse(val, new TypeReference<Map<String, String>>() {});
        String email = map.get("email");

        //新增用户信息
        User user = new User();
        user.setPassword(map.get("password"));
        user.setEmail(email);
        user.setUid(MapUtil.getStr(map, "uid"));
//        user.setAccountId(account.getId());
        save(user);

        UserInfo userInfo = new UserInfo();
        userInfo.setUserId(user.getId());
        userInfo.setName(email.substring(0, email.lastIndexOf("@")));
        userInfo.setNickname(email.substring(0, email.lastIndexOf("@")));
        userInfoService.save(userInfo);
        return "注册成功！";
    }

    /**
     * 账号登录
     *
     * @param param
     * @return
     */
    @Override
    public LoginDTO login(LoginParam param) {
        String username = param.getUsername();
        String password = param.getPassword();
        User user;
        //账号登录
        user = lambdaQuery().eq(User::getEmail, username).oneOpt().orElse(null);
        if (ObjectUtils.isEmpty(user)) {
            throw AppException.ofInternal("用户不存在");
        }
        user = lambdaQuery().eq(User::getEmail, username)
                .eq(User::getPassword, encryptPassword(password)).oneOpt().orElse(null);
        if (ObjectUtils.isEmpty(user)) {
            throw AppException.ofInternal("密码错误");
        }
        //执行登录
        StpUtil.login(user.getId());
        return packLoginDTO(user);
    }

    @Override
    public LoginDTO phoneLogin(PhoneLoginParam param) {
        String phone = param.getPhone();
        String captcha = param.getCaptcha();
        String redisCaptcha =
                stringRedisTemplate.opsForValue().get(RedisConsts.UserEnum.sms_captcha_login.getKey() + phone);
        if (!captcha.equals(redisCaptcha)) {
            throw AppException.ofError(ResponseEnum.VERIFY_CODE_FAIL);
        }
        User user = lambdaQuery().eq(User::getPhone, phone).oneOpt().orElse(null);
        if (ObjectUtils.isEmpty(user)) {
            user = executeRegister(null, phone, captcha, null);
        }
        StpUtil.login(user.getId());
        return packLoginDTO(user);
    }

    @Override
    public List<User> retrievePass(RetrievePassParam param) {
        if (StringUtils.isBlank(param.getEmail()) && StringUtils.isBlank(param.getPhone())) {
            throw AppException.ofInternal("手机号邮箱不能同时为空");
        }
        if (StringUtils.isNotBlank(param.getEmail()) && StringUtils.isNotBlank(param.getPhone())) {
            throw AppException.ofInternal("手机号邮箱只能选一个");
        }
        String captcha = param.getCaptcha();
        String email = param.getEmail();
        String phone = param.getPhone();
        if (StringUtils.isNotBlank(param.getEmail())) {
            User u = lambdaQuery().eq(User::getEmail, email).oneOpt().orElse(null);
            if (ObjectUtils.isEmpty(u)) {
                throw AppException.ofInternal("用户不存在");
            }
            //邮箱找回
            String captRedis =
                    stringRedisTemplate.opsForValue().get(RedisConsts.UserEnum.retrieve_pass_captcha_email.getKey() + email);
            if (StringUtils.isBlank(captRedis) || !captRedis.equals(captcha)) {
                throw AppException.ofError(ResponseEnum.VERIFY_CODE_FAIL);
            }

            return Lists.newArrayList(u);
        } else {
            //手机号找回
            List<User> users = lambdaQuery().eq(User::getPhone, phone).list();
            if (CollectionUtil.isEmpty(users)) {
                throw AppException.ofInternal("用户不存在");
            }
            String captRedis =
                    stringRedisTemplate.opsForValue().get(RedisConsts.UserEnum.retrieve_pass_captcha_phone.getKey() + phone);
            if (StringUtils.isBlank(captRedis) || !captRedis.equals(captcha)) {
                throw AppException.ofError(ResponseEnum.VERIFY_CODE_FAIL);
            }
            return users;
        }
    }

    @Override
    public String fetchCaptcha(String phone, String email, int type) {
        if (StringUtils.isBlank(phone) && StringUtils.isBlank(email)) {
            throw AppException.ofInternal("手机号和邮箱不能同时为空");
        }
        if (StringUtils.isNotBlank(phone) && StringUtils.isNotBlank(email)) {
            throw AppException.ofInternal("手机号和邮箱只能选择其一");
        }
        switch (type) {
            case 1:
                // 邮箱注册验证码
                return sendEmailCaptcha(email, type);
            case 2:
                // 忘记密码
                if (StringUtils.isNotBlank(email)) {
                    // 邮箱验证码密码重置
                    return sendEmailCaptcha(email, type);
                } else {
                    // 手机号验证码密码重置
                    return sendPhoneCaptcha(phone, type);
                }
            case 3:
                // 手机号验证码 登录/注册
                return sendPhoneCaptcha(phone, type);
            default:
                throw AppException.ofInternal("无效的验证码类型: " + type);
        }
    }

    private String sendPhoneCaptcha(String phone, int type) {
        Assert.notBlank(phone, "手机号不能为空");
        //手机号验证码
        String captcha = RandomUtil.randomInt(100001, 999999) + "";
        String message;
        String redisKey;
        switch (type) {
            case 2:
                redisKey =
                        RedisConsts.UserEnum.retrieve_pass_captcha_phone.getKey() + phone;
                message = "【密码重置】手机验证码发送成功（十分钟内有效）！";
                break;
            case 3:
                redisKey = RedisConsts.UserEnum.sms_captcha_login.getKey() + phone;
                message = "【用户登录】手机验证码发送成功（十分钟内有效）！";
                break;
            default:
                throw AppException.ofInternal("parameter error");
        }
        stringRedisTemplate.opsForValue().set(redisKey, captcha, 10, TimeUnit.MINUTES);
        smsManager.sendSms(phone, SmsTemplate.VERIFY_CODE, Collections.singletonMap("code", captcha));
        return message;
    }

    private String sendEmailCaptcha(String email, int type) {
        Assert.notBlank(email, "邮箱不能为空");
        String captcha = RandomUtil.randomInt(100001, 999999) + "";
        String redisKey;
        String message;
        switch (type) {
            case 1:
                //邮箱注册验证码
                mailManager.sendHtml(Lists.newArrayList(email), " - ",
                        "<html>" +
                                "<body>" +
                                "<p><span style=\"line-height:1.5\"> - 平台账号注册</span></p>" +
                                "<p style=\"text-indent:2em;\"><span style=\"line-height:1.5\">验证码 (十分钟内有效)" +
                                "：<strong><span style=\"font-size:18px;color:#f60a0a\">" +
                                captcha + "</span></strong></span></p><p style=\"text-indent:2em;\"></p>" +
                                "</body>" +
                                "</html>");
                redisKey = RedisConsts.UserEnum.email_register_captcha.getKey() + email;
                message = "【邮箱注册】 验证码发送成功！";
                break;
            case 2:
                String content = "<html>" +
                        "<body>" +
                        "<p><span style=\"line-height:1.5\">正在进行平台密码重置</span></p>" +
                        "<p style=\"text-indent:2em;\"><span style=\"line-height:1.5\">验证码：<strong><span " +
                        "style=\"font-size:18px;color:#f60a0a\">" +
                        captcha + "</span></strong></span></p><p style=\"text-indent:2em;\"></p>" +
                        "</body>" +
                        "</html>";
                mailManager.sendHtml(Collections.singletonList(email), "中影年年 - 密码重置", content);
                redisKey = RedisConsts.UserEnum.retrieve_pass_captcha_email.getKey() + email;
                message = "【密码重置】邮箱验证码发送成功！";
                break;
            default:
                throw AppException.ofInternal("parameter error");
        }
        stringRedisTemplate.opsForValue().set(redisKey, captcha, 10, TimeUnit.MINUTES);
        return message;
    }

    @Override
    public String resetPass(ResetPassParam param) {
        String phone = param.getPhone();
        String email = param.getEmail();
        String captcha = param.getCaptcha();
        String newPass = param.getPassword();
        if (StringUtils.isBlank(phone) && StringUtils.isBlank(email)) {
            throw AppException.ofInternal("手机号邮箱不能同时为空");
        }
        if (StringUtils.isNotBlank(phone) && StringUtils.isNotBlank(email)) {
            throw AppException.ofInternal("手机号邮箱只能选一个");
        }
        List<User> users;
        String redisCapt;
        if (StringUtils.isNotBlank(phone)) {
            redisCapt =
                    stringRedisTemplate.opsForValue().get(RedisConsts.UserEnum.retrieve_pass_captcha_phone.getKey() + phone);
            users = lambdaQuery().eq(User::getPhone, phone).list();
        } else {
            redisCapt =
                    stringRedisTemplate.opsForValue().get(RedisConsts.UserEnum.retrieve_pass_captcha_email.getKey() + email);
            users = lambdaQuery().eq(User::getEmail, email).list();
        }
        if (StringUtils.isBlank(redisCapt) || !redisCapt.equals(captcha)) {
            throw AppException.ofError(ResponseEnum.VERIFY_CODE_FAIL);
        }
        if (CollectionUtil.isEmpty(users)) {
            throw AppException.ofInternal("用户不存在");
        }
        boolean update = lambdaUpdate().set(User::getPassword, encryptPassword(newPass)).in(User::getId,
                users.stream().map(User::getId).collect(Collectors.toList())).update();
        return update ? "重置成功！" : "重置失败！";
    }


    @Override
    public UserDTO getUser(Long userId) {
        User user = lambdaQuery().eq(User::getId, userId).oneOpt().orElse(null);
        if (ObjectUtils.isEmpty(user)) {
            return null;
        }
        UserInfo userInfo = userInfoService.lambdaQuery().eq(UserInfo::getUserId, userId).one();
        UserDTO dto = new UserDTO();
        dto.setUid(user.getUid());
        dto.setEmail(user.getEmail());
        dto.setUserId(user.getId());
        dto.setAccountId(user.getAccountId());
        dto.setPhone(user.getPhone());
        dto.setAddTime(user.getAddTime());
        dto.setName(userInfo.getName());
        dto.setNickname(userInfo.getNickname());
        dto.setThum(userInfo.getThum());
        dto.setJobId(userInfo.getJobId());
//        if (StpUtil.isLogin(userId)) {
//            //获取 token 信息
//            dto.setToken(StpUtil.getTokenValueByLoginId(userId));
//        }
        return dto;
    }

    /**
     * 获取当前登录用户信息
     *
     * @return
     */
    @Override
    public UserDTO currentUser() {
        if (!StpUtil.isLogin()) {
            throw AppException.ofError(ResponseEnum.NO_LOGIN);
        }
        Long userId = StpUtil.getLoginIdAsLong();
        User user = lambdaQuery().eq(User::getId, userId).oneOpt().orElse(null);
        Assert.notNull(user, "用户{}不存在", userId);
        UserInfo userInfo = userInfoService.lambdaQuery().eq(UserInfo::getUserId, userId).one();
        UserDTO dto = new UserDTO();
        dto.setUid(user.getUid());
        dto.setEmail(user.getEmail());
        dto.setUserId(user.getId());
        dto.setAccountId(user.getAccountId());
        dto.setPhone(user.getPhone());
        dto.setAddTime(user.getAddTime());
        dto.setName(userInfo.getName());
        dto.setNickname(userInfo.getNickname());
        dto.setThum(userInfo.getThum());
        dto.setJobId(userInfo.getJobId());
        //获取 token 信息
        dto.setToken(StpUtil.getTokenValue());
        return dto;
    }

    /**
     * 获取当前登录用户id
     *
     * @return
     */
    @Override
    public Long currentUserId() {
        return StpUtil.getLoginIdAsLong();
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean addUser(UserAddParam param) {
        String name = param.getName();
        String phone = param.getPhone();
        Long jobId = param.getJobId();
        Long accountId = currentUser().getAccountId();
        //新增用户信息
        User user = new User();
        user.setPassword(encryptPassword("123456"));
        user.setPhone(phone);
        user.setUid(IdUtil.fastSimpleUUID());
        user.setAccountId(accountId);
        boolean save = save(user);
        UserInfo userInfo = new UserInfo();
        userInfo.setUserId(user.getId());
        userInfo.setName(name);
        userInfo.setNickname(name);
        userInfo.setJobId(jobId);
        boolean save1 = userInfoService.save(userInfo);
        return save && save1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateUser(UserUpdateParam param) {
        Long userId = param.getId();
        String phone = param.getPhone();
        List<User> list = lambdaQuery().eq(User::getPhone, phone).list();
        if (CollectionUtil.isNotEmpty(list)){
            throw AppException.ofInternal("该手机号以关联其他账号");
        }

        if (StringUtils.isNotBlank(phone)) {
            User user = new User();
            user.setPhone(phone);
            user.setId(userId);
            updateById(user);
        }
        //删除旧头像
        UserInfo ui = userInfoService.lambdaQuery().eq(UserInfo::getUserId, userId).one();
        if (ObjectUtils.isNotEmpty(ui.getThum()) && ObjectUtils.isNotEmpty(param.getThum()) && !ui.getThum().equals(param.getThum())) {
            fileService.deleteFile(ui.getThum());
        }
        LambdaUpdateWrapper<UserInfo> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UserInfo::getUserId, userId);
        boolean isUpdate = false;
        if (StringUtils.isNotBlank(param.getName())) {
            wrapper.set(UserInfo::getName, param.getName());
            isUpdate = true;
        }
        if (ObjectUtils.isNotEmpty(param.getJobId())) {
            wrapper.set(UserInfo::getJobId, param.getJobId());
            isUpdate = true;
        }
        if (StringUtils.isNotBlank(param.getNickname())) {
            wrapper.set(UserInfo::getNickname, param.getNickname());
            isUpdate = true;
        }
        if (ObjectUtils.isNotEmpty(param.getThum())) {
            wrapper.set(UserInfo::getThum, param.getThum());
            isUpdate = true;
        }
        if (StringUtils.isNotBlank(param.getHead())) {
            wrapper.set(UserInfo::getHead, param.getHead());
            isUpdate = true;
        }
        if (isUpdate) {
            userInfoService.update(wrapper);
        }
        return Boolean.TRUE;
    }


    /**
     * 获取用户常用信息
     *
     * @param id
     * @return
     */
    @Override
    public UserCommonDTO getCommonUser(Long id) {
        if (ObjectUtils.isEmpty(id)) {
            return null;
        }
        List<UserCommonDTO> userList = userMapper.getCommonUser(Collections.singletonList(id));
        UserCommonDTO user = userList.get(0);
        if (ObjectUtils.isEmpty(user)) {
            return user;
        }
        if (ObjectUtils.isNotEmpty(user.getThum())) {
            SimpleFileDTO simpleFile = fileService.getSimpleFile(user.getThum());
            user.setThumFile(simpleFile);
        }
        return user;
    }

    /**
     * 批量获取用户常用信息
     *
     * @param ids
     * @return
     */
    @Override
    public List<UserCommonDTO> getCommonUserList(Collection<Long> ids) {
        if (CollectionUtil.isNotEmpty(ids)) {
            List<UserCommonDTO> list = userMapper.getCommonUser(ids);
            list.forEach(d -> {
                if (ObjectUtils.isNotEmpty(d.getThum())) {
                    SimpleFileDTO simpleFile = fileService.getSimpleFile(d.getThum());
                    d.setThumFile(simpleFile);
                }
            });
            return list;
        }
        return Collections.emptyList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean modifyPass(ModifyPassParam param) {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = lambdaQuery().eq(User::getId, userId).oneOpt().orElse(null);
        Assert.notNull(user, "用户{}不存在", userId);
        if (!encryptPassword(param.getOldPass()).equals(user.getPassword())) {
            throw AppException.ofInternal("原密码不正确");
        }
        return lambdaUpdate().set(User::getPassword, encryptPassword(param.getNewPass())).eq(User::getId, userId).update();
    }


    @Override
    public LoginDTO packLoginDTO(User user) {
        UserInfo userInfo = userInfoService.lambdaQuery().eq(UserInfo::getUserId, user.getId()).one();
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();
        LoginDTO dto = new LoginDTO();
        dto.setToken(tokenInfo.getTokenValue());
        LoginDTO.UserInfo ui = new LoginDTO.UserInfo();
        ui.setUserId(user.getId());
        ui.setUid(user.getUid());
        ui.setPhone(user.getPhone());
        ui.setEmail(user.getEmail());
        ui.setAccountId(user.getAccountId());
        ui.setAddTime(user.getAddTime());
        ui.setWechatOpenid(user.getWechatOpenid());
        ui.setName(userInfo.getName());
        ui.setNickname(userInfo.getNickname());
        ui.setThum(userInfo.getThum());
        if (ObjectUtils.isNotEmpty(userInfo.getThum())) {
            ui.setThumFile(fileService.getSimpleFile(userInfo.getThum()));
        }
        ui.setHead(userInfo.getHead());
        ui.setJobId(userInfo.getJobId());
        ui.setPoints(userInfo.getPoints());
        dto.setUser(ui);
        return dto;
    }

    @Override
    public User phoneRegister(PhoneRegisterParam param) {
        String password = param.getPassword();
        if (!password.equals(param.getRepeatPassword())) {
            throw AppException.ofInternal("两次密码输入不一致");
        }
        return executeRegister(null, param.getPhone(), param.getCaptcha(), password);
    }

    @Override
    public LoginDTO phoneLoginByPwd(PhoneLoginByPwdParam param) {
        String phone = param.getPhone();
        String password = param.getPassword();
        User user;
        //账号登录
        user = lambdaQuery().eq(User::getPhone, phone).oneOpt().orElse(null);
        if (ObjectUtils.isEmpty(user)) {
            throw AppException.ofInternal("用户不存在！");
        }
        user = lambdaQuery().eq(User::getPhone, phone)
                .eq(User::getPassword, encryptPassword(password)).oneOpt().orElse(null);
        if (ObjectUtils.isEmpty(user)) {
            throw AppException.ofInternal("密码错误！");
        }
        //执行登录
        StpUtil.login(user.getId());
        return packLoginDTO(user);
    }

    @Override
    public CheckAccountResult checkAccount(CheckAccountParam param) {
        String account = param.getAccount();
        Integer type = param.getType();
        User user;
        switch (type) {
            case 1:
                user = lambdaQuery().eq(User::getPhone, account).oneOpt().orElse(null);
                break;
            case 2:
                user = lambdaQuery().eq(User::getEmail, account).oneOpt().orElse(null);
                break;
            default:
                throw AppException.ofError(ResponseEnum.ARGUMENT_NOT_VALID);
        }
        CheckAccountResult result = new CheckAccountResult();
        result.setState(ObjectUtils.isEmpty(user) ? 0 : 1);
        return result;

    }


}
