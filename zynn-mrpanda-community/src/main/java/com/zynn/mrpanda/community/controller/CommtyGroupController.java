package com.zynn.mrpanda.community.controller;

import cn.hutool.core.util.RandomUtil;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.dto.CommtyClassifyDTO;
import com.zynn.mrpanda.model.param.commtygroup.CommtyGroupListPageParam;
import com.zynn.mrpanda.model.param.commtygroup.CommtyGroupSaveParam;
import com.zynn.mrpanda.model.vo.CommtySingleGroupVO;
import com.zynn.mrpanda.service.CommtyClassifyService;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import com.zynn.mrpanda.service.CommtyGroupService;
import com.zynn.mrpanda.model.dto.CommtyGroupDTO;
import com.zynn.mrpanda.model.vo.CommtyGroupVO;
import cn.hutool.core.bean.BeanUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.ObjectUtils;
import cn.hutool.core.collection.CollUtil;

/**
 * @author xingweilei
 * @since 2025-06-23
 */
@RestController
@RequestMapping("/group")
public class CommtyGroupController {

    @Autowired
    private CommtyGroupService commtyGroupService;
    @Autowired
    private CommtyClassifyService commtyClassifyService;

    /**
     * 社区聊天—创建群
     */
    @PostMapping("/save")
    public R<CommtyGroupVO> save(@Validated @RequestBody CommtyGroupSaveParam param) {
        return R.ok(commtyGroupService.save(param));
    }

    /**
     * 社区聊天—公开群信息
     * 修改查询群的逻辑后，不需要再调用该接口
     */
    @Deprecated
    @PutMapping("/open/{groupId}")
    public R<Boolean> openGroup(@PathVariable("groupId") Long groupId) {
//        return R.ok(commtyGroupService.openGroup(groupId));
        return R.ok(Boolean.TRUE);
    }

    /**
     * 社区聊天—解散群
     */
    @DeleteMapping("/{groupId}/disband")
    public R<Boolean> disbandGroup(@PathVariable("groupId") Long groupId) {
        return R.ok(commtyGroupService.disbandGroup(groupId));
    }

    /**
     * 社区聊天—分页查询群列表
     */
    @PostMapping("/list-page")
    public R<List<CommtyGroupVO>> listPage(@Validated @RequestBody CommtyGroupListPageParam param) {
        if (ObjectUtils.isEmpty(param.getGroupType())) {
            throw AppException.ofInternal(ResponseEnum.ARGUMENT_NOT_VALID);
        }
        List<CommtyGroupDTO> groupDTOs = commtyGroupService.list(param);
        if (CollUtil.isEmpty(groupDTOs)) {
            return R.ok(null);
        }
        List<CommtyGroupVO> vos = BeanUtil.copyToList(groupDTOs, CommtyGroupVO.class);
        if (CollUtil.isNotEmpty(vos)) {
            Map<Integer, CommtyClassifyDTO> classifyMap = commtyClassifyService.classifyList(true).stream().collect(Collectors.toMap(CommtyClassifyDTO::getType, c -> c));
            vos.forEach(g -> {
                g.setFileUrl(classifyMap.get(g.getGroupType()).getRoundFileUrl());
            });
        }
        return R.ok(vos);
    }

    /**
     * 社区聊天—根据群名分页查询群列表
     */
    @PostMapping("/search/list-page")
    public R<List<CommtyGroupVO>> searchListPage(@Validated @RequestBody CommtyGroupListPageParam param) {
        if (ObjectUtils.isEmpty(param.getName())) {
            return R.ok(new ArrayList<>());
        }
        List<CommtyGroupVO> vos = commtyGroupService.searchListPage(param);
        if (CollUtil.isEmpty(vos)) {
            return R.ok(null);
        }
        return R.ok(vos);
    }

    /**
     * 查询社区聊天—世界-群列表信息
     */
    @PostMapping("/world/list")
    public R<List<CommtyGroupVO>> worldList(@Validated @RequestBody CommtyGroupListPageParam param) {
        List<CommtyGroupDTO> dtos = commtyGroupService.worldList(param);
        if (CollUtil.isEmpty(dtos)) {
            return R.ok(null);
        }
        List<CommtyGroupVO> vos = BeanUtil.copyToList(dtos, CommtyGroupVO.class);
        if (CollUtil.isNotEmpty(vos)) {
            Map<Integer, CommtyClassifyDTO> classifyMap = commtyClassifyService.classifyList(true).stream().collect(Collectors.toMap(CommtyClassifyDTO::getType, c -> c));
            vos.forEach(g -> {
                g.setFileUrl(classifyMap.get(g.getGroupType()).getRoundFileUrl());
            });
        }
        return R.ok(vos);
    }

    /**
     * 查询社区聊天—官方群列表信息
     */
    @GetMapping("/official/list")
    public R<List<CommtyGroupVO>> officialList() {
        return R.ok(commtyGroupService.officialList());
    }

    /**
     * 查询社区聊天—通讯录群列表信息
     */
    @GetMapping("/addr-book/list")
    public R<List<CommtyGroupVO>> addrBookGroupList() {
        return R.ok(commtyGroupService.addrBookGroupList());
    }

    /**
     * 社区聊天—查询群信息
     */
    @GetMapping("/{groupId}/info")
    public R<CommtySingleGroupVO> querySingleGroupInfo(@PathVariable("groupId") Long groupId) {
        return R.ok(commtyGroupService.querySingleGroupInfo(groupId));
    }




}
