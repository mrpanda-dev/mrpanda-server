package com.zynn.mrpanda.dao.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.entity.File;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文件表 Mapper 接口
 *
 * @author dingpengkai
 * @since 2024-06-13
 */
@ConditionalOnExpression(
        "#{@environment.getProperty('biz.segment').contains('file')}"
)
public interface FileMapper extends BaseMapper<File> {

    List<File> getDelFiles(String tableName, LocalDateTime time);

    void deleteFile(String tableName, Long id);

    List<Long> selectTargetCacheFileIds(String fileTableName);

    File selectFile(Long fileId, String tableName);
}
