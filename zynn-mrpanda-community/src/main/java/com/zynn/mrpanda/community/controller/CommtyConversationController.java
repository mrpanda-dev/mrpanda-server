package com.zynn.mrpanda.community.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.param.CommtyConversationParam;
import com.zynn.mrpanda.model.vo.CommtyConversationVO;
import com.zynn.mrpanda.service.CommtyConversationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 会话相关接口
 * @author xingweilei
 * @since 2025-06-23
 */
@RestController
@RequestMapping("/conversation")
public class CommtyConversationController {

    @Autowired
    private CommtyConversationService commtyConversationService;

    /**
     * 根据用户名查询用户好友、群信息
     */
    @PostMapping("/search")
    public R<CommtyConversationVO> searchByCondition(@RequestBody CommtyConversationParam param) {
        if (ObjectUtil.isNull(param) || (CollUtil.isEmpty(param.getUserIds()) && CollUtil.isEmpty(param.getGroupIds()))) {
            return R.ok(null);
        }
        return R.ok(commtyConversationService.searchByCondition(param));
    }





}
