package com.zynn.mrpanda.service.impl;


import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.util.CacheUtil;
import com.zynn.mrpanda.dao.mapper.ActivityMapper;
import com.zynn.mrpanda.dao.mapper.ActivitySessionMapper;
import com.zynn.mrpanda.dao.mapper.UserActivityRecordMapper;
import com.zynn.mrpanda.model.dto.SessionsByDateDTO;
import com.zynn.mrpanda.model.dto.activity.ActivityDTO;
import com.zynn.mrpanda.model.dto.activity.ActivitySessionDTO;
import com.zynn.mrpanda.model.entity.Activity;
import com.zynn.mrpanda.model.entity.ActivitySession;
import com.zynn.mrpanda.model.entity.RewardVoucher;
import com.zynn.mrpanda.model.entity.UserActivityRecord;
import com.zynn.mrpanda.service.ActivityService;
import com.zynn.mrpanda.service.RewardVoucherService;
import com.zynn.mrpanda.service.UnifiedAuthService;
import org.springframework.beans.BeanUtils;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 活动Service实现类
 */
@Service
public class ActivityServiceImpl implements ActivityService {

    @Resource
    private ActivityMapper activityMapper;

    @Resource
    private ActivitySessionMapper activitySessionMapper;

    @Resource
    private RewardVoucherService rewardVoucherService;

    @Resource
    private UnifiedAuthService unifiedAuthService;

    @Resource
    private CacheUtil cacheUtil;

    @Resource
    private UserActivityRecordMapper userActivityRecordMapper;

    private static final Map<String, Map<String, String>> SESSION_NAME_MAP = new HashMap<>();

    static {
        // 繁体中文
        Map<String, String> zhTW = new HashMap<>();
        zhTW.put("数码救援第一场", "數碼救援第一場");
        zhTW.put("数码救援第二场", "數碼救援第二場");
        zhTW.put("数码救援第三场", "數碼救援第三場");
        zhTW.put("数码救援第四场", "數碼救援第四場");
        zhTW.put("数码救援第五场", "數碼救援第五場");
        SESSION_NAME_MAP.put("zh_TW", zhTW);

        // 英文
        Map<String, String> enUS = new HashMap<>();
        enUS.put("数码救援第一场", "Digital Rescue Round 1");
        enUS.put("数码救援第二场", "Digital Rescue Round 2");
        enUS.put("数码救援第三场", "Digital Rescue Round 3");
        enUS.put("数码救援第四场", "Digital Rescue Round 4");
        enUS.put("数码救援第五场", "Digital Rescue Round 5");
        SESSION_NAME_MAP.put("en_US", enUS);
    }

    @Override
    public List<ActivityDTO> getActivityList() {
        // 查询未删除且未结束的活动
        LambdaQueryWrapper<Activity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Activity::getIsDeleted, 0)
                .orderByDesc(Activity::getCreateTime);

        List<Activity> activities = activityMapper.selectList(queryWrapper);
        List<ActivityDTO> activityDTOList = new ArrayList<>();

        for (Activity activity : activities) {
            ActivityDTO activityDTO = new ActivityDTO();
            BeanUtils.copyProperties(activity, activityDTO);
            activityDTOList.add(activityDTO);
        }

