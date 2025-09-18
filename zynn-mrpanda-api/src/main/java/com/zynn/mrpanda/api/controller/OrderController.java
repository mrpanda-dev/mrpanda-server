package com.zynn.mrpanda.api.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.model.dto.order.OrderDetailDTO;
import com.zynn.mrpanda.model.dto.order.OrderPriceCalculateDTO;
import com.zynn.mrpanda.model.dto.order.OrderResultDTO;
import com.zynn.mrpanda.model.dto.order.OrderSubmitDTO;
import com.zynn.mrpanda.model.param.OrderListQueryParam;
import com.zynn.mrpanda.model.vo.OrderQrcodeVerifyVO;
import com.zynn.mrpanda.model.vo.OrderVO;
import com.zynn.mrpanda.service.OrderService;
import com.zynn.mrpanda.service.UnifiedAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/order")
@Slf4j
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UnifiedAuthService unifiedAuthService;


//    /**
//     * 计算订单价格
//     */
//    @PostMapping("/calculate/price")
//    public R<OrderPriceCalculateDTO> calculatePrice(@RequestBody OrderSubmitDTO orderSubmitDTO) {
//        OrderPriceCalculateDTO result = orderService.calculateRealTimePrice(orderSubmitDTO);
//        return R.ok(result);
//    }


    /**
     * 提交订单进行兑换
     * 最终提交订单，创建订单记录并处理支付流程
     * 
     * @param orderSubmitDTO 订单提交参数
     * @return 订单提交结果（包含订单号、支付信息等）
     */
    @PostMapping("/submit")
    public R<OrderResultDTO> submitOrder(@Valid @RequestBody OrderSubmitDTO orderSubmitDTO) {
        
        OrderResultDTO result = orderService.submitOrder(orderSubmitDTO);
        
        log.info("订单提交成功，订单号：{}，支付金额：{}", result.getOrderNo(), result.getPaymentAmount());
        return R.ok(result);
    }

    /**
     * 获取订单号   防止重复提交
     */
    @GetMapping("/create-orderno")
    public R<String> createOrderNo() {
        String orderNo = orderService.createOrderNo();
        log.info("生成订单号成功，订单号：{}", orderNo);
        return R.ok(orderNo);
    }

    /**
     * 根据订单号查询订单详情
     */
    @GetMapping("/user-order/detail-by-no")
    public R<OrderResultDTO> getOrderByOrderNo(@RequestParam String orderNo) {
        OrderResultDTO result = orderService.getOrderByOrderNo(orderNo);
        return R.ok(result);
    }

    /**
     * 获取用户订单列表
     * 支持按状态筛选、分页查询
     *
     * @param queryParam 查询参数
     * @return 分页订单列表
     */
    @PostMapping("/user-order/list")
    public R<Page<OrderVO>> getUserOrderList(@RequestBody OrderListQueryParam queryParam) {
        // 获取当前登录用户ID
        Long userId = unifiedAuthService.currentUserId();
        queryParam.setUserId(userId);
        Page<OrderVO> result = orderService.getUserOrderList(queryParam);
        log.info("用户{}查询订单列表，状态：{}，共{}条", userId, queryParam.getOrderStatus(), result.getTotal());
        return R.ok(result);
    }

    /**
     * 用户获取订单详情
     * 用户只能查看自己的订单详情
     *
     * @param orderNo 订单号
     * @return 订单详情
     */
    @GetMapping("/user-order/detail")
    public R<OrderDetailDTO> getUserOrderDetail(@RequestParam String orderNo) {
        Long userId = unifiedAuthService.currentUserId();
        OrderDetailDTO result = orderService.getOrderDetail(orderNo, userId);
        log.info("用户{}查询订单详情，订单号：{}", userId, orderNo);
        return R.ok(result);
    }


    /**
     * 获取商家订单列表
     * 商家只能查看自己的订单
     *
     * @param queryParam 查询参数
     * @return 分页订单列表
     */
    @GetMapping("/merchant-order/list")
    public R<Page<OrderVO>> getMerchantOrderList(OrderListQueryParam queryParam) {
        Long merchantId = unifiedAuthService.currentUserId();
        Page<OrderVO> result = orderService.getMerchantOrderList(queryParam, merchantId);
        log.info("商家{}查询订单列表，状态：{}，共{}条", merchantId, queryParam.getOrderStatus(), result.getTotal());
        return R.ok(result);
    }


    /**
     * 商家获取订单详情
     * 用户只能查看自己的订单详情
     *
     * @param orderNo 订单号
     * @return 订单详情
     */
    @GetMapping("/merchant-order/detail")
    public R<OrderDetailDTO> getMerchantOrderDetail(@RequestParam String orderNo) {
        Long merchantId = unifiedAuthService.currentUserId();
        OrderDetailDTO result = orderService.getMerchantOrderDetail(orderNo, merchantId);
        log.info("商家{}查询订单详情，订单号：{}", merchantId, orderNo);
        return R.ok(result);
    }

    /**
     * 查询订单的核销状态
     */
    @GetMapping("/verify-order-stuts")
    public R<OrderQrcodeVerifyVO> verifyOrderStatus(@RequestParam String orderNo) {
        OrderQrcodeVerifyVO result = orderService.verifyOrderStatus(orderNo);
        return R.ok(result);
    }










}
