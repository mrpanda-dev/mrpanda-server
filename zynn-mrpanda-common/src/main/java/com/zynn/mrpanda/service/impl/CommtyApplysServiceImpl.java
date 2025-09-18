package com.zynn.mrpanda.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.ObjectUtil;
import com.zynn.mrpanda.common.consts.CommtyConsts;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.util.MessageUtil;
import com.zynn.mrpanda.common.util.RongCloudUtil;
import com.zynn.mrpanda.model.entity.CommtyApplys;
import com.zynn.mrpanda.dao.mapper.CommtyApplysMapper;
import com.zynn.mrpanda.model.entity.User;
import com.zynn.mrpanda.service.CommtyApplysService;
import com.zynn.mrpanda.model.dto.CommtyApplysDTO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.zynn.mrpanda.service.CommtyFriendshipService;
import com.zynn.mrpanda.service.UserService;
import io.rong.messages.CmdMsgMessage;
import io.rong.models.response.MessageResult;
import io.rong.models.response.ResponseResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;
import com.zynn.mrpanda.model.param.commtyapplys.CommtyApplysSaveParam;
import com.zynn.mrpanda.model.param.commtyapplys.CommtyApplysUpdateParam;
import com.zynn.mrpanda.model.param.commtyapplys.CommtyApplysListPageParam;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * 社区聊天-好友申请记录表 服务实现类
 *
 * @author xingweilei
 * @since 2025-06-23
 */
@Slf4j
@Service
public class CommtyApplysServiceImpl extends ServiceImpl<CommtyApplysMapper, CommtyApplys> implements CommtyApplysService {

