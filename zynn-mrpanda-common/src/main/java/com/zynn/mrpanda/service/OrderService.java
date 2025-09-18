package com.zynn.mrpanda.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.common.enums.OrderStatusEnum;
import com.zynn.mrpanda.model.dto.order.OrderDetailDTO;
import com.zynn.mrpanda.model.dto.order.OrderResultDTO;
import com.zynn.mrpanda.model.dto.order.OrderSubmitDTO;
import com.zynn.mrpanda.model.dto.order.OrderPriceCalculateDTO;
import com.zynn.mrpanda.model.entity.Order;
import com.zynn.mrpanda.model.param.OrderListQueryParam;
import com.zynn.mrpanda.model.vo.OrderQrcodeVerifyVO;
import com.zynn.mrpanda.model.vo.OrderVO;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.Set;


/**
 * 订单表 服务类
 *
 */
public interface OrderService extends IService<Order> {


    /**
     * 计算订单初始价格
     * 计算订单商品的原始总价（未使用任何优惠券）
     * @param orderSubmitDTO 订单提交参数
     * @return 初始价格
     */
    BigDecimal calculateInitialPrice(OrderSubmitDTO orderSubmitDTO);


    /**
     * 实时计算订单价格
     * 根据用户选择的商品和抵扣券实时计算最终支付价格
     * @param orderSubmitDTO 订单提交参数
     * @return 价格计算结果
     */
    OrderPriceCalculateDTO calculateRealTimePrice(OrderSubmitDTO orderSubmitDTO);

    /**
     * 提交订单
     * 最终提交订单，创建订单记录并处理支付
     * @param orderSubmitDTO 订单提交参数
     * @return 订单提交结果
     */
    OrderResultDTO submitOrder(@Valid OrderSubmitDTO orderSubmitDTO);

    /**
     * 生成订单号
     *
     * @return
     */
    String generateOrderNo();

    /**
     * 防止用户重复提交订单
     *
     * @return
     */
    String createOrderNo();

    /**
     * 用户分页查询订单列表
     * @param queryParam
     * @return
     */
    Page<OrderVO> getUserOrderList(OrderListQueryParam queryParam);

    /**
     * 用户获取订单详情
     * @param orderNo
     * @param userId
     * @return
     */
    OrderDetailDTO getOrderDetail(String orderNo, Long userId);

    /**
     *
     * @param queryParam
     * @param merchantId
     * @return
     */
    Page<OrderVO> getMerchantOrderList(OrderListQueryParam queryParam, Long merchantId);

    /**
     * 获取商户订单详情
     * @param orderNo
     * @param merchantId
     * @return
     */
    OrderDetailDTO getMerchantOrderDetail(String orderNo, Long merchantId);

    /**
     * 取消订单
     * @param orderNos
     * @param orderStatus
     */
    void cancelOrder(Set<String> orderNos, OrderStatusEnum orderStatus);

    /**
     * 根据订单号查询订单详情
     * @param orderNo
     * @return
     */
    OrderResultDTO getOrderByOrderNo(String orderNo);


    /**
     * 商家扫描二维码
     * @param orderNo
     * @return
     */
    OrderQrcodeVerifyVO verifyOrderQrcode(String orderNo);

    /**
     * 查询订单的核销状态
     * @param orderNo
     * @return
     */
    OrderQrcodeVerifyVO verifyOrderStatus(String orderNo);
}

