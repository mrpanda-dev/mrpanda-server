package com.zynn.mrpanda.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zynn.mrpanda.common.consts.CommtyConsts;
import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.lock.RedissonLock;
import com.zynn.mrpanda.common.util.MessageUtil;
import com.zynn.mrpanda.common.util.RedisUtils;
import com.zynn.mrpanda.common.util.RongCloudUtil;
import com.zynn.mrpanda.dao.mapper.CommtyGroupMapper;
import com.zynn.mrpanda.model.entity.CommtyGroup;
import com.zynn.mrpanda.model.entity.CommtyGroupMembers;
import com.zynn.mrpanda.dao.mapper.CommtyGroupMembersMapper;
import com.zynn.mrpanda.model.param.commtygroupmembers.CommtyGroupMembersDeleteParam;
import com.zynn.mrpanda.service.CommtyGroupMembersService;
import com.zynn.mrpanda.model.dto.CommtyGroupMembersDTO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.hutool.core.collection.CollUtil;
import io.rong.messages.GroupNotificationMessage;
import io.rong.messages.TxtMessage;
import io.rong.models.Result;
import io.rong.models.response.JoinGroupResult;
import io.rong.models.response.MessageResult;
import io.rong.models.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import com.zynn.mrpanda.model.param.commtygroupmembers.CommtyGroupMembersSaveParam;
import com.zynn.mrpanda.model.param.commtygroupmembers.CommtyGroupMembersUpdateParam;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;

/**
 * 社区聊天—群成员表 服务实现类
 *
 * @author xingweilei
 * @since 2025-06-23
 */
@Slf4j
@Service
public class CommtyGroupMembersServiceImpl extends ServiceImpl<CommtyGroupMembersMapper, CommtyGroupMembers> implements CommtyGroupMembersService {

    @Resource
    private CommtyGroupMembersMapper commtyGroupMembersMapper;
    @Resource
    private RongCloudUtil rongCloudUtil;
    @Resource
    private CommtyGroupMapper commtyGroupMapper;

