package com.zynn.mrpanda.service;

import com.zynn.mrpanda.model.param.CommtyConversationParam;
import com.zynn.mrpanda.model.vo.CommtyConversationVO;

import java.util.List;

/**
 * @Description:
 * @Author: XingWeiLei
 */
public interface CommtyConversationService {

    CommtyConversationVO searchByCondition(CommtyConversationParam param);
}
