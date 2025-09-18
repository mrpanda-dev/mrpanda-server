package com.zynn.mrpanda.common.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.zynn.mrpanda.common.config.RongYunProperties;
import com.zynn.mrpanda.common.consts.CommtyConsts;
import com.zynn.mrpanda.model.param.commtygroup.CommtyGroupSaveParam;
import com.zynn.mrpanda.model.param.commtygroupmembers.CommtyGroupMembersUpdateParam;
import io.rong.RongCloud;
import io.rong.messages.CmdMsgMessage;
import io.rong.messages.GroupNotificationMessage;
import io.rong.messages.TxtMessage;
import io.rong.models.Result;
import io.rong.models.conversation.ConversationModel;
import io.rong.models.conversation.ConversationSetTopModel;
import io.rong.models.message.GroupMessage;
import io.rong.models.message.PrivateMessage;
import io.rong.models.message.UltraGroupMessage;
import io.rong.models.profile.*;
import io.rong.models.response.MessageResult;
import io.rong.models.response.ResponseResult;
import io.rong.models.response.TokenResult;
import io.rong.models.ultragroup.UltraGroupModel;
import io.rong.models.user.UserModel;
import io.rong.util.CodeUtil;
import jodd.util.StringUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description:
 * @Author: XingWeiLei
 */
@Component
public class RongCloudUtil {

    @Value("${huawei.obs.access-point:xxxxxxx}")
    private String accessPoint;

    @Resource
    private RongYunProperties rongYunProperties;

    private RongCloud RONG_CLOUD = null;

    private RongCloud getRongCloud() {
        if (RONG_CLOUD == null) {
            RONG_CLOUD = RongCloud.getInstance(rongYunProperties.getAppKey(), rongYunProperties.getAppSecret(), rongYunProperties.getMasterUrl(), rongYunProperties.getSpareUrl());
        }
        return RONG_CLOUD;
    }

    public String getAccessPoint() {
        return accessPoint;
    }

    /**
     * 获取用户token
     * @param userId
     * @param name
     * @param portrait
     * @return
     */
    public TokenResult getToken(String userId, String name, String portrait) throws Exception {
        return getRongCloud().user.register(new UserModel(userId, name, StringUtil.isNotBlank(portrait) ? accessPoint+"/"+portrait :portrait));
    }

    /**
     * 发送单聊消息
     * @param fromUserId
     * @param toUserId
     * @param msg
     * @return
     * @throws Exception
     */
    public MessageResult sendPrivateMessage(Long fromUserId, Long toUserId, CmdMsgMessage msg) throws Exception {
        PrivateMessage message = new PrivateMessage()
                .setSenderId(fromUserId.toString())
                .setTargetId(new String[]{toUserId.toString()})
                .setObjectName(msg.getType())
                .setContent(msg)
                .setPushContent(msg.getData())
                ;
        return getRongCloud().message.msgPrivate.send(message);
    }

    /**
     * 发送群通知消息
     * @param fromUserId
     * @param toGroupIds
     * @param msg
     * @return
     * @throws Exception
     */
    public MessageResult sendGroupNtfMessage(Long fromUserId, String[] toGroupIds, GroupNotificationMessage msg) throws Exception {
        GroupMessage groupMessage = new GroupMessage()
                .setSenderId(fromUserId.toString())
                .setTargetId(toGroupIds)
                .setObjectName(msg.getType())
                .setContent(msg)
                .setPushContent(MessageUtil.getMessage(CommtyConsts.GROUP_NFT_NOTICE_FORMAT, msg.getMessage(), msg.getData().getOrDefault("targetGroupName","")))
                .setIsIncludeSender(1)
                .setIsPersisted(1)
                ;
        return getRongCloud().message.group.send(groupMessage);
    }

