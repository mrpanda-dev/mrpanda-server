package com.zynn.mrpanda.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.zynn.mrpanda.common.consts.CommtyConsts;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.util.MessageUtil;
import com.zynn.mrpanda.common.util.RongCloudUtil;
import com.zynn.mrpanda.dao.mapper.CommtyApplysMapper;
import com.zynn.mrpanda.model.entity.CommtyFriendship;
import com.zynn.mrpanda.dao.mapper.CommtyFriendshipMapper;
import com.zynn.mrpanda.model.entity.User;
import com.zynn.mrpanda.service.CommtyFriendshipService;
import com.zynn.mrpanda.model.dto.CommtyFriendshipDTO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.hutool.core.collection.CollUtil;
import com.zynn.mrpanda.service.UserService;
import io.rong.models.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import com.zynn.mrpanda.model.param.commtyfriendship.CommtyFriendshipUpdateParam;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * 社区聊天-好友关系表 服务实现类
 *
 * @author xingweilei
 * @since 2025-06-23
 */
@Slf4j
@Service
public class CommtyFriendshipServiceImpl extends ServiceImpl<CommtyFriendshipMapper, CommtyFriendship> implements CommtyFriendshipService {

    @Resource
    private CommtyFriendshipMapper commtyFriendshipMapper;
    @Resource
    private UserService userService;
    @Resource
    private RongCloudUtil rongCloudUtil;
    @Resource
    private CommtyApplysMapper commtyApplysMapper;


