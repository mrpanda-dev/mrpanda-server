package com.zynn.mrpanda.community.controller;

import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.param.commtyfriendship.CommtyFriendshipUpdateParam;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import com.zynn.mrpanda.service.CommtyFriendshipService;
import com.zynn.mrpanda.model.dto.CommtyFriendshipDTO;
import com.zynn.mrpanda.model.vo.CommtyFriendshipVO;
import cn.hutool.core.bean.BeanUtil;

import java.util.List;

import cn.hutool.core.collection.CollUtil;

/**
 * 好友相关接口
 * @author xingweilei
 * @since 2025-06-23
 */
@RestController
@RequestMapping("/friendship")
public class CommtyFriendshipController {

    @Autowired
    private CommtyFriendshipService commtyFriendshipService;


    /**
     * 修改社区聊天-好友关系表信息
     */
    @PostMapping("/update")
    public R<Boolean> update(@Validated @RequestBody CommtyFriendshipUpdateParam param) {
        return R.ok(commtyFriendshipService.update(param));
    }

    /**
     * 删除社区聊天-好友关系表信息
     */
    @DeleteMapping("/delete/{accountId}")
    public R<String> delete(@PathVariable(value = "accountId") Long accountId) {
        return R.ok(commtyFriendshipService.delete(accountId));
    }

    /**
     * 查询指定用户与当前用户是否是好友关系
     */
    @GetMapping("/friend/{targetId}")
    public R<Boolean> queryIsFriend(@PathVariable(value = "targetId") Long targetId) {
        return R.ok(commtyFriendshipService.queryIsFriend(targetId));
    }

    /**
     * 查询社区聊天-好友关系表信息
     */
    @GetMapping("/list")
    public R<List<CommtyFriendshipVO>> queryList() {
        List<CommtyFriendshipDTO> dtos = commtyFriendshipService.queryList();
        if (CollUtil.isEmpty(dtos)) {
            return R.ok(null);
        }
        List<CommtyFriendshipVO> vos = BeanUtil.copyToList(dtos, CommtyFriendshipVO.class);
        return R.ok(vos);
    }

}
