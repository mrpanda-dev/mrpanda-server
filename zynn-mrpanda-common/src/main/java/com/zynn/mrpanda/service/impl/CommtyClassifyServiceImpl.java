package com.zynn.mrpanda.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zynn.mrpanda.common.I18NLocaleResolver;
import com.zynn.mrpanda.common.config.I18nConfiguration;
import com.zynn.mrpanda.common.consts.CommtyConsts;
import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.util.CacheUtil;
import com.zynn.mrpanda.common.util.MessageUtil;
import com.zynn.mrpanda.common.util.RedisUtils;
import com.zynn.mrpanda.common.util.RongCloudUtil;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import com.zynn.mrpanda.model.entity.ActivitySession;
import com.zynn.mrpanda.model.entity.CommtyClassify;
import com.zynn.mrpanda.dao.mapper.CommtyClassifyMapper;
import com.zynn.mrpanda.service.CommtyClassifyService;
import com.zynn.mrpanda.model.dto.CommtyClassifyDTO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.service.FileService;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.LocaleResolver;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 社区聊天—群分类表 服务实现类
 *
 * @author xingweilei
 * @since 2025-06-23
 */
@Service
public class CommtyClassifyServiceImpl extends ServiceImpl<CommtyClassifyMapper, CommtyClassify> implements CommtyClassifyService {

    @Autowired
    private CommtyClassifyMapper commtyClassifyMapper;
    @Resource
    private FileService fileService;
    @Resource
    private RongCloudUtil rongCloudUtil;
    @Resource
    private CacheUtil cacheUtil;
    @Resource
    private I18NLocaleResolver localeResolver;


    @Override
    public List<CommtyClassifyDTO> classifyList(boolean hasOfficial) {
        String language = LocaleContextHolder.getLocale().toString();
        String cacheKey = RedisConsts.CommunityEnum.GROUP_CLASSIFY_KEY.getKey() + language+":"+hasOfficial;
        List<CommtyClassifyDTO> dtoList = cacheUtil.getCachedList(cacheKey, CommtyClassifyDTO.class, () -> {
            LambdaQueryWrapper<CommtyClassify> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(CommtyClassify::getIsDelete, false)
                    .orderByAsc(CommtyClassify::getOrderNum);
            if (!hasOfficial) {
                wrapper.ne(CommtyClassify::getType, 0);
            }
            List<CommtyClassify> classifyList = list(wrapper);
            List<CommtyClassifyDTO> dtos = BeanUtil.copyToList(classifyList, CommtyClassifyDTO.class);
            dtos.forEach(d -> {
                // 国际化替换文案
                if (!MessageUtil.isDefaultLanguage()) {
                    d.setName(MessageUtil.getMessage(String.join("", CommtyConsts.COMMTY_GROUP_TYPE_PREFIX, d.getType().toString())));
                    d.setTips(MessageUtil.getMessage(String.join("", CommtyConsts.COMMTY_GROUP_TIPS_PREFIX, d.getType().toString())));
                }
                if (ObjectUtil.isNotEmpty(d.getDefaultFileUrl())) {
                    d.setDefaultFileUrl(String.join("/",rongCloudUtil.getAccessPoint(),d.getDefaultFileUrl()));
                }
                if (ObjectUtil.isNotEmpty(d.getSelectFileUrl())) {
                    d.setSelectFileUrl(String.join("/",rongCloudUtil.getAccessPoint(),d.getSelectFileUrl()));
                }
                if (ObjectUtil.isNotEmpty(d.getRoundFileUrl())) {
                    d.setRoundFileUrl(String.join("/",rongCloudUtil.getAccessPoint(),d.getRoundFileUrl()));
                }
                if (ObjectUtil.isNotEmpty(d.getChatFileUrl())) {
                    d.setChatFileUrl(String.join("/",rongCloudUtil.getAccessPoint(),d.getChatFileUrl()));
                }
            });
            return dtos;
        }, 72);

        return dtoList;
    }

    @Override
    public CommtyClassifyDTO getOneByGroupType(Integer groupType) {
        CommtyClassify classify = lambdaQuery().eq(CommtyClassify::getType, groupType).one();
        CommtyClassifyDTO dto = BeanUtil.copyProperties(classify, CommtyClassifyDTO.class);
        if (classify != null) {
            if (ObjectUtil.isNotEmpty(dto.getDefaultFileUrl())) {
                dto.setDefaultFileUrl(String.join("/",rongCloudUtil.getAccessPoint(),dto.getDefaultFileUrl()));
            }
            if (ObjectUtil.isNotEmpty(dto.getSelectFileUrl())) {
                dto.setSelectFileUrl(String.join("/",rongCloudUtil.getAccessPoint(),dto.getSelectFileUrl()));
            }
            if (ObjectUtil.isNotEmpty(dto.getRoundFileUrl())) {
                dto.setRoundFileUrl(String.join("/",rongCloudUtil.getAccessPoint(),dto.getRoundFileUrl()));
            }
            if (ObjectUtil.isNotEmpty(dto.getChatFileUrl())) {
                dto.setChatFileUrl(String.join("/",rongCloudUtil.getAccessPoint(),dto.getChatFileUrl()));
            }
        }
        return dto;
    }
}
