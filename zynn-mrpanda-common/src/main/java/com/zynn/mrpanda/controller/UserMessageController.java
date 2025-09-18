package com.zynn.mrpanda.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zynn.mrpanda.common.result.PageResult;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.dto.UserMessageDTO;
import com.zynn.mrpanda.model.param.usermessage.UserMessageListPageParam;
import com.zynn.mrpanda.model.param.usermessage.UserMessageListParam;
import com.zynn.mrpanda.model.param.usermessage.UserMessageSaveParam;
import com.zynn.mrpanda.model.param.usermessage.UserMessageUpdateParam;
import com.zynn.mrpanda.model.vo.UserMessageVO;
import com.zynn.mrpanda.service.UserMessageService;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author dingpengkai
 * @since 2024-10-17
 */
@RestController
@RequestMapping("/user-message")
public class UserMessageController {

    @Autowired
    private UserMessageService userMessageService;

    /**
     * 新增用户消息记录表信息
     */
    @PostMapping("/save")
    public R<Boolean> save(@Validated @RequestBody UserMessageSaveParam param) {
        return R.ok(userMessageService.save(param));
    }

    /**
     * 修改用户消息记录表信息
     */
    @PostMapping("/update")
    public R<Boolean> update(@Validated @RequestBody UserMessageUpdateParam param) {
        return R.ok(userMessageService.update(param));
    }

    /**
     * 删除用户消息记录表信息
     */
    @PostMapping("/delete")
    public R<Boolean> delete(Long id) {
        return R.ok(userMessageService.delete(id));
    }

    /**
     * 分页查询用户消息记录表信息
     */
    @PostMapping("/list-page")
    public R<PageResult<UserMessageVO>> listPage(@Validated @RequestBody UserMessageListPageParam param) {
        Page<UserMessageDTO> page = userMessageService.listPage(param);
        if (ObjectUtils.isEmpty(page) || CollUtil.isEmpty(page.getRecords())) {
            return R.ok(PageResult.of(0, null));
        }
        List<UserMessageVO> vos = BeanUtil.copyToList(page.getRecords(), UserMessageVO.class);
        return R.ok(PageResult.of(page.getTotal(), vos));
    }

    /**
     * 查询用户消息记录表信息
     */
    @PostMapping("/list")
    public R<List<UserMessageVO>> list(@Validated @RequestBody UserMessageListParam param) {
        List<UserMessageDTO> dtos = userMessageService.list(param);
        if (CollUtil.isEmpty(dtos)) {
            return R.ok(null);
        }
        List<UserMessageVO> vos = BeanUtil.copyToList(dtos, UserMessageVO.class);
        return R.ok(vos);
    }

}
