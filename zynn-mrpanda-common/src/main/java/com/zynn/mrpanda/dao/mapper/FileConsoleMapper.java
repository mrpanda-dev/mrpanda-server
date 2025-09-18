package com.zynn.mrpanda.dao.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.entity.FileConsole;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;

/**
 * 文件中控表 Mapper 接口
 *
 * @author dingpengkai
 * @since 2024-06-11
 */
@ConditionalOnExpression(
        "#{@environment.getProperty('biz.segment').contains('file')}"
)
public interface FileConsoleMapper extends BaseMapper<FileConsole> {

}
