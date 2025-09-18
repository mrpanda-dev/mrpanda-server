package com.zynn.mrpanda.service;

import com.zynn.mrpanda.model.entity.CommtyUser;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.vo.CommtySearchAddrBookUserVO;
import com.zynn.mrpanda.model.vo.CommtySearchUserVO;
import com.zynn.mrpanda.model.vo.CommtyUserVO;

/**
 * 社区聊天-个人信息表 服务类
 *
 * @author xingweilei
 * @since 2025-06-23
 */
public interface CommtyUserService extends IService<CommtyUser> {

    CommtyUserVO queryExtend(Long accountId);

    Long searchUserByAccount(String account);

    CommtySearchUserVO queryUserInfo(Long accountId);

    CommtySearchAddrBookUserVO searchUserByName(String userName);
}
