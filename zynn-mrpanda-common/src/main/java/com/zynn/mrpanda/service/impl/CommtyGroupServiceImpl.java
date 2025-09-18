package com.zynn.mrpanda.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.util.RedisUtils;
import com.zynn.mrpanda.common.util.RongCloudUtil;
import com.zynn.mrpanda.model.dto.CommtyClassifyDTO;
import com.zynn.mrpanda.model.entity.CommtyGroup;
import com.zynn.mrpanda.dao.mapper.CommtyGroupMapper;
import com.zynn.mrpanda.model.entity.CommtyGroupMembers;
import com.zynn.mrpanda.model.entity.CommtyUser;
import com.zynn.mrpanda.model.vo.CommtyGroupMembersVO;
import com.zynn.mrpanda.model.vo.CommtyGroupVO;
import com.zynn.mrpanda.model.vo.CommtySingleGroupVO;
import com.zynn.mrpanda.service.CommtyClassifyService;
import com.zynn.mrpanda.service.CommtyGroupMembersService;
import com.zynn.mrpanda.service.CommtyGroupService;
import com.zynn.mrpanda.model.dto.CommtyGroupDTO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.service.CommtyUserService;
import io.rong.models.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import com.zynn.mrpanda.model.param.commtygroup.CommtyGroupSaveParam;
import com.zynn.mrpanda.model.param.commtygroup.CommtyGroupListPageParam;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * 社区聊天—群列表 服务实现类
 *
 * @author xingweilei
 * @since 2025-06-23
 */
@Slf4j
@Service
public class CommtyGroupServiceImpl extends ServiceImpl<CommtyGroupMapper, CommtyGroup> implements CommtyGroupService {

    @Resource
    private CommtyGroupMapper commtyGroupMapper;
    @Resource
    private CommtyGroupMembersService commtyGroupMembersService;
    @Resource
    RongCloudUtil rongCloudUtil;
    @Resource
    private CommtyClassifyService commtyClassifyService;
    @Resource
    private CommtyUserService commtyUserService;
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public CommtyGroupVO save(CommtyGroupSaveParam param) {
        CommtyGroupVO groupVO = new CommtyGroupVO();
        try {
            //验证是否达到建群上限
            Long accountId = StpUtil.getLoginIdAsLong();
            LambdaQueryWrapper<CommtyUser> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(CommtyUser::getAccountId, accountId);
            CommtyUser commtyUser = commtyUserService.getOne(queryWrapper);
            if (commtyUser.getGroupNum() >= commtyUser.getGroupLimit()) {
                log.error("用户{}已创建群组数量达到上限", accountId);
                throw AppException.ofInternal(ResponseEnum.COMMTY_CREATE_GROUP_LIMIT_ERROR);
            }
            // 补充群主ID
            param.getMemberIds().add(accountId);
            Integer memberNum = param.getMemberIds().size();
            CommtyGroup commtyGroup = new CommtyGroup();
            BeanUtil.copyProperties(param, commtyGroup);
            commtyGroup.setOwnerId(accountId);
            commtyGroup.setCreateTime(LocalDateTime.now());
            commtyGroup.setUpdateTime(LocalDateTime.now());
            save(commtyGroup);
            //更新已建群数量
            LambdaUpdateWrapper<CommtyUser> userUpdateWrapper = new LambdaUpdateWrapper<>();
            userUpdateWrapper.set(CommtyUser::getGroupNum, commtyUser.getGroupNum() + 1);
            userUpdateWrapper.set(CommtyUser::getUpdateTime, LocalDateTime.now());
            userUpdateWrapper.eq(CommtyUser::getId, commtyUser.getId());
            commtyUserService.update(userUpdateWrapper);
            //保存群成员
            commtyGroupMembersService.saveMemberBatch(commtyGroup.getId(), param.getMemberIds());
            //获取群类型图片
            //创建群，调用融云IM，使用群信息托管
            param.getMemberIds().remove(accountId);
            CommtyClassifyDTO dto = commtyClassifyService.getOneByGroupType(param.getGroupType());
            try {
                ResponseResult result = rongCloudUtil.createGroup(commtyGroup.getId(), accountId, param, dto.getChatFileUrl());
                log.info("创建群结果：{}", result);
                Assert.isTrue(result.getCode() == 200);
            } catch (Exception e) {
                e.printStackTrace();
                throw AppException.ofInternal(ResponseEnum.BUSINESS_FAIL);
            }
            //缓存群成员数
            try {
                //处理缓存异常，防止影响业务流程
                RedisUtils.hset(RedisConsts.CommunityEnum.GROUP_COUNT_KEY.getKey(), commtyGroup.getId().toString(), memberNum.toString());
            } catch (Exception e) {
                e.printStackTrace();
                log.error("缓存群{}-{},当前成员数异常", commtyGroup.getName(), commtyGroup.getId());
            }
            BeanUtil.copyProperties(commtyGroup, groupVO);
            groupVO.setStatus(2);
            groupVO.setFileUrl(dto.getRoundFileUrl());
        } catch (BeansException e) {
            e.printStackTrace();
            throw AppException.ofInternal(ResponseEnum.COMMTY_CREATE_GROUP_ERROR);
        }

        return groupVO;
    }