    /**
     * 好友设置
     * @param param
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean update(CommtyFriendshipUpdateParam param) {
        /*
        1、查询是否是好友关系
        2、调用融云接口
        3、更新数据库
         */
        Long accountId = StpUtil.getLoginIdAsLong();
        CommtyFriendship friendship = lambdaQuery()
                .eq(CommtyFriendship::getFromId, accountId)
                .eq(CommtyFriendship::getTargetId, param.getTargetId())
                .one();
        if (ObjectUtil.isNotNull(param.getNickName())) {
            if (ObjectUtil.isNull(friendship)) {
                throw AppException.ofInternal(ResponseEnum.COMMTY_NOT_FRIEND_ERROR);
            }
            friendship.setNickName(param.getNickName());
            // 备注为空，则使用用户昵称
            if (ObjectUtil.isEmpty(param.getNickName())) {
                friendship.setNickName(null);
                LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(User::getAccountId, param.getTargetId());
                User user = userService.getOne(wrapper);
                param.setNickName(user.getNickname());
            }
            updateById(friendship);
            // 如果使用信息托管的话，推送融云
            try {
                ResponseResult result = rongCloudUtil.setFriendProfile(accountId, param.getTargetId(), param.getNickName());
                log.info("设置好友备注结果：{}", result);
                Assert.isTrue(result.getCode() == 200);
            } catch (Exception e) {
                e.printStackTrace();
                throw AppException.ofInternal(ResponseEnum.BUSINESS_FAIL);
            }
            return Boolean.TRUE;
        }
        if (ObjectUtil.isNotNull(param.getDontDisturb())) {
            if (ObjectUtil.isNotNull(friendship)) {
                friendship.setDontDisturb(param.getDontDisturb());
                updateById(friendship);
            }
            // 调用融云接口-设置会话免打扰
            try {
                ResponseResult result = rongCloudUtil.setPriveteConversationDontDisturb(accountId, param.getTargetId(), param.getDontDisturb());
                log.info("设置会话免打扰异常：{}", result);
                Assert.isTrue(result.getCode() == 200);
            } catch (Exception e) {
                e.printStackTrace();
                throw AppException.ofInternal(ResponseEnum.BUSINESS_FAIL);
            }
            return Boolean.TRUE;
        }
        if (ObjectUtil.isNotNull(param.getIsTop())) {
            if (ObjectUtil.isNotNull(friendship)) {
                friendship.setIsTop(param.getIsTop());
                updateById(friendship);
            }
            // 调用融云接口-设置会话置顶
            try {
                ResponseResult result = rongCloudUtil.setPriveteConversationTop(accountId, param.getTargetId(), param.getIsTop());
                log.info("设置会话置顶异常：{}", result);
                Assert.isTrue(result.getCode() == 200);
            } catch (Exception e) {
                e.printStackTrace();
                throw AppException.ofInternal(ResponseEnum.BUSINESS_FAIL);
            }
        }
        return Boolean.TRUE;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String delete(Long targetId) {
        Long accountId = StpUtil.getLoginIdAsLong();
        /*
        0、先判断是否是好友
        1、删除数据库记录：申请记录、好友关系
        2、调用融云接口
         */
        CommtyFriendship friendship = lambdaQuery()
                .eq(CommtyFriendship::getFromId, accountId)
                .eq(CommtyFriendship::getTargetId, targetId)
                .one();
        if (ObjectUtil.isNull(friendship)) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_NOT_FRIEND_ERROR);
        }
        LambdaQueryWrapper<CommtyFriendship> friendshipWrapper = new LambdaQueryWrapper<>();
        friendshipWrapper
                .or(and -> and
                        .eq(CommtyFriendship::getFromId, accountId)
                        .eq(CommtyFriendship::getTargetId, targetId)
                )
                .or(and -> and
                        .eq(CommtyFriendship::getFromId, targetId)
                        .eq(CommtyFriendship::getTargetId, accountId)
                );
        remove(friendshipWrapper);
        commtyApplysMapper.removeApply(accountId,targetId);
        //使用融云托管好友关系，需调用相关接口
        try {
            // 使用融云IM维护好友关系
            ResponseResult responseResult = rongCloudUtil.delFriend(accountId, targetId);
            log.info("删除好友关系异常：{}", responseResult);
            Assert.isTrue(responseResult.getCode() == 200);
        } catch (Exception e) {
            e.printStackTrace();
            throw AppException.ofInternal(ResponseEnum.COMMTY_DEL_FRIEND_ERROR);
        }
        return MessageUtil.getMessage(CommtyConsts.HAS_DELETE_FRIEND);
    }


    @Override
    public List<CommtyFriendshipDTO> queryList() {
        Long accountId = StpUtil.getLoginIdAsLong();
        List<CommtyFriendshipDTO> dtos = commtyFriendshipMapper.queryList(accountId);
        if (CollUtil.isNotEmpty(dtos)){
            dtos.forEach(dto -> {
                dto.setFileUrl(String.join("/",rongCloudUtil.getAccessPoint(),dto.getFileUrl()));
            });
        }
        return dtos;
    }

    /**
     * 保存好友关系
     * @param fromId
     * @param targetId
     * @param nickName
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean saveFriendship(Long fromId, Long targetId, String nickName, String extra) {
        List<CommtyFriendship> list = new ArrayList<>();
        CommtyFriendship fromUser = new CommtyFriendship();
        fromUser.setFromId(fromId);
        fromUser.setTargetId(targetId);
        fromUser.setNickName(nickName);
        String pushNickName = nickName;
        if (ObjectUtil.isEmpty(nickName)) {
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getAccountId, targetId);
            User user = userService.getOne(wrapper);
            fromUser.setNickName(null);
            pushNickName = user.getNickname();
        }
        list.add(fromUser);
        // 查询当前人的昵称
//        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
//        wrapper.eq(User::getAccountId, fromId);
//        User user = userService.getOne(wrapper);
        CommtyFriendship targetUser = new CommtyFriendship();
        targetUser.setFromId(targetId);
        targetUser.setTargetId(fromId);
//        targetUser.setNickName(user.getNickname());
        list.add(targetUser);
        try {
            // 使用融云IM维护好友关系
            ResponseResult responseResult = rongCloudUtil.addFriend(fromId, targetId, extra);
            if (responseResult.code != 200) {
                log.error("添加好友关系异常：{}", responseResult);
                throw AppException.ofInternal(ResponseEnum.COMMTY_FRIEND_APPLY_ERROR);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw AppException.ofInternal(ResponseEnum.COMMTY_FRIEND_APPLY_ERROR);
        }
        //使用融云IM维护好友关系
        try {
            ResponseResult result = rongCloudUtil.setFriendProfile(fromId, targetId, pushNickName);
            log.info("设置好友备注异常：{}", result);
            Assert.isTrue(result.getCode() == 200);
        } catch (Exception e) {
            e.printStackTrace();
            throw AppException.ofInternal(ResponseEnum.BUSINESS_FAIL);
        }
        return saveBatch(list);
    }

    @Override
    public Boolean queryIsFriend(Long targetId) {
        Long accountId = StpUtil.getLoginIdAsLong();
        CommtyFriendship commtyFriendship = lambdaQuery()
                .eq(CommtyFriendship::getFromId, accountId)
                .eq(CommtyFriendship::getTargetId, targetId)
                .one();
        if (ObjectUtil.isNull(commtyFriendship)) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }
}