    /**
     * 邀请进群
     * @param param
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean save(CommtyGroupMembersSaveParam param) {
        // 判断当前用户是否群主，非群主，需要排除邀请的被踢出群的成员。
        CommtyGroup group = commtyGroupMapper.selectOne(new LambdaQueryWrapper<CommtyGroup>()
                .eq(CommtyGroup::getId, param.getGroupId()));
        if (ObjectUtil.isNull(group) || ObjectUtil.equal(group.getStatus(), 0)) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_GROUP_NOT_EXIST_ERROR);
        }
        Long accountId = StpUtil.getLoginIdAsLong();
        Set<Long> excludeMemberIds = new HashSet<>();
        if (!ObjectUtil.equal(group.getOwnerId(), accountId)) {
            List<Long> memberIds = listObjs(new LambdaQueryWrapper<CommtyGroupMembers>()
                            .select(CommtyGroupMembers::getAccountId)
                            .eq(CommtyGroupMembers::getGroupId, param.getGroupId())
                            .eq(CommtyGroupMembers::getJoinType, 0),
                    groupId -> Long.parseLong(groupId.toString()));
            if (CollUtil.isNotEmpty(memberIds)) {
                excludeMemberIds.addAll(memberIds);
            }
        }
        param.getMemberIds().removeAll(excludeMemberIds);
        //判断加入后实际人数是否超过群组最大人数
        if (!ObjectUtil.equals(group.getGroupType(), 0)) {
            //获取现有正常群成员ID
            List<Long> memberIds = listObjs(new LambdaQueryWrapper<CommtyGroupMembers>()
                            .select(CommtyGroupMembers::getAccountId)
                            .eq(CommtyGroupMembers::getGroupId, param.getGroupId())
                            .eq(CommtyGroupMembers::getJoinType, 1),
                    groupId -> Long.parseLong(groupId.toString()));
            if (CollUtil.isNotEmpty(memberIds)) {
                Set<Long> newMemberIds = new HashSet<>(param.getMemberIds());
                newMemberIds.addAll(memberIds);
                if (newMemberIds.size()>3000) {
                    throw AppException.ofInternal(ResponseEnum.COMMTY_GROUP_LIMIT_ERROR);
                }
            }
        }
        List<CommtyGroupMembers> joinMembers = new ArrayList<>(param.getMemberIds().size());
        for (Long memberId : param.getMemberIds()) {
            CommtyGroupMembers commtyGroupMembers = new CommtyGroupMembers();
            commtyGroupMembers.setGroupId(param.getGroupId());
            commtyGroupMembers.setAccountId(memberId);
            commtyGroupMembers.setUserType(2);
            commtyGroupMembers.setJoinType(1);
            commtyGroupMembers.setDontDisturb(Boolean.FALSE);
            commtyGroupMembers.setSaveAddrList(Boolean.FALSE);
            commtyGroupMembers.setIsTop(Boolean.FALSE);
            commtyGroupMembers.setCreateTime(LocalDateTime.now());
            commtyGroupMembers.setUpdateTime(LocalDateTime.now());
            commtyGroupMembers.setJoinTime(LocalDateTime.now());
            joinMembers.add(commtyGroupMembers);
        }
        if (CollUtil.isEmpty(joinMembers)) {
            return Boolean.TRUE;
        }
        commtyGroupMembersMapper.saveOrUpdateJoinMembersBatch(joinMembers);
        try {
            // 调用融云接口-加入群组
            JoinGroupResult result = (JoinGroupResult) rongCloudUtil.joinGroup(param.getMemberIds(), param.getGroupId(), Boolean.FALSE);
            if (result.getCode() != 200) {
                log.error("加入群{}失败：{}", param.getGroupId(), result.getErrorMessage());
                throw new Exception(result.getErrorMessage());
            }
            log.info("当前群{}成员数：{}", param.getGroupId(), result.getMemberCount());
            //缓存群成员数
            try {
                //处理缓存异常，防止影响业务流程
                RedisUtils.hset(RedisConsts.CommunityEnum.GROUP_COUNT_KEY.getKey(), param.getGroupId().toString(), result.getMemberCount().toString());
            } catch (Exception e) {
                e.printStackTrace();
                log.error("缓存群{}成员数异常", param.getGroupId());
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw AppException.ofInternal(ResponseEnum.BUSINESS_FAIL);
        }
        return Boolean.TRUE;
    }

    /**
     * 修改群设置
     * @param param
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean update(CommtyGroupMembersUpdateParam param) {
        Long accountId = StpUtil.getLoginIdAsLong();
        CommtyGroup group = commtyGroupMapper.selectOne(new LambdaQueryWrapper<CommtyGroup>()
                .eq(CommtyGroup::getId, param.getGroupId())
        );
        if (ObjectUtil.isNull(group) || ObjectUtil.equal(group.getStatus(), 0)) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_GROUP_NOT_EXIST_ERROR);
        }
        // 群主修改群名稱
        if (ObjectUtil.isNotEmpty(param.getName())) {
            // 只有群主才能修改群名称
            if (!ObjectUtil.equal(accountId, group.getOwnerId())) {
                throw AppException.ofInternal(ResponseEnum.COMMTY_NOT_GROUP_OWNER_EDIT_NAME_ERROR);
            }
            group.setName(param.getName());
            group.setUpdateTime(LocalDateTime.now());
            commtyGroupMapper.updateById(group);
            try {
                ResponseResult result = rongCloudUtil.updateGroupProfile(param);
                log.info("修改群组名称结果:{}", result);
                Assert.isTrue(result.getCode() == 200);
                // 发送通知
                Map<String, Object> data = new HashMap<>();
                data.put("operatorNickname", MessageUtil.getMessage(CommtyConsts.GROUP_OWNER));
                data.put("targetGroupName", param.getName());
                GroupNotificationMessage groupNtfMessage = new GroupNotificationMessage(accountId.toString(),
                        CommtyConsts.GROUP_OPERATION_RENAME, data,MessageUtil.getMessage(CommtyConsts.GROUP_OPERATION_RENAME_MSG), "");
                MessageResult message = rongCloudUtil.sendGroupNtfMessage(accountId, new String[]{param.getGroupId().toString()}, groupNtfMessage);
                log.info("发送修改群名称消息结果:{}", message);
                Assert.isTrue(message.getCode() == 200);
            } catch (Exception e) {
                e.printStackTrace();
                throw AppException.ofInternal(ResponseEnum.BUSINESS_FAIL);
            }
            return Boolean.TRUE;
        }
        if (ObjectUtil.isNotNull(param.getNotice())) {
            // 只有群主才能修改群公告
            if (!ObjectUtil.equal(accountId, group.getOwnerId())) {
                throw AppException.ofInternal(ResponseEnum.COMMTY_NOT_GROUP_OWNER_EDIT_NOTICE_ERROR);
            }
            group.setNotice(param.getNotice());
            group.setUpdateTime(LocalDateTime.now());
            commtyGroupMapper.updateById(group);
            // 修改群公告。是否调用融云修改群公告接口，
            if (ObjectUtil.isNotEmpty(param.getNotice())) {
                try {
                    TxtMessage txtMessage = new TxtMessage(MessageUtil.getMessage(CommtyConsts.GROUP_OPERATION_NOTICE_FORMAT, param.getNotice()), MessageUtil.getMessage(CommtyConsts.GROUP_OPERATION_NOTICE));
                    MessageResult result = rongCloudUtil.sendGroupTxtMessage(accountId, new String[]{param.getGroupId().toString()}, txtMessage);
                    log.info("修改群公告消息发送结果:{}", result);
                    Assert.isTrue(result.getCode() == 200);
                } catch (Exception e) {
                    e.printStackTrace();
                    throw AppException.ofInternal(ResponseEnum.BUSINESS_FAIL);
                }
            }
            return Boolean.TRUE;
        }

        CommtyGroupMembers member = lambdaQuery()
                .eq(CommtyGroupMembers::getAccountId, accountId)
                .eq(CommtyGroupMembers::getGroupId, param.getGroupId())
                .one();
        if (ObjectUtil.isNull(member) || !ObjectUtil.equal(member.getJoinType(), 1)) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_NOT_GROUP_MEMBER_ERROR);
        }
        LambdaUpdateWrapper<CommtyGroupMembers> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(CommtyGroupMembers::getId, member.getId());
        // 群成员修改群备注
        if (!ObjectUtil.equal(group.getId(), 1L) && ObjectUtil.isNotNull(param.getNotes())) {
            updateWrapper.set(CommtyGroupMembers::getNotes, ObjectUtil.isNotEmpty(param.getNotes()) ? param.getNotes() : null);
            update(updateWrapper);
            // 调用融云接口-修改群成员备注
            try {
                ResponseResult result = rongCloudUtil.updateGroupRemarkName(accountId, param.getGroupId(), param.getNotes());
                log.info("修改群成员备注-结果:{}", result);
                Assert.isTrue(result.getCode() == 200);
            } catch (Exception e) {
                e.printStackTrace();
                throw AppException.ofInternal(ResponseEnum.BUSINESS_FAIL);
            }
            return Boolean.TRUE;
        }
        if (ObjectUtil.isNotNull(param.getSaveAddrList())) {
            updateWrapper.set(CommtyGroupMembers::getSaveAddrList, param.getSaveAddrList());
            update(updateWrapper);
            return Boolean.TRUE;
        }
        if (ObjectUtil.isNotNull(param.getDontDisturb())) {
            updateWrapper.set(CommtyGroupMembers::getDontDisturb, param.getDontDisturb());
            update(updateWrapper);
            // 调用融云接口-设置会话免打扰
            try {
                ResponseResult result = rongCloudUtil.setGroupConversationDontDisturb(accountId, param.getGroupId(), param.getDontDisturb());
                log.info("设置会话免打扰结果: {}", result);
                Assert.isTrue(result.getCode() == 200);
            } catch (Exception e) {
                e.printStackTrace();
                throw AppException.ofInternal(ResponseEnum.BUSINESS_FAIL);
            }
            return Boolean.TRUE;
        }
        if (ObjectUtil.isNotNull(param.getIsTop())) {
            updateWrapper.set(CommtyGroupMembers::getIsTop, param.getIsTop());
            update(updateWrapper);
            // 调用融云接口-设置会话置顶
            try {
                ResponseResult result = rongCloudUtil.setGroupConversationTop(accountId, param.getGroupId(), param.getIsTop());
                log.info("设置会话置顶结果: {}", result);
                Assert.isTrue(result.getCode() == 200);
            } catch (Exception e) {
                e.printStackTrace();
                throw AppException.ofInternal(ResponseEnum.BUSINESS_FAIL);
            }
            return Boolean.TRUE;
        }
        return Boolean.TRUE;
    }

    @Override
    public Boolean delete(Long id) {
        return removeById(id);
    }

    @Override
    public List<CommtyGroupMembersDTO> groupMemberList(Long groupId) {
        Long accountId = StpUtil.getLoginIdAsLong();
        CommtyGroupMembers member = lambdaQuery()
                .eq(CommtyGroupMembers::getGroupId, groupId)
                .eq(CommtyGroupMembers::getAccountId, accountId)
                .eq(CommtyGroupMembers::getJoinType, 1)
                .one();
        if (ObjectUtil.isNull(member)) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_NOT_GROUP_MEMBER_ERROR);
        }
        List<CommtyGroupMembersDTO> dtos = commtyGroupMembersMapper.groupMemberList(accountId, groupId);
        if (CollUtil.isNotEmpty(dtos)) {
            dtos.forEach(dto -> {
                dto.setFileUrl(String.join("/",rongCloudUtil.getAccessPoint(),dto.getFileUrl()));
            });
        }
        return dtos;
    }


    /**
     * 批量保存群成员
     *
     * @param groupId   群ID
     * @param memberIds 群成员ID
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveMemberBatch(Long groupId, Set<Long> memberIds) {
        Long accountId = StpUtil.getLoginIdAsLong();
        List<CommtyGroupMembers> commtyGroupMembersList = new ArrayList<>(memberIds.size());
        for (Long memberId : memberIds) {
            CommtyGroupMembers commtyGroupMembers = new CommtyGroupMembers();
            commtyGroupMembers.setGroupId(groupId);
            commtyGroupMembers.setAccountId(memberId);
            //群主、普通成员
            commtyGroupMembers.setUserType(ObjectUtil.equal(memberId, accountId) ? 1 : 2);
            commtyGroupMembers.setCreateTime(LocalDateTime.now());
            commtyGroupMembers.setUpdateTime(LocalDateTime.now());
            commtyGroupMembers.setJoinTime(LocalDateTime.now());
            commtyGroupMembersList.add(commtyGroupMembers);
        }
        saveBatch(commtyGroupMembersList);
    }

    /**
     * 加入群
     *
     * @param groupId 群ID
     */
    @RedissonLock(prefixKey = "group_join_lock" ,key = "#groupId", waitTime = 1, unit = TimeUnit.MINUTES)
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean joinGroup(Long groupId) {
        Long accountId = StpUtil.getLoginIdAsLong();
        //查询是否已加入过群
        CommtyGroupMembers member = lambdaQuery()
                .eq(CommtyGroupMembers::getGroupId, groupId)
                .eq(CommtyGroupMembers::getAccountId, accountId)
                .one();
        // 被群主踢出群
        if (ObjectUtil.isNotNull(member) && ObjectUtil.equal(member.getJoinType(), 0)) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_KICK_OUT_JOIN_GROUP_ERROR);
        }
        //已加入群
        if (ObjectUtil.isNotNull(member) && ObjectUtil.equal(member.getJoinType(), 1)) {
            return Boolean.TRUE;
        }
        //查询判断群成员数是否达到上限
        Integer groupCount = RedisUtils.hHasKey(RedisConsts.CommunityEnum.GROUP_COUNT_KEY.getKey(), groupId.toString()) ? Integer.valueOf((String) RedisUtils.hget(RedisConsts.CommunityEnum.GROUP_COUNT_KEY.getKey(), groupId.toString())) : null;
        //缓存中没有，则查询数据库
        if (ObjectUtil.isNull(groupCount)) {
            groupCount = lambdaQuery()
                    .eq(CommtyGroupMembers::getGroupId, groupId)
                    .eq(CommtyGroupMembers::getJoinType, 1)
                    .count();
        }
        //群成员数达到上限,默认：上限3000，官方群，没有上限
        if (!ObjectUtil.equal(groupId, 1L) && groupCount >= 3000) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_GROUP_LIMIT_ERROR);
        }
        if (ObjectUtil.isNull( member)) {
            member = new CommtyGroupMembers();
            member.setGroupId(groupId);
            member.setAccountId(accountId);
            member.setUserType(2);
            member.setJoinType(1);
            member.setJoinTime(LocalDateTime.now());
            member.setCreateTime(LocalDateTime.now());
            member.setUpdateTime(LocalDateTime.now());
            save(member);
        } else {
            member.setJoinType(1);
            member.setDontDisturb(Boolean.FALSE);
            member.setIsTop(Boolean.FALSE);
            member.setSaveAddrList(Boolean.FALSE);
            member.setJoinTime(LocalDateTime.now());
            member.setUpdateTime(LocalDateTime.now());
            updateById(member);
        }
        //调用融云IM，加入群，JoinGroupResult,区分超级群和普通群
        try {
            Result result = rongCloudUtil.joinGroup(Collections.singleton(accountId), groupId, ObjectUtil.equal(groupId, 1L));
            log.info("加入群结果：{}", result);
            Assert.isTrue(result.getCode() == 200);
            try {
                RedisUtils.hincr(RedisConsts.CommunityEnum.GROUP_COUNT_KEY.getKey(), groupId.toString(), 1);
            } catch (Exception e) {
                log.error("更新群({})成员数异常",groupId);
                try {
                    RedisUtils.hdel(RedisConsts.CommunityEnum.GROUP_COUNT_KEY.getKey(), groupId.toString());
                } catch (Exception exception) {
                    log.error("清除群({})成员缓存异常",groupId);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw AppException.ofInternal(ResponseEnum.BUSINESS_FAIL);
        }
        return Boolean.TRUE;
    }

    /**
     * 社区聊天—主动退群
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean kickOutGroup(Long groupId) {
        Long accountId = StpUtil.getLoginIdAsLong();
        CommtyGroupMembers member = lambdaQuery()
                .eq(CommtyGroupMembers::getGroupId, groupId)
                .eq(CommtyGroupMembers::getAccountId, accountId)
                .one();
        if (ObjectUtil.isNull(member)){
            return Boolean.TRUE;
        }
        //群主，不能退群
        if (ObjectUtil.equal(member.getUserType(), 1)) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_OWNER_KICK_OUT_GROUP_ERROR);
        }
        // 官方群，不能退群
        if (ObjectUtil.equal(member.getGroupId(), 1L)) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_NOT_QUIT_GROUP_ERROR);
        }
        //主动退群
        member.setJoinType(2);
        updateById(member);
        //调用融云IM，退群，QuitEntrustGroupModel，仅能退普通群，官方群(超级群)不能退
        try {
            Result result = rongCloudUtil.quitGroup(accountId, groupId);
            log.info("退群结果：{}", result);
            Assert.isTrue(result.getCode() == 200);
        } catch (Exception e) {
            e.printStackTrace();
            throw AppException.ofInternal(ResponseEnum.BUSINESS_FAIL);
        }
        try {
            RedisUtils.hdecr(RedisConsts.CommunityEnum.GROUP_COUNT_KEY.getKey(), groupId.toString(), 1);
        } catch (Exception e) {
            log.error("更新群({})成员数异常",groupId);
            try {
                RedisUtils.hdel(RedisConsts.CommunityEnum.GROUP_COUNT_KEY.getKey(), groupId.toString());
            } catch (Exception exception) {
                log.error("清除群({})成员缓存异常",groupId);
            }
        }
        return Boolean.TRUE;
    }

    /**
     * 社区聊天—未入群好友列表
     * @param groupId
     * @return
     */
    @Override
    public List<CommtyGroupMembersDTO> groupNoJoinedMemberList(Long groupId) {
        // 官方群无权限邀请人
        if (ObjectUtil.equal(groupId, 1L)) {
            throw AppException.ofInternal(ResponseEnum.NO_PERMISSION);
        }
        Long accountId = StpUtil.getLoginIdAsLong();
        // 管理员可以拉提出去的人、普通成员只能拉好友
        CommtyGroup group = commtyGroupMapper.selectOne(new LambdaQueryWrapper<CommtyGroup>()
                .eq(CommtyGroup::getId, groupId)
        );
        if (ObjectUtil.isNull(group)) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_GROUP_NOT_EXIST_ERROR);
        }
        List<CommtyGroupMembersDTO> commtyGroupMembersDTOList = commtyGroupMembersMapper.queryGroupNoJoinedMemberList(accountId, groupId);
        if (CollUtil.isNotEmpty(commtyGroupMembersDTOList)) {
            commtyGroupMembersDTOList = commtyGroupMembersDTOList.stream().filter(f -> {
                // 排除已入群的
                if (ObjectUtil.equal(f.getJoinType(), 1)) {
                    return Boolean.FALSE;
                } else if (!ObjectUtil.equal(group.getOwnerId(), accountId) && ObjectUtil.equal(f.getJoinType(), 0)) {
                    // 普通成员,排除主动退群的
                    return Boolean.FALSE;
                }
                return Boolean.TRUE;
            }).map(m -> m.setFileUrl(String.join("/",rongCloudUtil.getAccessPoint(),m.getFileUrl()))).collect(Collectors.toList());
        }
        return commtyGroupMembersDTOList;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean kickUsersOutGroup(CommtyGroupMembersDeleteParam param) {
        Long accountId = StpUtil.getLoginIdAsLong();
        CommtyGroup group = commtyGroupMapper.selectOne(new LambdaQueryWrapper<CommtyGroup>()
                .eq(CommtyGroup::getId, param.getGroupId())
        );
        if (ObjectUtil.isNull(group) || ObjectUtil.equal(group.getStatus(), 0)) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_GROUP_NOT_EXIST_ERROR);
        }
        if (!ObjectUtil.equal(group.getOwnerId(), accountId)) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_KICK_OUT_GROUP_MEMBERS_ERROR);
        }
        LambdaUpdateWrapper<CommtyGroupMembers> update = new LambdaUpdateWrapper<CommtyGroupMembers>();
        update.eq(CommtyGroupMembers::getGroupId, param.getGroupId())
                .in(CommtyGroupMembers::getAccountId, param.getMemberIds())
                .set(CommtyGroupMembers::getJoinType, 0);
        update(update);
        //调用融云IM，退群
        try {
            Result result = rongCloudUtil.kickOutGroup(param.getMemberIds(), param.getGroupId());
            if (result.getCode() != 200) {
                log.error("群{}踢成员出群异常：{}", param.getGroupId(),result);
                throw new Exception("群踢成员出群异常");
            }
            //缓存群成员数
            try {
                //处理缓存异常，防止影响业务流程
                RedisUtils.hdecr(RedisConsts.CommunityEnum.GROUP_COUNT_KEY.getKey(), param.getGroupId().toString(), param.getMemberIds().size());
            } catch (Exception e) {
                e.printStackTrace();
                log.error("缓存群{}成员数异常", param.getGroupId());
                try {
                    RedisUtils.hdel(RedisConsts.CommunityEnum.GROUP_COUNT_KEY.getKey(), param.getGroupId().toString());
                } catch (Exception exception) {
                    log.error("清除群{}成员缓存异常", param.getGroupId());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw AppException.ofInternal(ResponseEnum.BIZ_ERR);
        }
        return Boolean.TRUE;
    }
}
