package com.zynn.mrpanda.service;

import com.zynn.mrpanda.model.entity.CommtyClassify;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.dto.CommtyClassifyDTO;
import java.util.List;
/**
 * 社区聊天—群分类表 服务类
 *
 * @author xingweilei
 * @since 2025-06-23
 */
public interface CommtyClassifyService extends IService<CommtyClassify> {

    List<CommtyClassifyDTO> classifyList(boolean hasOfficial);
    CommtyClassifyDTO getOneByGroupType(Integer groupType);
}
