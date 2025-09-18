package com.zynn.mrpanda.api.service;

import com.zynn.mrpanda.BaseTest;
import com.zynn.mrpanda.dao.mapper.IconMappingMapper;
import com.zynn.mrpanda.model.entity.IconMapping;
import com.zynn.mrpanda.model.entity.Order;
import com.zynn.mrpanda.service.IconMappingService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import javax.annotation.Resource;

/**
 * @author caibq
 * @date 2025/7/2
 * @description:
 */
@Slf4j
public class TaskTest extends BaseTest {

    @Resource
    private IconMappingService iconMappingService;

    @Test
    public void testOrderCheck() {

        IconMapping iconMapping = iconMappingService.getByCode(1);
        System.out.println(iconMapping);

    }

}
