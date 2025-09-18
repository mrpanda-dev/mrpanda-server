package com.zynn.mrpanda.community.controller;

import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.param.commtygroupmembers.CommtyGroupMembersDeleteParam;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import com.zynn.mrpanda.service.CommtyGroupMembersService;
import com.zynn.mrpanda.model.param.commtygroupmembers.CommtyGroupMembersSaveParam;
import com.zynn.mrpanda.model.param.commtygroupmembers.CommtyGroupMembersUpdateParam;
import com.zynn.mrpanda.model.dto.CommtyGroupMembersDTO;
import com.zynn.mrpanda.model.vo.CommtyGroupMembersVO;
import cn.hutool.core.bean.BeanUtil;
import java.util.List;
import cn.hutool.core.collection.CollUtil;

/**
 * @author xingweilei
 * @since 2025-06-23
 */
@RestController
@RequestMapping("/group-members")
public class CommtyGroupMembersController {

    @Autowired
    private CommtyGroupMembersService commtyGroupMembersService;

    /**
     * 新增社区聊天—邀请群成员
     */
    @PostMapping("/save")
    public R<Boolean> save(@Validated @RequestBody CommtyGroupMembersSaveParam param) {
        return R.ok(commtyGroupMembersService.save(param));
    }

    /**
     * 新增社区聊天—群主踢人
     */
    @PostMapping("/kick-users")
    public R<Boolean> kickUsersOutGroup(@Validated @RequestBody CommtyGroupMembersDeleteParam param) {
        return R.ok(commtyGroupMembersService.kickUsersOutGroup(param));
    }

    /**
     * 社区聊天—加入群
     */
    @PostMapping("/join/{groupId}")
    public R<Boolean> joinGroup(@PathVariable("groupId") Long groupId) {
        return R.ok(commtyGroupMembersService.joinGroup(groupId));
    }

    /**
     * 社区聊天—群设置
     */
    @PostMapping("/settings/update")
    public R<Boolean> update(@Validated @RequestBody CommtyGroupMembersUpdateParam param) {
        return R.ok(commtyGroupMembersService.update(param));
    }

    /**
     * 社区聊天—主动退群
     */
    @DeleteMapping("/kick-out/{groupId}")
    public R<Boolean> kickOutGroup(@PathVariable("groupId") Long groupId) {
        return R.ok(commtyGroupMembersService.kickOutGroup(groupId));
    }


    /**
     * 社区聊天—群成员列表
     */
    @GetMapping("/group/{groupId}/list")
    public R<List<CommtyGroupMembersVO>> groupMemberList(@PathVariable("groupId") Long groupId) {
        List<CommtyGroupMembersDTO> dtos = commtyGroupMembersService.groupMemberList(groupId);
        if (CollUtil.isEmpty(dtos)) {
            return R.ok(null);
        }
        List<CommtyGroupMembersVO> vos = BeanUtil.copyToList(dtos, CommtyGroupMembersVO.class);
        return R.ok(vos);
    }

    /**
     * 社区聊天—未入群好友列表
     */
    @GetMapping("/group/{groupId}/no-joined")
    public R<List<CommtyGroupMembersVO>> groupNoJoinedMemberList(@PathVariable("groupId") Long groupId) {
        List<CommtyGroupMembersDTO> dtos = commtyGroupMembersService.groupNoJoinedMemberList(groupId);
        if (CollUtil.isEmpty(dtos)) {
            return R.ok(null);
        }
        List<CommtyGroupMembersVO> vos = BeanUtil.copyToList(dtos, CommtyGroupMembersVO.class);
        return R.ok(vos);
    }

}
