package com.zynn.mrpanda.service.impl;

import com.zynn.mrpanda.dao.mapper.IconMappingMapper;
import com.zynn.mrpanda.model.entity.IconMapping;
import com.zynn.mrpanda.service.IconMappingService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * @author caibq
 * @date 2025/7/2
 * @description:
 */
@Service
@RequiredArgsConstructor
public class IconMappingServiceImpl implements IconMappingService {

    private final IconMappingMapper iconMappingMapper;

    @Override
    @Cacheable(cacheNames = "zynn-mrpanda:file:icon",
            key = "#code")
    public IconMapping getByCode(Integer code) {
        return iconMappingMapper.selectByCode(code);
    }

}
