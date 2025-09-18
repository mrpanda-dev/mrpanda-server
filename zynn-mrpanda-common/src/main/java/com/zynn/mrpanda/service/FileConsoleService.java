package com.zynn.mrpanda.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.entity.FileConsole;

import java.util.function.Function;

/**
 * 文件中控表 服务类
 *
 * @author dingpengkai
 * @since 2024-06-11
 */
public interface FileConsoleService extends IService<FileConsole> {


    /**
     * 根据文件 ID 获取文件表名
     *
     * @param fileId
     * @return
     */
    String getFileTableName(Long fileId);

    /**
     * 动态表名运行接口
     * @param fileId 文件id
     * @param function 函数
     * @param <R>
     */
    <R> R wrapFileTable(Long fileId, Function<Long, R> function);
}
