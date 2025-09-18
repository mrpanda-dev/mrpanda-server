package com.zynn.mrpanda.admin.controller;

import cn.hutool.core.bean.BeanUtil;
import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.dao.mapper.ActivitySessionMapper;
import com.zynn.mrpanda.model.entity.ActivityArea;
import com.zynn.mrpanda.model.entity.ActivitySession;
import com.zynn.mrpanda.model.param.AddGameSessionParam;
import com.zynn.mrpanda.model.vo.activity.ActivityAreaVO;
import com.zynn.mrpanda.service.ActivityAreaService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 活动区域控制器
 */
@RestController
@RequestMapping("/activity/area")
public class ActivityAreaController {

    @Resource
    private ActivityAreaService activityAreaService;

    @Resource
    private ActivitySessionMapper activitySessionMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 创建活动区域
     * @param activityId 活动ID
     * @param sessionId 场次ID
     * @param areas 区域列表
     * @return 创建的区域列表
     */
    @PostMapping("/create")
    public R<List<ActivityAreaVO>> createActivityAreas(
            @RequestParam Long activityId,
            @RequestParam Long sessionId,
            @RequestBody List<ActivityArea> areas) {
        List<ActivityArea> createdAreas = activityAreaService.createActivityAreas(activityId, sessionId, areas);
        return R.ok(BeanUtil.copyToList(createdAreas, ActivityAreaVO.class));
    }

    /**
     * 设置游戏的预置数据    有权限才能调接口
     * @param sessionId 场次ID
     * @return 设置了时间的区域列表
     */
    @PostMapping("/setup-times")
    public R setupAreaTimes(@RequestParam Long sessionId) {
        return R.ok(activityAreaService.setupAreaTimes(sessionId));
    }

    /**
     * 批量增加游戏数据接口
     */
    @PostMapping("/batch-add")
    public R batchAddActivityAreas(@RequestParam String sessionIds) {
        try {
            String[] split = sessionIds.split("-");
            if (split.length != 2) {
                return R.error("参数格式错误，应为：起始ID-结束ID");
            }

            int startId = Integer.parseInt(split[0]);
            int endId = Integer.parseInt(split[1]);

            if (startId > endId) {
                return R.error("起始ID不能大于结束ID");
            }

            // 批量处理
            List<String> results = new ArrayList<>();
            int successCount = 0;

            for (int i = startId; i <= endId; i++) { // 正确的循环，不要额外的i++
                try {
                    Object result = activityAreaService.setupAreaTimes(Long.valueOf(i)); // 使用循环变量i
                    results.add("ID:" + i + " 处理成功");
                    successCount++;
                } catch (Exception e) {
                    results.add("ID:" + i + " 处理失败: " + e.getMessage());
                }
            }

            return R.ok("批量处理完成===,"+results);

        } catch (NumberFormatException e) {
            return R.error("ID格式错误，请输入数字");
        } catch (Exception e) {
            return R.error("处理失败：" + e.getMessage());
        }
    }


    /**
     * 添加游戏场次接口  并初始化游戏数据
     */
    @PostMapping("/add")
    public R addActivitySession(@RequestBody AddGameSessionParam param) throws Exception {

        // 解析日期
        Date sessionDate = new SimpleDateFormat("yyyy-MM-dd").parse(param.getSessionDate());

        // 计算当前时间最近10分钟整数时间
        Calendar now = Calendar.getInstance();
        now.set(Calendar.MINUTE, (now.get(Calendar.MINUTE) / 10) * 10);
        now.set(Calendar.SECOND, 0);
        now.set(Calendar.MILLISECOND, 0);

        // 设置当天17点的截止时间
        Calendar endLimit = Calendar.getInstance();
        endLimit.setTime(sessionDate);
        endLimit.set(Calendar.HOUR_OF_DAY, 19);
        endLimit.set(Calendar.MINUTE, 0);
        endLimit.set(Calendar.SECOND, 0);
        endLimit.set(Calendar.MILLISECOND, 0);

        // 获取默认活动ID
        Long defaultActivityId = 1L;

        List<Long> sessionIds = new ArrayList<>();
        int sortOrder = 1;

        // 循环创建场次直到17点
        while (now.getTime().before(endLimit.getTime())) {
            Date startTime = now.getTime();
            now.add(Calendar.MINUTE, param.getSessionTime());
            Date endTime = now.getTime();

            // 如果结束时间超过17点，则不创建这个场次
            if (endTime.after(endLimit.getTime())) {
                break;
            }

            // 创建场次
            ActivitySession session = new ActivitySession();
            session.setActivityId(defaultActivityId);
            session.setSessionDate(sessionDate);
            session.setStartTime(startTime);
            session.setEndTime(endTime);
            session.setStatus(0);
            session.setSort(sortOrder++);
            session.setName(param.getSessionDate() + "_" +
                    new SimpleDateFormat("HH:mm").format(startTime) + "-" +
                    new SimpleDateFormat("HH:mm").format(endTime));
            session.setCreateTime(new Date());
            session.setUpdateTime(new Date());
            session.setIsDeleted(0);

            // 保存场次
            activitySessionMapper.insert(session);

            // 初始化游戏数据
            activityAreaService.setupAreaTimes(session.getId());

            sessionIds.add(session.getId());
        }
        /**
         * 清空redis缓存
         */
        String key = RedisConsts.ActivityEnum.ACTIVITY_KEY.getKey() + 1;
        stringRedisTemplate.delete(key);

        return R.ok("成功创建" + sessionIds.size() + "个场次，场次IDs: " + sessionIds);


    }



} 