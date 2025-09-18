package com.zynn.mrpanda.common.handler;

import com.zynn.mrpanda.common.util.SpringContextHolder;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import com.zynn.mrpanda.service.FileService;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.*;

/**
 * @author caibq
 * @date 2025/6/13
 * @description: id查询文件信息
 */

public class SimpleFileTypeHandler extends BaseTypeHandler<SimpleFileDTO> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, SimpleFileDTO parameter, JdbcType jdbcType) throws SQLException {
        // 不做写入处理
        ps.setNull(i, Types.BIGINT);
    }

    @Override
    public SimpleFileDTO getNullableResult(ResultSet rs, String columnName) throws SQLException {
        Long fileId = rs.getLong(columnName);
        if (rs.wasNull()) {
            return null;
        }
        return getSimpleFileDTO(fileId);
    }

    @Override
    public SimpleFileDTO getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        Long fileId = rs.getLong(columnIndex);
        if (rs.wasNull()) {
            return null;
        }
        return getSimpleFileDTO(fileId);
    }

    @Override
    public SimpleFileDTO getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        Long fileId = cs.getLong(columnIndex);
        if (cs.wasNull()) {
            return null;
        }
        return getSimpleFileDTO(fileId);
    }

    private SimpleFileDTO getSimpleFileDTO(Long fileId) {
        if (fileId == null || fileId == 0) {
            return null;
        }
        FileService fileService = SpringContextHolder.getBean(FileService.class);
        return fileService.getSimpleFile(fileId);
    }
}