    @Override
    public List<CommtyGroupDTO> list(CommtyGroupListPageParam param) {
        return commtyGroupMapper.queryGroupList(param, StpUtil.getLoginIdAsLong());
    }

    /**
     * 查询官方群列表
     *
     * @return
     */
    @Override
    public List<CommtyGroupVO> officialList() {
        List<CommtyGroupDTO> dtos = commtyGroupMapper.queryOfficialList();
        List<CommtyGroupVO> vos = BeanUtil.copyToList(dtos, CommtyGroupVO.class);
        if (CollUtil.isNotEmpty(vos)) {
            CommtyClassifyDTO classifyDTO = commtyClassifyService.getOneByGroupType(0);
            vos.forEach(g -> {
                g.setFileUrl(classifyDTO.getRoundFileUrl());
            });
        }
        return vos;
    }

    /**
     * 查询世界群列表
     *
     * @param param
     * @return
     */
    @Override
    public List<CommtyGroupDTO> worldList(CommtyGroupListPageParam param) {
        //设置查询上限，防止数据量过大，由后端控制数量
        param.setPageSize(65);
        // 可以查询所有群，排除：不显示的群&显示但已加入的群；但是群主可以看到群
        // 20250723:可以查询所有群，排除：满员的普通群&被踢出的群
        return commtyGroupMapper.queryWorldList(param.getPageSize(), StpUtil.getLoginIdAsLong());
    }

