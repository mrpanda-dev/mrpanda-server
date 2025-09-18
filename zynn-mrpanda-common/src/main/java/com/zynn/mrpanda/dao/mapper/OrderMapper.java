package com.zynn.mrpanda.dao.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zynn.mrpanda.model.dto.OrderDTO;
import com.zynn.mrpanda.model.entity.Order;
import com.zynn.mrpanda.model.param.OrderListQueryParam;
import com.zynn.mrpanda.model.vo.OrderVO;

/**
 * 订单表 Mapper 接口
 *
 */
public interface OrderMapper extends BaseMapper<Order> {

    /**
     *  根据订单号查询订单信息
     * @param orderNo
     * @return
     */
    OrderDTO selectOneByOrderNo(String orderNo);


    
    /**
     * 查询商户订单列表（增强版，支持商品名称搜索和图片显示）
     * @param page 分页参数
     * @param queryParam 查询条件
     * @param merchantId 商户ID
     * @return 订单列表
     */
    Page<OrderVO> selectMerchantOrderListEnhanced(Page<OrderVO> page, OrderListQueryParam queryParam, Long merchantId);
}
