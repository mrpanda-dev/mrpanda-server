package com.zynn.mrpanda.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zynn.mrpanda.model.dto.UserMessageDTO;
import com.zynn.mrpanda.model.entity.UserMessage;
import com.zynn.mrpanda.model.param.message.UmListPageParam;
import org.apache.ibatis.annotations.Param;

/**
 * 用户消息记录表 Mapper 接口
 *
 * @author dingpengkai
 * @since 2024-10-17
 */
public interface UserMessageMapper extends BaseMapper<UserMessage> {

    Page<UserMessageDTO> umList(@Param("page") Page<UserMessageDTO> page, @Param("param") UmListPageParam param,
                                @Param("userId") Long userId);
}
