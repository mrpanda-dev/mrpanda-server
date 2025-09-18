package com.zynn.mrpanda.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.zynn.mrpanda.common.util.RongCloudUtil;
import com.zynn.mrpanda.dao.mapper.CommtyGroupMembersMapper;
import com.zynn.mrpanda.dao.mapper.CommtyUserMapper;
import com.zynn.mrpanda.model.dto.CommtyClassifyDTO;
import com.zynn.mrpanda.model.dto.CommtySearchUserDTO;
import com.zynn.mrpanda.model.param.CommtyConversationParam;
import com.zynn.mrpanda.model.vo.CommtyConversationVO;
import com.zynn.mrpanda.model.vo.CommtyGroupVO;
import com.zynn.mrpanda.model.vo.CommtySearchUserVO;
import com.zynn.mrpanda.service.CommtyClassifyService;
import com.zynn.mrpanda.service.CommtyConversationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * @Description:
 * @Author: XingWeiLei
 */
@Slf4j
@Service
public class CommtyConversationServiceImpl implements CommtyConversationService {

    @Resource
    private CommtyUserMapper commtyUserMapper;
    @Resource
    private CommtyGroupMembersMapper commtyGroupMembersMapper;
    @Resource
    private CommtyClassifyService commtyClassifyService;
    @Resource
    private RongCloudUtil rongCloudUtil;
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Override
    public CommtyConversationVO searchByCondition(CommtyConversationParam param) {
        Long currentUserId = StpUtil.getLoginIdAsLong();
        CommtyConversationVO vo = new CommtyConversationVO();
        List<CompletableFuture> futures = new ArrayList<>(2);
        if (CollUtil.isNotEmpty(param.getUserIds())) {
            futures.add(CompletableFuture.runAsync(() -> {
                // 查询用户信息
                List<CommtySearchUserDTO> dtos = commtyUserMapper.searchUserByAccountIds(currentUserId, param.getUserIds());
                dtos.forEach(dto -> {
                    // 判断是否好友关系
                    if (ObjectUtil.isNotNull(dto.getTargetId())){
                        dto.setIsFriend(Boolean.TRUE);
                    } else {
                        dto.setIsFriend(Boolean.FALSE);
                    }
                    // 如果是自己
                    if (ObjectUtil.equal(dto.getAccountId(), currentUserId)) {
                        dto.setIsFriend(Boolean.TRUE);
                    }
                    dto.setFileUrl(String.join("/",rongCloudUtil.getAccessPoint(),dto.getFileUrl()));
                });
                vo.setUserList(BeanUtil.copyToList(dtos, CommtySearchUserVO.class));
            },threadPoolTaskExecutor));
        }
        if (CollUtil.isNotEmpty(param.getGroupIds())) {
            futures.add(CompletableFuture.runAsync(() -> {
                Map<Integer, CommtyClassifyDTO> classifyMap = commtyClassifyService.classifyList(true).stream().collect(Collectors.toMap(CommtyClassifyDTO::getType, c -> c));
                // 查询群信息
                List<CommtyGroupVO> groupList = commtyGroupMembersMapper.searchGroupByGroupIds(currentUserId, param.getGroupIds());
                groupList.forEach(g -> {
                    g.setFileUrl(classifyMap.get(g.getGroupType()).getChatFileUrl());
                });
                vo.setGroupList(groupList);
            },threadPoolTaskExecutor));
        }
        CompletableFuture<Void> all = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
        all.join();
        return vo;
    }
}
