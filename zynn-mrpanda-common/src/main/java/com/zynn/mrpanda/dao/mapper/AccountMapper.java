package com.zynn.mrpanda.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.entity.Account;
import org.apache.ibatis.annotations.Mapper;

/**
 * 账户统一管理表 Mapper 接口
 *
 */
@Mapper
public interface AccountMapper extends BaseMapper<Account> {

} 