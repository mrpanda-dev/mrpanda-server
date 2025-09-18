package com.zynn.mrpanda.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.map.MapUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.IConsts;
import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.util.ThreadLocalDataHelper;
import com.zynn.mrpanda.dao.mapper.FileConsoleMapper;
import com.zynn.mrpanda.model.entity.FileConsole;
import com.zynn.mrpanda.service.FileConsoleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.DependsOn;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * 文件中控表 服务实现类
 *
 * @author dingpengkai
 * @since 2024-06-11
 */
@ConditionalOnExpression(
        "#{@environment.getProperty('biz.segment').contains('file')}"
)
@DependsOn("redisConsts")
@Slf4j
@Service
public class FileConsoleServiceImpl extends ServiceImpl<FileConsoleMapper, FileConsole> implements FileConsoleService {

    @Autowired
    private FileConsoleMapper fileConsoleMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @PostConstruct
    public void init() {
        String key = RedisConsts.FileEnum.file_console.getKey();
        List<FileConsole> list = lambdaQuery().orderByAsc(FileConsole::getUpperLimit).list();
        if (CollUtil.isNotEmpty(list)) {
            //将 zynn_file_console 表数据缓存进redis
            for (FileConsole fc : list) {
                redisTemplate.opsForZSet().addIfAbsent(key, fc.getFileTableName(), fc.getUpperLimit());
            }
            log.info("[PostConstruct] 初始化 file_console 数据到 redis: {}",
                    redisTemplate.opsForZSet().rangeWithScores(key, 0,
                            -1));
        }
    }

    /**
     * 根据文件 ID 获取文件表名
     *
     * @param fileId
     * @return
     */
    @Override
    public String getFileTableName(Long fileId) {
        Assert.isTrue(fileId > 0, "文件ID不能小于0");
        Set<ZSetOperations.TypedTuple<Object>> tuples =
                redisTemplate.opsForZSet().rangeByScoreWithScores(RedisConsts.FileEnum.file_console.getKey(), fileId,
                        Double.MAX_VALUE);
        //先从redis中动态获取文件表，如果为空则从数据库中获取
        if (CollUtil.isNotEmpty(tuples)) {
            //基于分值排序获取文件 id 对应的文件表名
            ZSetOperations.TypedTuple<Object> tuple =
                    tuples.stream().min(Comparable::compareTo).orElseThrow(() -> AppException.ofInternal("未找到可用文件表"));
            return (String) tuple.getValue();
        } else {
            List<FileConsole> list =
                    lambdaQuery().select(FileConsole::getFileTableName)
                            .ge(FileConsole::getUpperLimit, fileId)
                            .le(FileConsole::getLowerLimit, fileId)
                            .list();
            if (CollectionUtils.isEmpty(list)) {
                throw AppException.ofInternal("未找到可用文件表");
            }
            if (list.size() > 1) {
                throw AppException.ofInternal("存在多个可选文件表，请联系管理员");
            }
            return list.get(0).getFileTableName();
        }
    }

    /**
     * 动态表名运行接口
     *
     * @param fileId   文件id
     * @param function 函数
     */
    @Override
    public <R> R wrapFileTable(Long fileId, Function<Long, R> function) {
        try {
            Map<String, Object> dataMap = ThreadLocalDataHelper.getDataMap();
            if (dataMap == null) {
                ThreadLocalDataHelper.setDataMap(MapUtil.of(IConsts.FILE_TABLE_NAME_KEY, getFileTableName(fileId)));
            } else {
                dataMap.put(IConsts.FILE_TABLE_NAME_KEY, getFileTableName(fileId));
            }
            return function.apply(fileId);
        } finally {
            ThreadLocalDataHelper.clear(IConsts.FILE_TABLE_NAME_KEY);
            if (CollectionUtils.isEmpty(ThreadLocalDataHelper.getDataMap())) {
                ThreadLocalDataHelper.clear();
            }
        }
    }
}
