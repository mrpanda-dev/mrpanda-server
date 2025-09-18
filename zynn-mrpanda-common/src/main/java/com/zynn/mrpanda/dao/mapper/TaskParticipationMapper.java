package com.zynn.mrpanda.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zynn.mrpanda.model.entity.TaskParticipation;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.data.repository.query.Param;

/**
 * 任务参与记录表 Mapper 接口

 */
@Mapper
public interface TaskParticipationMapper extends BaseMapper<TaskParticipation> {


    TaskParticipation selectUserMerchantTask(@Param("userId") Long userId,@Param("merchantId")  Long merchantId);
}