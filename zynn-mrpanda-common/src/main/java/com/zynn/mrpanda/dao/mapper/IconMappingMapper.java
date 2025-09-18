package com.zynn.mrpanda.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.entity.IconMapping;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.cache.annotation.Cacheable;

/**
 * @author caibq
 * @date 2025/7/2
 * @description:
 */

@Mapper
public interface IconMappingMapper extends BaseMapper<IconMapping> {
    /**
     * 根据编码查询图标
     * @param code 图标编码
     * @return 图标信息
     */
    IconMapping selectByCode(Integer code);
}