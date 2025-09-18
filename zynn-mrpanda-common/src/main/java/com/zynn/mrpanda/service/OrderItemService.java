package com.zynn.mrpanda.service;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.dto.OrderItemDTO;
import com.zynn.mrpanda.model.entity.OrderItem;
import com.zynn.mrpanda.model.param.orderitem.OrderItemListPageParam;
import com.zynn.mrpanda.model.param.orderitem.OrderItemListParam;
import com.zynn.mrpanda.model.param.orderitem.OrderItemSaveParam;
import com.zynn.mrpanda.model.param.orderitem.OrderItemUpdateParam;

import java.util.List;

/**
 * 订单商品表 服务类
 *
 */
public interface OrderItemService extends IService<OrderItem> {

}