        return activityDTOList;
    }

    @Override
    public ActivityDTO getActivityDetail(Long activityId) {
        Long userId =  unifiedAuthService.currentUserId();

        // 查询活动详情
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw AppException.ofInternal();
        }
        Date now = new Date();

        if (now.after(activity.getEndDate())) {
            throw AppException.ofInternal(ResponseEnum.ACTIVITY_END);
        }

        ActivityDTO activityDTO = new ActivityDTO();
        BeanUtils.copyProperties(activity, activityDTO);

        LambdaQueryWrapper<UserActivityRecord> userActivityRecordLambdaQueryWrapper = new LambdaQueryWrapper<>();
        userActivityRecordLambdaQueryWrapper.eq(UserActivityRecord::getUserId, userId).eq(UserActivityRecord::getActivityId, activityId).eq(UserActivityRecord::getIsDeleted, 0);
        List<UserActivityRecord> userActivityRecords = userActivityRecordMapper.selectList(userActivityRecordLambdaQueryWrapper);
        Map<Long, UserActivityRecord> userActivityRecordMap = userActivityRecords.stream().collect(Collectors.toMap(UserActivityRecord::getSessionId, Function.identity()));
        Map<Long, UserActivityRecord> userActivityRecordVoucherMap = userActivityRecords.stream().filter(r->r.getEarnedPoints() == 1).collect(Collectors.toMap(UserActivityRecord::getSessionId, Function.identity()));
        // 使用LinkedHashMap保持日期顺序
        Map<String, List<ActivitySessionDTO>> sessionsByDateMap = new LinkedHashMap<>();

        // 查询活动场次列表
        LambdaQueryWrapper<ActivitySession> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ActivitySession::getActivityId, activityId)
                    .eq(ActivitySession::getIsDeleted, 0)
                    .orderByAsc(ActivitySession::getSessionDate)
                    .orderByAsc(ActivitySession::getStartTime);
        List<ActivitySession> sessions =  activitySessionMapper.selectList(queryWrapper);


        sessions.forEach(session -> {
            ActivitySessionDTO sessionDTO = new ActivitySessionDTO();
            BeanUtils.copyProperties(session, sessionDTO);
            //场次名称
            String sessionName = session.getName();
            String language = LocaleContextHolder.getLocale().toString();
            if (ObjectUtil.equals("zh_TW", language)){
                sessionDTO.setName(SESSION_NAME_MAP.get( "zh_TW").get(sessionName));
            } else if (ObjectUtil.equals("en_US",language)){
                sessionDTO.setName(SESSION_NAME_MAP.get( "en_US").get(sessionName));
            }

            // 格式化时间
            if (session.getStartTime() != null && session.getEndTime() != null) {
                formatSessionTime(sessionDTO);
            }


            if (now.after(session.getEndTime())) {
                sessionDTO.setButtonStatus(0);
            } else if (now.after(session.getStartTime()) && now.before(session.getEndTime())) {
                UserActivityRecord userActivityRecord = userActivityRecordMap.get(session.getId());
                if (Objects.isNull(userActivityRecord)||userActivityRecord.getStatus().equals(0)){
                    sessionDTO.setButtonStatus(1); //进入游戏
                }else {
                    sessionDTO.setButtonStatus(2); // 维修完成
                }


            } else {
                // 未开始
                sessionDTO.setButtonStatus(3); // 即将开始
            }

            // 生成分组key
            String dateKey = "未知日期";
            if (session.getSessionDate() != null) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("M-d");
                dateKey = dateFormat.format(session.getSessionDate());
            }

            if (userActivityRecordVoucherMap.containsKey(session.getId())){
                sessionDTO.setIsShowUserRewardButton(true);
            }else {
                sessionDTO.setIsShowUserRewardButton(false);
            }

            // 分组到Map中
            sessionsByDateMap.computeIfAbsent(dateKey, k -> new ArrayList<>()).add(sessionDTO);
        });

        // 将Map转换为List<SessionsByDateDTO>
        List<SessionsByDateDTO> sessionsByDateList = sessionsByDateMap.entrySet().stream()
                .map(entry -> new SessionsByDateDTO(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());

        activityDTO.setSessionsByDate(sessionsByDateList);
        return activityDTO;
    }

    @Override
    public String getActivityRules(Long activityId) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null || activity.getIsDeleted() == 1) {
            throw AppException.ofInternal("活动不存在");
        }
        return activity.getRules();
    }


    /**
     * 格式化场次时间
     */
    private void formatSessionTime(ActivitySessionDTO session) {
        if (session.getStartTime() != null && session.getEndTime() != null) {
            // 格式化游戏时间，如：AM10:00-11:00 或 PM13:00-14:00
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
            String startTime = timeFormat.format(session.getStartTime());
            String endTime = timeFormat.format(session.getEndTime());

            // 判断上午还是下午
            Calendar cal = Calendar.getInstance();
            cal.setTime(session.getStartTime());
            boolean isAM = cal.get(Calendar.HOUR_OF_DAY) < 12;

            // 设置格式化后的游戏时间
            String formattedGameTime = (isAM ? "AM" : "PM") + startTime + "-" + endTime;
            session.setFormattedGameTime(formattedGameTime);
        }
    }




}
