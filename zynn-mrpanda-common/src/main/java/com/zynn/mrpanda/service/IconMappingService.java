package com.zynn.mrpanda.service;

import com.zynn.mrpanda.model.entity.IconMapping;

/**
 * @author caibq
 * @date 2025/7/2
 * @description:
 */
public interface IconMappingService {
    /**
     * 根据编码查询图标
     */
    IconMapping getByCode(Integer code);
}
