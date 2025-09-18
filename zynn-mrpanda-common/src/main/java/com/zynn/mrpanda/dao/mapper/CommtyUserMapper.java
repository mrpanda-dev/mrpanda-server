package com.zynn.mrpanda.dao.mapper;

import com.zynn.mrpanda.model.dto.CommUserInfoDTO;
import com.zynn.mrpanda.model.dto.CommtySearchUserDTO;
import com.zynn.mrpanda.model.entity.CommtyUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * 社区聊天-个人信息表 Mapper 接口
 *
 * @author xingweilei
 * @since 2025-06-23
 */
public interface CommtyUserMapper extends BaseMapper<CommtyUser> {

    /**
     * 获取用户信息
     *
     * @param accountId
     * @return CommUserInfoDTO
     */
    CommUserInfoDTO getCommUserInfoDTO(@Param("accountId") Long accountId);

    CommtySearchUserDTO searchUserByAccount(@Param("currentUserId") Long currentUserId, @Param("accountId") Long accountId);

    List<CommtySearchUserDTO> searchUserByAccountIds(@Param("currentUserId") Long currentUserId, @Param("userIds") List<Long> userIds);
}
