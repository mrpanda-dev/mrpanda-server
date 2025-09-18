package com.zynn.mrpanda.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zynn.mrpanda.common.result.PageResult;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.dto.MessageDTO;
import com.zynn.mrpanda.model.dto.UserMessageDTO;
import com.zynn.mrpanda.model.param.message.*;
import com.zynn.mrpanda.service.MessageService;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author dingpengkai
 * @since 2024-10-17
 */
@RestController
@RequestMapping("/message")
public class MessageController {

    @Autowired
    private MessageService messageService;

    /**
     * 新增消息（后台）
     */
    @PostMapping("/sys/create")
    public R<Long> create(@RequestBody MessageCreateParam param) {
        return R.ok(messageService.create(param));
    }

    /**
     * 发送消息（后台）
     */
    @PostMapping("/sys/send")
    public R<Boolean> send(@Validated @RequestBody SendMessageParam param) {
        MessageSendParam sendParam = new MessageSendParam();
        sendParam.setMessageId(param.getMessageId());
        sendParam.setUserIds(param.getUserIds());
        return R.ok(messageService.send(sendParam));
    }

    /**
     * 修改消息（后台）
     */
    @PostMapping("/sys/update")
    public R<Boolean> update(@Validated @RequestBody MessageUpdateParam param) {
        return R.ok(messageService.update(param));
    }

    /**
     * 删除消息（后台）
     */
    @PostMapping("/sys/delete")
    public R<Boolean> delete(@Validated @RequestBody DelMessageParam param) {
        return R.ok(messageService.delete(param));
    }

    /**
     * 消息列表 - 分页（后台）
     *
     * @param param
     * @return
     */
    @PostMapping("/list-page")
    public R<PageResult<MessageDTO>> listPage(@Validated @RequestBody MessageListPageParam param) {
        Page<MessageDTO> page = messageService.listPage(param);
        if (ObjectUtils.isEmpty(page) || CollUtil.isEmpty(page.getRecords())) {
            return R.ok(PageResult.of(0, null));
        }
        return R.ok(PageResult.of(page.getTotal(), page.getRecords()));
    }

    /**
     * 删除用户消息记录
     */
    @PostMapping("/delete-user-message")
    public R<Boolean> deleteUserMessage(@Validated @RequestBody DelUserMessageParam param) {
        return R.ok(messageService.deleteUserMessage(param, StpUtil.getLoginIdAsLong()));
    }

    /**
     * 标记读状态
     */
    @PostMapping("/read")
    public R<Boolean> read(@Validated @RequestBody ReadUserMessageParam param) {
        return R.ok(messageService.read(param, StpUtil.getLoginIdAsLong()));
    }

    /**
     * 用户消息列表 - 分页
     */
    @PostMapping("/um-list")
    public R<PageResult<UserMessageDTO>> umList(@Validated @RequestBody UmListPageParam param) {
        Page<UserMessageDTO> page = messageService.umList(param, StpUtil.getLoginIdAsLong());
        if (ObjectUtils.isEmpty(page) || CollUtil.isEmpty(page.getRecords())) {
            return R.ok(PageResult.of(0, null));
        }
        return R.ok(PageResult.of(page.getTotal(), page.getRecords()));
    }

}
