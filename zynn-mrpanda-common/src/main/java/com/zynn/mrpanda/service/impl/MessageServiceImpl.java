package com.zynn.mrpanda.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.util.ParamCheckUtil;
import com.zynn.mrpanda.dao.mapper.MessageMapper;
import com.zynn.mrpanda.dao.mapper.UserMessageMapper;
import com.zynn.mrpanda.model.dto.MessageDTO;
import com.zynn.mrpanda.model.dto.UserMessageDTO;
import com.zynn.mrpanda.model.entity.Message;
import com.zynn.mrpanda.model.entity.UserMessage;
import com.zynn.mrpanda.model.param.message.*;
import com.zynn.mrpanda.service.MessageService;
import com.zynn.mrpanda.service.UserMessageService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * 消息 服务实现类
 *
 * @author dingpengkai
 * @since 2024-10-17
 */
@Slf4j
@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    @Autowired
    private MessageMapper messageMapper;
    @Autowired
    private UserMessageService userMessageService;
    @Autowired
    private UserMessageMapper userMessageMapper;

    @Override
    public Long create(MessageCreateParam param) {
        ParamCheckUtil.check(param);
        Message message = new Message();
        message.setType(param.getType());
        message.setTypeName(param.getTypeName());
        message.setTitle(param.getTitle());
        message.setContent(param.getContent());
        message.setCreateTime(LocalDateTime.now());
        save(message);
        return message.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean send(MessageSendParam param) {
        Long messageId = param.getMessageId();
        if (ObjectUtils.isEmpty(messageId)) {
            MessageCreateParam cparam = new MessageCreateParam(param.getType(), param.getTypeName(), param.getTitle(),
                    param.getContent());
            messageId = create(cparam);
        } else {
            Message message = getById(messageId);
            if (ObjectUtils.isEmpty(message)) {
                throw AppException.ofInternal("消息 {} 不存在", messageId);
            }
        }
        Set<Long> userIds = param.getUserIds();
        for (Long userId : userIds) {
            UserMessage um = new UserMessage();
            um.setIsRead(0);
            um.setUserId(userId);
            um.setMessageId(messageId);
            userMessageService.save(um);
        }
        log.info("消息 {} 发送成功, 接收用户:{}", messageId, userIds);
        return true;
    }

    @Override
    public Boolean update(MessageUpdateParam param) {
        Message message = new Message();
        BeanUtils.copyProperties(param, message);
        updateById(message);
        return Boolean.TRUE;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean delete(DelMessageParam param) {
        for (Long id : param.getIds()) {
            userMessageService.lambdaUpdate().eq(UserMessage::getMessageId, id).remove();
            log.info("删除消息 {} 发送记录完成", id);

            removeById(id);
            log.info("删除消息 {} 完成", id);
        }
        return Boolean.TRUE;
    }

    @Override
    public Boolean deleteUserMessage(DelUserMessageParam param, Long userId) {
        Set<Long> ids = param.getIds();
        Assert.notEmpty(ids, "用户消息记录ID不能为空");
        Assert.notNull(userId, "用户id不能为空");
        LambdaUpdateWrapper<UserMessage> wrapper = Wrappers.lambdaUpdate(UserMessage.class);
        wrapper.eq(UserMessage::getUserId, userId);
        if (ids.size() == 1 && ids.iterator().next() == -1L) {
            //消息id只传 -1 时，删除全部
        } else {
            wrapper.in(UserMessage::getId, ids);
        }
        userMessageService.remove(wrapper);
        return Boolean.TRUE;
    }

    @Override
    public Boolean read(ReadUserMessageParam param, Long userId) {
        Set<Long> ids = param.getIds();
        Integer read = param.getIsRead();
        Assert.notEmpty(ids, "用户消息记录ID不能为空");
        Assert.notNull(userId, "用户id不能为空");
        Assert.notNull(read, "读状态不能为空");
        LambdaUpdateWrapper<UserMessage> wrapper = Wrappers.lambdaUpdate(UserMessage.class);
        wrapper.set(UserMessage::getIsRead, read);
        if (read == 1) {
            wrapper.set(UserMessage::getReadTime, LocalDateTime.now());
        }
        wrapper.eq(UserMessage::getUserId, userId);
        wrapper.ne(UserMessage::getIsRead, read);
        if (ids.size() == 1 && ids.iterator().next() == -1L) {
            //消息id只传 -1 时，修改全部
        } else {
            wrapper.in(UserMessage::getId, ids);
        }
        userMessageService.update(wrapper);
        return Boolean.TRUE;
    }

    @Override
    public Page<MessageDTO> listPage(MessageListPageParam param) {
        Page<Message> page = new Page<>(param.getPageNum(), param.getPageSize());
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(param.getTitle())) {
            wrapper.like(Message::getTitle, param.getTitle());
        }
        if (StringUtils.isNotBlank(param.getType())) {
            wrapper.eq(Message::getType, param.getType());
        }
        wrapper.orderByDesc(Message::getCreateTime);
        page(page, wrapper);
        if (CollUtil.isEmpty(page.getRecords())) {
            return null;
        }
        List<MessageDTO> dtos = BeanUtil.copyToList(page.getRecords(), MessageDTO.class);
        Page<MessageDTO> result = new Page<>();
        result.setRecords(dtos);
        result.setTotal(page.getTotal());
        return result;
    }

    @Override
    public Page<UserMessageDTO> umList(UmListPageParam param, Long userId) {
        Page<UserMessageDTO> page = new Page<>(param.getPageNum(), param.getPageSize());
        return userMessageMapper.umList(page, param, userId);
    }


}
