package com.zynn.mrpanda.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zynn.mrpanda.common.consts.CommtyConsts;
import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.enums.AccountTypeEnum;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.lock.RedissonLock;
import com.zynn.mrpanda.common.util.RedisUtils;
import com.zynn.mrpanda.common.util.RongCloudUtil;
import com.zynn.mrpanda.dao.mapper.CommtyFriendshipMapper;
import com.zynn.mrpanda.dao.mapper.CommtyGroupMapper;
import com.zynn.mrpanda.dao.mapper.CommtyGroupMembersMapper;
import com.zynn.mrpanda.model.dto.CommUserInfoDTO;
import com.zynn.mrpanda.model.dto.CommtyClassifyDTO;
import com.zynn.mrpanda.model.dto.CommtySearchUserDTO;
import com.zynn.mrpanda.model.entity.*;
import com.zynn.mrpanda.dao.mapper.CommtyUserMapper;
import com.zynn.mrpanda.model.vo.*;
import com.zynn.mrpanda.service.AccountService;
import com.zynn.mrpanda.service.CommtyApplysService;
import com.zynn.mrpanda.service.CommtyClassifyService;
import com.zynn.mrpanda.service.CommtyUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.rong.models.response.TokenResult;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 社区聊天-个人信息表 服务实现类
 *
 * @author xingweilei
 * @since 2025-06-23
 */
@Service
public class CommtyUserServiceImpl extends ServiceImpl<CommtyUserMapper, CommtyUser> implements CommtyUserService {

    @Resource
    private CommtyUserMapper commtyUserMapper;

    @Resource
    private AccountService accountService;

    @Resource
    private RongCloudUtil rongCloudUtil;

    @Resource
    private CommtyApplysService commtyApplysService;
    @Resource
    private CommtyGroupMembersMapper commtyGroupMembersMapper;
    @Resource
    private CommtyGroupMapper commtyGroupMapper;
    @Resource
    private CommtyFriendshipMapper commtyFriendshipMapper;
    @Resource
    private CommtyClassifyService commtyClassifyService;
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;


    /**
     * 查询扩展信息
     *
     * @return CommtyUserVO
     */
    @RedissonLock(prefixKey = "user_login" ,key = "#accountId", waitTime = 1, unit = TimeUnit.MINUTES)
    @Transactional(rollbackFor = Exception.class)
    @Override
    public CommtyUserVO queryExtend(Long accountId) {
        /*
         * 优先查询缓存、如果缓存没有就查询数据库
         *   数据库没有就直接通过IM进行注册，然后落库并缓存
         * */
        // 当前登陆账号ID
        CommtyUserVO userVO = null;
        try {
//            userVO = RedisUtils.get(RedisConsts.CommunityEnum.CHAT_USER_EXTEND.getKey() + String.valueOf(accountId), CommtyUserVO.class);
//            if (userVO == null) {
                LambdaQueryWrapper<CommtyUser> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(CommtyUser::getAccountId, accountId);
                CommtyUser commtyUser = getOne(queryWrapper);
                userVO = new CommtyUserVO();
                CommUserInfoDTO userInfoDTO = commtyUserMapper.getCommUserInfoDTO(accountId);
                // 如果账号不存在就进行注册
                if (commtyUser == null) {
                    //调用融云注册用户
                    TokenResult tokenResult = rongCloudUtil.getToken(accountId.toString(), userInfoDTO.getNickName(), userInfoDTO.getFileUrl());
                    commtyUser = new CommtyUser();
                    commtyUser.setAccountId(accountId);
                    commtyUser.setGroupLimit(1);
                    commtyUser.setGroupNum(0);
                    commtyUser.setToken(tokenResult.getToken());
                    commtyUser.setCreateTime(LocalDateTime.now());
                    commtyUser.setUpdateTime(LocalDateTime.now());
                    save(commtyUser);
                }
                userVO.setNickName(userInfoDTO.getNickName());
                userVO.setFileUrl(String.join("/",rongCloudUtil.getAccessPoint(), userInfoDTO.getFileUrl()));
                BeanUtil.copyProperties(commtyUser, userVO);
//                RedisUtils.set(RedisConsts.CommunityEnum.CHAT_USER_EXTEND.getKey() + String.valueOf(accountId), userVO, CommtyConsts.user_cache_expire_time);
//            }
        } catch (Exception e) {
            e.printStackTrace();
            throw AppException.ofInternal(ResponseEnum.COMMTY_USER_INFO_ERROR);
        }
        return userVO;
    }