    @Override
    public CommtySingleGroupVO querySingleGroupInfo(Long groupId) {
        Long accountId = StpUtil.getLoginIdAsLong();
        CommtyGroup group = lambdaQuery().eq(CommtyGroup::getId, groupId).one();
        if (ObjectUtil.isNull(group) || ObjectUtil.equal(group.getStatus(), 0)) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_GROUP_NOT_EXIST_ERROR);
        }
        //查询群成员信息
        CommtyGroupMembers member = commtyGroupMembersService.getOne(new LambdaQueryWrapper<CommtyGroupMembers>()
                .eq(CommtyGroupMembers::getGroupId, groupId)
                .eq(CommtyGroupMembers::getAccountId, accountId)
        );
        if (ObjectUtil.isNull(member) || !ObjectUtil.equal(member.getJoinType(), 1)) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_NOT_GROUP_MEMBER_ERROR);
        }
        CommtySingleGroupVO groupVO = new CommtySingleGroupVO();
        BeanUtil.copyProperties(group, groupVO);
        Integer memberNum = commtyGroupMembersService.count(new LambdaQueryWrapper<CommtyGroupMembers>()
                .eq(CommtyGroupMembers::getGroupId, group.getId())
                .eq(CommtyGroupMembers::getJoinType, 1)
        );
        groupVO.setGroupUserNum(memberNum);
        CommtyGroupMembersVO memberVO = new CommtyGroupMembersVO();
        BeanUtil.copyProperties(member, memberVO);
        groupVO.setMemberInfo(memberVO);
        CommtyClassifyDTO dto = commtyClassifyService.getOneByGroupType(group.getGroupType());
        groupVO.setFileUrl(dto.getRoundFileUrl());
        return groupVO;
    }

    @Override
    public List<CommtyGroupVO> addrBookGroupList() {
        Long accountId = StpUtil.getLoginIdAsLong();
        // 查询保存通讯录的群
        List<Long> groupIds = commtyGroupMembersService.listObjs(
                new LambdaQueryWrapper<CommtyGroupMembers>()
                        .select(CommtyGroupMembers::getGroupId)
                        .eq(CommtyGroupMembers::getAccountId, accountId)
                        .eq(CommtyGroupMembers::getSaveAddrList, Boolean.TRUE)
                        .eq(CommtyGroupMembers::getJoinType, 1),
                groupId -> Long.parseLong(groupId.toString())
        );
        if (CollUtil.isEmpty(groupIds)) {
            return null;
        }
        // 查询正常群或群主群
        List<CommtyGroup> groupList = commtyGroupMapper.queryAddrBookGroupList(accountId, groupIds);
        if (CollUtil.isEmpty(groupList)) {
            return null;
        }
        groupList = groupList.stream()
                //过滤正常群或群主群
                .filter(g -> ObjectUtil.equal(g.getStatus(), 1) || (ObjectUtil.equal(g.getOwnerId(), accountId) && ObjectUtil.equal(g.getStatus(), 2)))
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(groupList)) {
            return null;
        }
        List<CommtyGroupVO> groupVOList = BeanUtil.copyToList(groupList, CommtyGroupVO.class);
        Map<Integer, CommtyClassifyDTO> classifyMap = commtyClassifyService.classifyList(true).stream().collect(Collectors.toMap(CommtyClassifyDTO::getType, c -> c));
        groupVOList.forEach(g -> {
            g.setFileUrl(classifyMap.get(g.getGroupType()).getRoundFileUrl());
        });
        return groupVOList;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean disbandGroup(Long groupId) {
        Long accountId = StpUtil.getLoginIdAsLong();
        CommtyGroup group = lambdaQuery()
                .eq(CommtyGroup::getId, groupId)
                .eq(CommtyGroup::getOwnerId, accountId)
                .one();
        if (ObjectUtil.isNull(group)) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_NOT_GROUP_OWNER_POWER_ERROR);
        }
        // 解散群
        if (!ObjectUtil.equal(group.getStatus(), 0)) {
            group.setStatus(0);
            group.setUpdateTime(LocalDateTime.now());
            updateById(group);
            // 用户创建群上限修改
            commtyUserService.update(new UpdateWrapper<CommtyUser>().eq("account_id", accountId).setSql("group_num=group_num-1"));
            try {
                ResponseResult result = rongCloudUtil.dismissGroup(groupId);
                log.info("解散群结果：{}", result);
            } catch (Exception e) {
                e.printStackTrace();
                throw AppException.ofInternal(ResponseEnum.BIZ_ERR);
            }
        }
        return Boolean.TRUE;
    }

    /**
     * 将群置开放
     *
     * @param groupId
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean openGroup(Long groupId) {
        Long accountId = StpUtil.getLoginIdAsLong();
        CommtyGroup group = lambdaQuery()
                .eq(CommtyGroup::getId, groupId)
                .eq(CommtyGroup::getOwnerId, accountId)
                .one();
        if (ObjectUtil.isNull(group) || ObjectUtil.equal(group.getStatus(), 0)) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_GROUP_NOT_EXIST_ERROR);
        }
        if (ObjectUtil.equal(group.getStatus(), 1)) {
            return Boolean.TRUE;
        }
        group.setStatus(1);
        group.setUpdateTime(LocalDateTime.now());
        updateById(group);
        return Boolean.TRUE;
    }

    @Override
    public List<CommtyGroupVO> searchListPage(CommtyGroupListPageParam param) {
        List<CommtyGroupDTO> groupDTOs = commtyGroupMapper.searchListPage(param, StpUtil.getLoginIdAsLong());
        List<CommtyGroupVO> vos = BeanUtil.copyToList(groupDTOs, CommtyGroupVO.class);
        if (CollUtil.isNotEmpty(vos)) {
            Map<Integer, CommtyClassifyDTO> classifyMap = commtyClassifyService.classifyList(true).stream().collect(Collectors.toMap(CommtyClassifyDTO::getType, c -> c));
            vos.forEach(g -> {
                g.setFileUrl(classifyMap.get(g.getGroupType()).getRoundFileUrl());
            });
        }
        return vos;
    }

    @Override
    public Boolean cancelDisbandGroup() {
        Long accountId = StpUtil.getLoginIdAsLong();
        CompletableFuture.runAsync(() -> {
            List<CommtyGroup> groupList = lambdaQuery()
                    .eq(CommtyGroup::getOwnerId, accountId)
                    .eq(CommtyGroup::getStatus, 1)
                    .list();
            if (CollUtil.isNotEmpty(groupList)) {
                groupList.forEach(group -> {
                    try {
                        // 解散群
                        group.setStatus(0);
                        group.setUpdateTime(LocalDateTime.now());
                        updateById(group);
                        // 用户创建群上限修改
                        commtyUserService.update(new UpdateWrapper<CommtyUser>().eq("account_id", accountId).setSql("group_num=group_num-1"));
                        try {
                            ResponseResult result = rongCloudUtil.dismissGroup(group.getId());
                            log.info("解散群结果：{}", result);
                        } catch (Exception e) {
                            e.printStackTrace();
                            throw AppException.ofInternal(ResponseEnum.BIZ_ERR);
                        }
                        // 休眠200ms,避免频繁请求融云
                        if (groupList.size() > 50) {
                            Thread.sleep(200L);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        throw AppException.ofInternal(ResponseEnum.BIZ_ERR);
                    }
                });

            }
        }, threadPoolTaskExecutor);
        return Boolean.TRUE;
    }
}