    /**
     * 发送群文字消息
     * @param fromUserId
     * @param toGroupIds
     * @param msg
     * @return
     * @throws Exception
     */
    public MessageResult sendGroupTxtMessage(Long fromUserId, String[] toGroupIds, TxtMessage msg) throws Exception {
        // 超级群
        if (ObjectUtil.equal(toGroupIds[0], "1")) {
            return ultraGroupMessage(fromUserId, toGroupIds, msg);
        }
        // 普通群消息
        GroupMessage groupMessage = new GroupMessage()
                .setSenderId(fromUserId.toString())
                .setTargetId(toGroupIds)
                .setObjectName(msg.getType())
                .setContent(msg)
                .setPushContent(msg.getExtra())
                .setIsIncludeSender(1)
                .setIsPersisted(1)
                ;
        return getRongCloud().message.group.send(groupMessage);
    }

    /**
     * 发送超级群文字消息
     * @param fromUserId
     * @param toGroupIds
     * @param msg
     * @return
     * @throws Exception
     */
    private MessageResult ultraGroupMessage(Long fromUserId, String[] toGroupIds, TxtMessage msg) throws Exception {
        UltraGroupMessage groupMessage = new UltraGroupMessage()
                .setSenderId(fromUserId.toString())
                .setTargetId(toGroupIds)
                .setObjectName(msg.getType())
                .setContent(msg)
                .setPushContent(msg.getExtra())
                .setIsPersisted(1)
                ;
        return getRongCloud().message.ultraGroup.send(groupMessage);
    }

    /**
     * 设置单聊会话免打扰
     * @param userId
     * @param targetId
     * @param dontDisturb
     * @return
     * @throws Exception
     */
    public ResponseResult setPriveteConversationDontDisturb(Long userId, Long targetId, boolean dontDisturb) throws Exception {
        return setConversationDontDisturb(CodeUtil.ConversationType.PRIVATE.getName(), userId, targetId, dontDisturb);
    }

    /**
     * 设置群聊会话免打扰
     * @param userId
     * @param targetId
     * @param dontDisturb
     * @return
     * @throws Exception
     */
    public ResponseResult setGroupConversationDontDisturb(Long userId, Long targetId, boolean dontDisturb) throws Exception {
        // 超级群免打扰&普通群免打扰
        return setConversationDontDisturb(ObjectUtil.equal(targetId,1L) ? "10" : CodeUtil.ConversationType.GROUP.getName(), userId, targetId, dontDisturb);
    }
    private ResponseResult setConversationDontDisturb(String conversationType, Long userId, Long targetId, boolean dontDisturb) throws Exception {
        ConversationModel conversation = new ConversationModel()
                .setType(conversationType)
                .setUserId(userId.toString())
                .setTargetId(targetId.toString())
                .setUnpushLevel(dontDisturb ? 5 : 0);
        if (ObjectUtil.equals(conversationType,"10")) {
            conversation.setBusChannel("RCDefault");
        }
        ResponseResult result = dontDisturb ? getRongCloud().conversation.mute(conversation) : getRongCloud().conversation.unMute(conversation);
        return result;
    }

    /**
     * 设置单聊会话置顶
     * @param userId
     * @param targetId
     * @param isTop
     * @return
     * @throws Exception
     */
    public ResponseResult setPriveteConversationTop(Long userId, Long targetId, boolean isTop) throws Exception {
        return setConversationTop(CodeUtil.ConversationType.PRIVATE.getName(), userId, targetId, isTop);
    }

    /**
     * 设置群聊会话置顶
     * @param userId
     * @param targetId
     * @param isTop
     * @return
     * @throws Exception
     */
    public ResponseResult setGroupConversationTop(Long userId, Long targetId, boolean isTop) throws Exception {
        return setConversationTop(CodeUtil.ConversationType.GROUP.getName(), userId, targetId, isTop);
    }

    private ResponseResult setConversationTop(String type, Long userId, Long targetId, boolean isTop) throws Exception {
        ConversationSetTopModel conversation = new ConversationSetTopModel()
                .setSetTop(isTop)
                .setConversationType(Integer.valueOf(type))
                .setUserId(userId.toString())
                .setTargetId(targetId.toString());
        return getRongCloud().conversation.setTop(conversation);
    }