    @Override
    public Long searchUserByAccount(String account) {
        LambdaQueryWrapper<Account> wrapper = new LambdaQueryWrapper<Account>();
        wrapper.and(or -> or
                .eq(Account::getPhone, account)
                .or()
                .eq(Account::getEmail, account)
        )
                .eq(Account::getAccountType, AccountTypeEnum.USER.getCode())
                .eq(Account::getStatus, 0);
        Account accountUser = accountService.getOne(wrapper);
        if (ObjectUtil.isNull(accountUser)) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_USER_NOT_EXIST);
        }
        if (ObjectUtil.equal(accountUser.getId(), StpUtil.getLoginIdAsLong())) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_NOT_SELF_ERROR);
        }
        return accountUser.getId();
    }

    @Override
    public CommtySearchUserVO queryUserInfo(Long accountId){
        Long currentUserId = StpUtil.getLoginIdAsLong();
        CommtySearchUserDTO dto = commtyUserMapper.searchUserByAccount(currentUserId, accountId);
        if (ObjectUtil.isNotNull(dto)) {
            // 判断是否好友关系
            if (ObjectUtil.isNotNull(dto.getTargetId())){
                dto.setIsFriend(Boolean.TRUE);
                dto.setIsApply(Boolean.TRUE);
            } else if (!ObjectUtil.equal(accountId, currentUserId)){// 非自己
                dto.setIsFriend(Boolean.FALSE);
                // 查询是否已被申请
                LambdaQueryWrapper<CommtyApplys> queryWrapper = new LambdaQueryWrapper<CommtyApplys>();
                queryWrapper
                        .eq(CommtyApplys::getTargetId, currentUserId)
                        .eq(CommtyApplys::getFromId, accountId)
                        //未通过申请的
                        .in(CommtyApplys::getStatus, 2,3);
                CommtyApplys apply = commtyApplysService.getOne(queryWrapper);
                dto.setIsApply(ObjectUtil.isNotNull(apply));
                //如果是查看状态，标记为3
                if (ObjectUtil.isNotNull(apply) && ObjectUtil.equal(apply.getStatus(), 2)) {
                    apply.setStatus(3);
                    commtyApplysService.updateById(apply);
                }
            }
            dto.setFileUrl(String.join("/",rongCloudUtil.getAccessPoint(),dto.getFileUrl()));
        } else {
            throw AppException.ofInternal(ResponseEnum.COMMTY_USER_LOGOFF);
        }
        CommtySearchUserVO vo = new CommtySearchUserVO();
        BeanUtils.copyProperties(dto, vo);
        return vo;
    }

    @Override
    public CommtySearchAddrBookUserVO searchUserByName(String userName) {
        Long currentUserId = StpUtil.getLoginIdAsLong();
        CommtySearchAddrBookUserVO vo = new CommtySearchAddrBookUserVO();
        List<CompletableFuture> futures = new ArrayList<>(2);
        futures.add(CompletableFuture.runAsync(() -> {
                    List<CommtySearchUser> userList = commtyFriendshipMapper.queryUserByName(userName, currentUserId);
                    if (CollUtil.isNotEmpty(userList)) {
                        userList.forEach(user -> {
                            user.setFileUrl(String.join("/",rongCloudUtil.getAccessPoint(),user.getFileUrl()));
                        });
                    }
                    vo.setUserList(userList);
                },threadPoolTaskExecutor));
        // 获取用户群列表
        futures.add(CompletableFuture.runAsync(() -> {
            List<CommtyGroup> groupList = commtyGroupMapper.queryJoinedGroupList(currentUserId);
            if (CollUtil.isNotEmpty(groupList)) {
                // 排除未公开的群
                Map<Long, CommtyGroup> groupMap = groupList.stream()
                        //过滤掉非公开群
                        .collect(Collectors.toMap(CommtyGroup::getId, group -> group));
                if (CollUtil.isNotEmpty(groupMap)) {
                    List<CommtySearchGroupUser> groupUserList = commtyGroupMembersMapper.queryUserByName(userName,currentUserId, groupMap.keySet());
                    Map<Integer, CommtyClassifyDTO> classifyMap = commtyClassifyService.classifyList(true).stream().collect(Collectors.toMap(CommtyClassifyDTO::getType, c -> c));
                    if (CollUtil.isNotEmpty(groupUserList)) {
                        groupUserList.forEach(g -> {
                            CommtyGroup group = groupMap.get(g.getGroupId());
                            g.setGroupName(group.getName());
                            g.setGroupType(group.getGroupType());
                            g.setFileUrl(classifyMap.get(g.getGroupType()).getChatFileUrl());
                        });
                        vo.setGroupList(groupUserList);
                    }
                }
            }
        },threadPoolTaskExecutor));
        CompletableFuture<Void> all = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
        all.join();
        return vo;
    }
}
