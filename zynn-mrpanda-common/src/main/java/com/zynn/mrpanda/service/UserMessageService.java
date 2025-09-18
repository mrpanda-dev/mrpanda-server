package com.zynn.mrpanda.service;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.dto.UserMessageDTO;
import com.zynn.mrpanda.model.entity.UserMessage;
import com.zynn.mrpanda.model.param.usermessage.UserMessageListPageParam;
import com.zynn.mrpanda.model.param.usermessage.UserMessageListParam;
import com.zynn.mrpanda.model.param.usermessage.UserMessageSaveParam;
import com.zynn.mrpanda.model.param.usermessage.UserMessageUpdateParam;

import java.util.List;

/**
 * 用户消息记录表 服务类
 *
 * @author dingpengkai
 * @since 2024-10-17
 */
public interface UserMessageService extends IService<UserMessage> {

    Boolean save(UserMessageSaveParam param);

    Boolean update(UserMessageUpdateParam param);

    Boolean delete(Long id);

    Page<UserMessageDTO> listPage(UserMessageListPageParam param);

    List<UserMessageDTO> list(UserMessageListParam param);
}
