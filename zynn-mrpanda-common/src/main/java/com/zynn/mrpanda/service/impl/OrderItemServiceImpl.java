package com.zynn.mrpanda.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.dao.mapper.OrderItemMapper;
import com.zynn.mrpanda.model.entity.OrderItem;
import com.zynn.mrpanda.service.OrderItemService;
import org.springframework.stereotype.Service;

@Service
public class OrderItemServiceImpl extends ServiceImpl<OrderItemMapper, OrderItem> implements OrderItemService {

}
