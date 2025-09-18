package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.dao.mapper.MallGoodsMapper;
import com.zynn.mrpanda.model.entity.MallGoods;
import com.zynn.mrpanda.service.MallGoodsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;


@Service
public class MallGoodsServiceImpl extends ServiceImpl<MallGoodsMapper, MallGoods> implements MallGoodsService {

    @Autowired
    private MallGoodsMapper mallGoodsMapper;

    @Override
    public List<MallGoods> listGoods(String clientType, String currency) {
        LambdaQueryWrapper<MallGoods> query = new LambdaQueryWrapper<>();
        query.eq(MallGoods::getStatus, 1)
                .eq(MallGoods::getClientType, clientType)
                .eq(MallGoods::getCurrency, currency)
                .orderByAsc(MallGoods::getSort);
        return mallGoodsMapper.selectList(query);
    }

}
