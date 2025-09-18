package com.zynn.mrpanda.service;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.dto.MessageDTO;
import com.zynn.mrpanda.model.dto.UserMessageDTO;
import com.zynn.mrpanda.model.entity.Message;
import com.zynn.mrpanda.model.param.message.*;

/**
 * 消息 服务类
 *
 * @author dingpengkai
 * @since 2024-10-17
 */
public interface MessageService extends IService<Message> {

    Long create(MessageCreateParam param);

    Boolean send(MessageSendParam param);

    Boolean update(MessageUpdateParam param);

    Boolean delete(DelMessageParam param);

    Page<UserMessageDTO> umList(UmListPageParam param, Long userId);

    Boolean deleteUserMessage(DelUserMessageParam param, Long userId);

    Boolean read(ReadUserMessageParam param, Long userId);

    Page<MessageDTO> listPage(MessageListPageParam param);
}