    /**
     * 解散群组
     * @param groupId
     * @return
     * @throws Exception
     */
    public ResponseResult dismissGroup(Long groupId) throws Exception {
        return getRongCloud().entrustGroup.dismiss(groupId.toString());
    }

    /**
     * 加入群组
     * @param memberIds
     * @param groupId
     * @param isUltragroup
     * @return
     * @throws Exception
     */
    public Result joinGroup(Set<Long> memberIds, Long groupId, Boolean isUltragroup) throws Exception {
        // 区分超级群和普通群
        if (isUltragroup) {
            UltraGroupModel ultraGroupModel= new UltraGroupModel()
                    .setId(groupId.toString())
                    .setUserId(memberIds.toArray()[0].toString());
            return getRongCloud().ultraGroup.join(ultraGroupModel);
        } else {
            List<String> memberIdsStr = memberIds.stream().map(Object::toString).collect(Collectors.toList());
            return getRongCloud().entrustGroup.join(groupId.toString(), String.join(",", memberIdsStr));
        }
    }

    /**
     * 踢出群
     * @param memberIds
     * @param groupId
     * @return
     * @throws Exception
     */
    public Result kickOutGroup(Set<Long> memberIds, Long groupId) throws Exception {
        // 退出官方群
        if (ObjectUtil.equal(groupId, 1L)) {
            UltraGroupModel ultraGroupModel= new UltraGroupModel()
                    .setId(groupId.toString())
                    .setUserId(memberIds.toArray()[0].toString());
            return getRongCloud().ultraGroup.quit(ultraGroupModel);
        }
        // 退出/踢出普通群
        List<String> memberIdsStr = memberIds.stream().map(Object::toString).collect(Collectors.toList());
        KickOutEntrustGroupModel params = new KickOutEntrustGroupModel();
        params.setGroupId(groupId.toString());
        //是否同时移除群成员禁言状态
        params.setIsDelBan(1);
        //是否移除特别关注群成员
        params.setIsDelFollowed(1);
        // 是否同时移除群禁言白名单
        params.setIsDelWhite(1);
        params.setUserIds(new String[]{String.join(",", memberIdsStr)});
        return getRongCloud().entrustGroup.kickOut(params);
    }

    /**
     * 修改群组备注名
     * @param accountId
     * @param groupId
     * @param notes
     * @return
     */
    public ResponseResult updateGroupRemarkName(Long accountId, Long groupId, String notes) throws Exception {
        ResponseResult responseResult = null;
        if (ObjectUtil.isNotEmpty(notes)) {
            GroupRemarkNameModel remarkNameModel = new GroupRemarkNameModel();
            remarkNameModel.setGroupId(groupId.toString());
            remarkNameModel.setUserId(accountId.toString());
            remarkNameModel.setRemarkName(notes);
            responseResult = getRongCloud().entrustGroup.setRemarkName(remarkNameModel);
        } else {
            responseResult = getRongCloud().entrustGroup.delRemarkName(groupId.toString(), accountId.toString());
        }
        return responseResult;
    }

