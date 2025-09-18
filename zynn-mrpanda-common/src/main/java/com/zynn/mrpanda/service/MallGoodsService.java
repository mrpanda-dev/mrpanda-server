package com.zynn.mrpanda.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.entity.MallGoods;
import com.zynn.mrpanda.model.entity.MerchantAudit;

import java.util.List;

public interface MallGoodsService extends IService<MallGoods> {

    List<MallGoods> listGoods(String clientType, String currency);
}
