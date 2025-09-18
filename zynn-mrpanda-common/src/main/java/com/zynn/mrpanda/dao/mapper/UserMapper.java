package com.zynn.mrpanda.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.dto.UserCommonDTO;
import com.zynn.mrpanda.model.entity.User;

import java.util.Collection;
import java.util.List;

/**
 * 人员表 Mapper 接口
 *
 */
public interface UserMapper extends BaseMapper<User> {

    List<UserCommonDTO> getCommonUser(Collection<Long> ids);

}
