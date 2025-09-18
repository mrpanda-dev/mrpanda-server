package com.zynn.mrpanda.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.dao.mapper.UserMessageMapper;
import com.zynn.mrpanda.model.dto.UserMessageDTO;
import com.zynn.mrpanda.model.entity.UserMessage;
import com.zynn.mrpanda.model.param.usermessage.UserMessageListPageParam;
import com.zynn.mrpanda.model.param.usermessage.UserMessageListParam;
import com.zynn.mrpanda.model.param.usermessage.UserMessageSaveParam;
import com.zynn.mrpanda.model.param.usermessage.UserMessageUpdateParam;
import com.zynn.mrpanda.service.UserMessageService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户消息记录表 服务实现类
 *
 * @author dingpengkai
 * @since 2024-10-17
 */
@Service
public class UserMessageServiceImpl extends ServiceImpl<UserMessageMapper, UserMessage> implements UserMessageService {

    @Autowired
    private UserMessageMapper userMessageMapper;

    @Override
    public Boolean save(UserMessageSaveParam param) {
        UserMessage userMessage = new UserMessage();
        BeanUtils.copyProperties(param, userMessage);
        return save(userMessage);
    }

    @Override
    public Boolean update(UserMessageUpdateParam param) {
        UserMessage userMessage = new UserMessage();
        BeanUtils.copyProperties(param, userMessage);
        updateById(userMessage);
        return Boolean.TRUE;
    }

    @Override
    public Boolean delete(Long id) {
        return removeById(id);
    }

    @Override
    public Page<UserMessageDTO> listPage(UserMessageListPageParam param) {
        Page<UserMessage> page = new Page<>(param.getPageNum(), param.getPageSize());
        LambdaQueryWrapper<UserMessage> wrapper = new LambdaQueryWrapper<>();
        //TODO 根据业务组装查询和排序条件
        page(page, wrapper);
        if (CollUtil.isEmpty(page.getRecords())) {
            return null;
        }
        List<UserMessageDTO> dtos = BeanUtil.copyToList(page.getRecords(), UserMessageDTO.class);

        Page<UserMessageDTO> result = new Page<>();
        result.setRecords(dtos);
        result.setTotal(page.getTotal());
        return result;
    }

    @Override
    public List<UserMessageDTO> list(UserMessageListParam param) {
        LambdaQueryWrapper<UserMessage> wrapper = new LambdaQueryWrapper<>();
        //TODO 根据业务组装查询和排序条件
        List<UserMessage> list = list(wrapper);
        List<UserMessageDTO> dtos = BeanUtil.copyToList(list, UserMessageDTO.class);
        return dtos;
    }
}
