package com.zynn.mrpanda.dao.mapper;

import com.zynn.mrpanda.model.entity.AccountCancelLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author caibq
 * @date 2025/7/18
 * @description:
 */
@Mapper
public interface AccountCancelLogMapper {

    @Insert("INSERT INTO zynn_account_cancel_log(account_id, reason, cancel_time) VALUES(#{accountId}, #{reason}, NOW())")
    int insert(AccountCancelLog log);

}
