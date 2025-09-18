package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.dao.mapper.OrderSplitMapper;
import com.zynn.mrpanda.model.entity.OrderSplit;
import com.zynn.mrpanda.service.OrderSplitService;
import org.springframework.stereotype.Service;

@Service
public class OrderSplitServiceImpl extends ServiceImpl<OrderSplitMapper, OrderSplit> implements OrderSplitService  {

}
