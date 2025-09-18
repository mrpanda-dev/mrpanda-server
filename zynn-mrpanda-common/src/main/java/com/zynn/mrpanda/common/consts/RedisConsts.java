package com.zynn.mrpanda.common.consts;

import com.zynn.mrpanda.common.IConsts;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * @author dingpengkai
 * @description: redis 常量 通常结合 RedisModel 使用
 * @date 2024-08-19
 */
@Slf4j
@Component
public class RedisConsts {

    @Autowired
    private IConsts consts;

    //项目名
    public static String projectName;

    @PostConstruct
    public void init() {
        projectName = consts.project().getName();
        log.info("[PostConstruct] 初始化 RedisConsts 项目名:{}", projectName);
    }

    public static String userPrefix() {
        return projectName + ":user:";
    }

    public static String filePrefix() {
        return projectName + ":file:";
    }

    public static String orderPrefix() {
        return projectName + ":order:";
    }

    public static String lockPrefix() {
        return projectName + ":lock:";
    }
    public static String pointsPrefix() {
        return projectName + ":points:";
    }
    /**
     * 任务相关
     */
    public static String  taskPrefix(){
        return projectName + ":task:";
    }

    /**
     * 消费统计相关
     */
    public static String  consumptionPrefix(){
        return projectName + ":consumption:";
    }

    /**
     * 分红前缀
     */
    public static String dividendPrefix() {
        return projectName + ":dividend:";
    }

    /**
     * 活动缓存
     */
    public static String activityPrefix() {
        return projectName + ":activity:";
    }

    /**
     * 推特
     */
    public static String twitterPrefix() {
        return projectName + ":twitter:";
    }

    /**
     * 锁相关
     */
    @Getter
    @AllArgsConstructor
    public enum LockEnum {

        order_cancel_lock(lockPrefix() + "order_cancel_lock", "订单取消定时任务锁"),
        file_cleanup_lock(lockPrefix() + "file_cleanup_lock", "已删除文件清理定时任务锁"),
        vip_expire_lock(lockPrefix() + "vip_expire_lock", "会员自动失效定时任务锁"),
        //积分锁
        points_lock(lockPrefix() + "points_lock:", "积分锁"),
        ;

        private final String key;
        private final String intro;
    }

    /**
     * 社区聊天相关
     */
    public static String communityPrefix() {
        return projectName + ":comity:";
    }

    /**
     * 用户相关
     */
    @Getter
    @AllArgsConstructor
    public enum UserEnum {

        email_verify_key(userPrefix() + "email_verify:", "邮箱验证"),
        email_register_captcha(userPrefix() + "email_register_captcha:", "邮箱注册"),
        phone_register_captcha(userPrefix() + "phone_register_captcha:", "手机号注册"),
        retrieve_pass_captcha_email(userPrefix() + "retrieve_pass_captcha:email:", "找回密码-邮箱"),
        retrieve_pass_captcha_phone(userPrefix() + "retrieve_pass_captcha:phone:", "找回密码-手机号"),
        sms_captcha_login(userPrefix() + "sms_captcha:login:", "手机验证码 登录/注册"),
        ;

        private final String key;
        private final String intro;
    }

    /**
     * 文件相关
     */
    @Getter
    @AllArgsConstructor
    public enum FileEnum {

        globle_file_id(filePrefix() + "globle_file_id", "全局文件自增id"),
        file_console(filePrefix() + "file_console", "文件表控制台"),
        file_hash(filePrefix() + "file_hash", "文件数据缓存")
        ;

        private final String key;
        private final String intro;
    }

    /**
     * 订单相关
     */
    @Getter
    @AllArgsConstructor
    public enum OrderEnum {

        order_no_suf(orderPrefix() + "order_no_suf", "订单号自增后缀号"),
        //订单防重复提交
        order_no_idempotent(orderPrefix() + "order_no_idempotent:", "订单防重复提交"),

        ;

        private final String key;
        private final String intro;
    }

    /**
     * 积分相关
     */
    @Getter
    @AllArgsConstructor
    public enum PointsEnum {

        //积分幂等
        points_idempotent(pointsPrefix() + "points_idempotent:", "积分幂等"),
        //地区金币兑换比例
        points_exchange_rate(pointsPrefix() + "exchange_rate:", "地区金币兑换比例"),
        ;

        private final String key;
        private final String intro;
    }

    /**
     * 商家信息 用户信息
     */
    @Getter
    @AllArgsConstructor
    public enum AccountEnum {

        merchant_info(projectName + ":merchant:info:", "商家信息"),
        user_info(projectName + ":user:info:", "用户信息"),
        ;

        private final String key;
        private final String intro;
    }

    /**
     * 任务相关
     */
    @Getter
    @AllArgsConstructor
    public enum TaskEnum {

        TASK_PARTICIPANTS_COUNT_KEY(taskPrefix() + "participants:count:", "任务参与者计数器"),
        TASK_PARTICIPANTS_MAX_KEY(taskPrefix() + "participants:max:", "任务参数者最大人数"),
        TASK_PARTICIPANTS_USERS_KEY(taskPrefix() + "task:participants:users:", "任务参与的用户"),
        ;
        private final String key;
        private final String intro;
    }
    /**
     * 消费统计相关
     */
    @Getter
    @AllArgsConstructor
    public enum ConsumptionEnum {
        USER_CONSUMPTION_KEY(consumptionPrefix() + "consumption:user:", "用户消费统计"),
        PLATFORM_CONSUMPTION_KEY(consumptionPrefix() + "consumption:platform:", "平台消费统计"),
        SYNC_FLAG_KEY(consumptionPrefix() + "sync:flag:", "同步标志"),
        ;
        private final String key;
        private final String intro;
    }
    /**
     * 分红积分相关
     */
    @Getter
    @AllArgsConstructor
    public enum DividendEnum {
        USER_PENDING_DIVIDEND_KEY(dividendPrefix() + "pending:user", "用户待发放分红积分"),
        USER_TOTAL_DIVIDEND_KEY(dividendPrefix() + "total:user", "用户已发放分红积分总量"),
        LAST_SETTLEMENT_KEY(dividendPrefix() + "last:settlement", "上次结算时间"),
        ;

        private final String key;
        private final String intro;
    }

    /**
     * 活动相关
     */
    @Getter
    @AllArgsConstructor
    public enum ActivityEnum {
        ACTIVITY_KEY(activityPrefix() + "activity:", "活动"),
        ACTIVITY_SESSION_LIST_KEY(activityPrefix() + "activity:session-list:", "活动场次列表"),
        ACTIVITY_SESSION_KEY(activityPrefix() + "activity:session:", "活动场次")
        ;
        private final String key;
        private final String intro;
    }

    /**
     * 社区相关
     */
    @Getter
    @AllArgsConstructor
    public enum CommunityEnum {

        CHAT_USER_EXTEND(communityPrefix() + "user:", "用户社区聊天扩展信息"),
        GROUP_COUNT_KEY(communityPrefix() + "groups", "统计群成员数"),
        GROUP_CLASSIFY_KEY(communityPrefix() + "classify:", "统计群成员数"),
        ;

        private final String key;
        private final String intro;
    }

    /***
     * 推特相关
     */
    @Getter
    @AllArgsConstructor
    public enum TwitterEnum {

        TWITTER_REQUEST_TOKEN_KEY(twitterPrefix() + "oauth:requestToken:", "推特请求令牌"),
        TWITTER_AUTH_PARAM_KEY(twitterPrefix() + "auth:param:", "推特授权参数"),

        ;


        private final String key;
        private final String intro;
    }
}
