package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.dao.mapper.BannerMapper;
import com.zynn.mrpanda.service.BannerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.zynn.mrpanda.model.entity.Banner;
/**
 * Banner服务实现类
 */
@Slf4j
@Service
public class BannerServiceImpl extends ServiceImpl<BannerMapper, Banner> implements BannerService {
}