    @Autowired
    private CommtyApplysMapper commtyApplysMapper;
    @Resource
    private RongCloudUtil rongCloudUtil;
    @Resource
    private CommtyFriendshipService commtyFriendshipService;
    @Resource
    private UserService userService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String save(CommtyApplysSaveParam param) {
        //判断是否已经申请过了。
        CommtyApplys hasApply = lambdaQuery()
                .or(and -> and
                        .eq(CommtyApplys::getFromId, param.getFromId())
                        .eq(CommtyApplys::getTargetId, param.getTargetId())
                )
                .or(and -> and
                        .eq(CommtyApplys::getFromId, param.getTargetId())
                        .eq(CommtyApplys::getTargetId, param.getFromId())
                )
                .one();
        if (ObjectUtil.isNotNull(hasApply)) {
            if (ObjectUtil.equal(hasApply.getFromId(), param.getFromId())) {
                throw AppException.ofInternal(ResponseEnum.COMMTY_HAS_SEND_ERROR);
            }
            throw AppException.ofInternal(ResponseEnum.COMMTY_HAS_FRIEND_APPLY_ERROR);
        }
        CommtyApplys fromUser = new CommtyApplys();
        BeanUtil.copyProperties(param, fromUser);
        fromUser.setCreateTime(LocalDateTime.now());
        fromUser.setUpdateTime(LocalDateTime.now());
        save(fromUser);
        try {
            //发送添加好友通知
//            ContactNtfMessage contactNtfMessage = new ContactNtfMessage("Request", param.getExtra(), fromUser.getFromId().toString(), fromUser.getTargetId().toString(), "");
            User user = userService.getOne(new LambdaQueryWrapper<User>().eq(User::getAccountId, param.getFromId()));
            // 使用信令类消息
            CmdMsgMessage cmdMsgMessage = new CmdMsgMessage("AddFriend", MessageUtil.getMessage(CommtyConsts.ADD_FRIEND_NOTICE_FORMAT, user.getNickname()));
            MessageResult messageResult = rongCloudUtil.sendPrivateMessage(fromUser.getFromId(), fromUser.getTargetId(), cmdMsgMessage);
            if (messageResult.code != 200) {
                log.error("发送添加好友消息异常：{}", messageResult);
                throw AppException.ofInternal(ResponseEnum.COMMTY_FRIEND_APPLY_ERROR);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw AppException.ofInternal(ResponseEnum.COMMTY_FRIEND_APPLY_ERROR);
        }
        return MessageUtil.getMessage(CommtyConsts.HAS_BEEN_SENT);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public String update(CommtyApplysUpdateParam param) {
        /*
            0、根据status判断操作
            1、修改申请记录
            2、添加好友关系
         */
        Long accountId = StpUtil.getLoginIdAsLong();
        // 获取申请记录
        CommtyApplys commtyApplys = lambdaQuery()
                .or(and -> and
                        .eq(CommtyApplys::getFromId, accountId)
                        .eq(CommtyApplys::getTargetId, param.getTargetId())
                )
                .or(and -> and
                        .eq(CommtyApplys::getFromId, param.getTargetId())
                        .eq(CommtyApplys::getTargetId, accountId)
                ).one();
        if (ObjectUtil.isNull(commtyApplys)) {
            throw AppException.ofInternal(ResponseEnum.COMMTY_NOT_EXSIST_FRIEND_APPLY_ERROR);
        }
        if (ObjectUtil.equal(commtyApplys.getStatus(), 1)) {
            return MessageUtil.getMessage(CommtyConsts.HAS_BE_FRIEND);
        }
        // 通过申请
        commtyApplys.setStatus(1);
        commtyApplys.setUpdateTime(LocalDateTime.now());
        updateById(commtyApplys);
        // 关联好友关系
        commtyFriendshipService.saveFriendship(accountId, param.getTargetId(), param.getNickName(), commtyApplys.getExtra());
        return MessageUtil.getMessage(CommtyConsts.HAS_BE_FRIEND);
    }

    @Override
    public Boolean delete(Long id) {
        return removeById(id);
    }

    @Override
    public Page<CommtyApplysDTO> listPage(CommtyApplysListPageParam param) {
        Page<CommtyApplys> page = new Page<>(param.getPageNum(), param.getPageSize());
        LambdaQueryWrapper<CommtyApplys> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommtyApplys::getFromId, param.getFromId())
                .orderByDesc(CommtyApplys::getCreateTime);
        page(page, wrapper);
        if (CollUtil.isEmpty(page.getRecords())) {
            return null;
        }
        List<CommtyApplysDTO> dtos = BeanUtil.copyToList(page.getRecords(), CommtyApplysDTO.class);

        Page<CommtyApplysDTO> result = new Page<>();
        result.setRecords(dtos);
        result.setTotal(page.getTotal());
        return result;
    }

    @Override
    public List<CommtyApplysDTO> queryApplyInfo() {
        Long accountId = StpUtil.getLoginIdAsLong();
        List<CommtyApplysDTO> list = commtyApplysMapper.queryApplyInfo(accountId);
        List<CommtyApplysDTO> dtos = BeanUtil.copyToList(list, CommtyApplysDTO.class);
        if (CollUtil.isNotEmpty(dtos)) {
            dtos.forEach(dto -> {
                // 本人申请记录
                if (ObjectUtil.equal(dto.getStatus(), 2) && ObjectUtil.equal(dto.getFromId(), accountId)) {
                    dto.setStatus(3);
                }
                dto.setFileUrl(String.join("/",rongCloudUtil.getAccessPoint(),dto.getFileUrl()));
            });
        }
        return dtos;
    }

    /**
     * 查询是否已申请或被申请为好友
     * @param targetId
     * @return
     */
    @Override
    public Boolean queryIsApply(Long targetId) {
        Long accountId = StpUtil.getLoginIdAsLong();
        // 获取申请记录
        CommtyApplys commtyApplys = lambdaQuery()
                .or(and -> and
                        .eq(CommtyApplys::getFromId, accountId)
                        .eq(CommtyApplys::getTargetId, targetId)
                )
                .or(and -> and
                        .eq(CommtyApplys::getFromId, targetId)
                        .eq(CommtyApplys::getTargetId, accountId)
                ).one();
        if (ObjectUtil.isNotNull(commtyApplys)) {
            if (ObjectUtil.equal(commtyApplys.getFromId(), accountId)) {
                throw AppException.ofInternal(ResponseEnum.COMMTY_HAS_SEND_ERROR);
            }
            throw AppException.ofInternal(ResponseEnum.COMMTY_HAS_FRIEND_APPLY_ERROR);
        }
        return Boolean.FALSE;
    }
}