    /**
     * 创建群，群信息托管在融云
     * @param groupId
     * @param accountId
     * @param param
     * @param roundFileUrl
     * @return
     */
    public ResponseResult createGroup(Long groupId, Long accountId, CommtyGroupSaveParam param, String roundFileUrl) throws Exception {
        CreateEntrustGroupModel groupModel = new CreateEntrustGroupModel();
        // 群组基本信息, 为 JSON 格式，
        Map<String, String> groupProfile = new HashMap<>();
        groupProfile.put("portraitUrl", roundFileUrl);
        // 群组权限信息
        Map<String, Integer> permissions = new HashMap<>();
        // 加入群权限：0：需要群主验证（默认）、1：不用验证、2：群管理员或群主验证、3： 不允许任何人加入
        permissions.put("joinPerm", 1);
        // 群成员邀请权限：0：群主（默认）、1：群主+群管理员、2：所有人
        permissions.put("memInvitePerm", 2);

        groupModel.setGroupId(groupId.toString())
                .setName(param.getName())
                .setOwner(accountId.toString())
                .setGroupProfile(groupProfile)
                .setPermissions(permissions);
        // 创建群时添加群成员
        if (CollUtil.isNotEmpty(param.getMemberIds())) {
            List<String> memberIds = param.getMemberIds().stream().map(Object::toString).collect(Collectors.toList());
            groupModel.setUserIds(new String[]{String.join(",", memberIds)});
        }
        return getRongCloud().entrustGroup.create(groupModel);
    }

    /**
     * 主动退出群
     * @param accountId
     * @param groupId
     * @return
     */
    public Result quitGroup(Long accountId, Long groupId) throws Exception {
        // 退出官方群
        if (ObjectUtil.equal(groupId, 1L)) {
            UltraGroupModel ultraGroupModel= new UltraGroupModel()
                    .setId(groupId.toString())
                    .setUserId(accountId.toString());
            return getRongCloud().ultraGroup.quit(ultraGroupModel);
        }
        QuitEntrustGroupModel params = new QuitEntrustGroupModel()
                .setGroupId(groupId.toString())
                .setUserIds(new String[]{accountId.toString()});
        return getRongCloud().entrustGroup.quit(params);
    }

    /**
     * 添加好友关系
     * @param fromId
     * @param targetId
     * @param extra 好友申请的附加信息，不可超过128字符
     * @return
     * @throws Exception
     */
    public ResponseResult addFriend(Long fromId, Long targetId, String extra) throws Exception {
        FriendModel friendModel = new FriendModel();
        friendModel.setUserId(fromId.toString());
        friendModel.setTargetId(targetId.toString());
        // 添加类型: 1:根据目标用户设置的添加好友验证等级添加好友(默认)；2:直接添加为好友:不需要经过目标用户同意
        friendModel.setOptType(2);
        if (ObjectUtil.isNotEmpty(extra)) {
            friendModel.setExtra(extra);
        }
        return getRongCloud().friend.add(friendModel);
    }

    /**
     * 解除好友关系
     * @param fromId
     * @param targetId
     * @return
     * @throws Exception
     */
    public ResponseResult delFriend(Long fromId, Long targetId) throws Exception {
        return getRongCloud().friend.delete(fromId.toString(), targetId.toString());
    }

    /**
     * 設置好友屬性
     * @param accountId
     * @param targetId
     * @param nickName
     * @return
     * @throws Exception
     */
    public ResponseResult setFriendProfile(Long accountId, Long targetId, String nickName) throws Exception {
        FriendProfileModel friendProfileModel = new FriendProfileModel();
        friendProfileModel.setUserId(accountId.toString());
        friendProfileModel.setTargetId(targetId.toString());
        friendProfileModel.setRemarkName(nickName);
        return getRongCloud().friend.setProfile(friendProfileModel);
    }

    /**
     * 修改群信息
     * @param param
     * @return
     * @throws Exception
     */
    public ResponseResult updateGroupProfile(CommtyGroupMembersUpdateParam param) throws Exception {
        EntrustGroupModel groupModel = new EntrustGroupModel();
        Map<String, String> groupProfile = new HashMap<>();
        if (ObjectUtil.isNotEmpty(param.getNotice())) {
            groupProfile.put("announcement", param.getNotice());
        }
        if (ObjectUtil.isNotEmpty(param.getName())) {
            groupProfile.put("name", param.getName());
        }
        groupModel.setGroupId(param.getGroupId().toString())
                .setGroupProfile(groupProfile);

        return getRongCloud().entrustGroup.updateProfile(groupModel);
    }
}
