package com.zynn.mrpanda.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.common.IConsts;
import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.enums.*;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.common.util.DateUtil;
import com.zynn.mrpanda.common.util.JacksonUtil;
import com.zynn.mrpanda.common.util.QRCodeUtil;
import com.zynn.mrpanda.dao.mapper.*;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import com.zynn.mrpanda.model.dto.order.OrderDetailDTO;
import com.zynn.mrpanda.model.dto.order.OrderPriceCalculateDTO;
import com.zynn.mrpanda.model.dto.order.OrderResultDTO;
import com.zynn.mrpanda.model.dto.order.OrderSubmitDTO;
import com.zynn.mrpanda.model.entity.*;
import com.zynn.mrpanda.model.mq.PointsChangeMessage;
import com.zynn.mrpanda.model.param.OrderListQueryParam;
import com.zynn.mrpanda.model.vo.AvailableCouponVO;
import com.zynn.mrpanda.model.vo.OrderQrcodeVerifyVO;
import com.zynn.mrpanda.model.vo.OrderVO;
import com.zynn.mrpanda.service.*;
import com.zynn.mrpanda.service.task.strategy.PaymentTaskCompletionStrategy;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 订单服务实现类
 */
@DependsOn("redisConsts")
@Slf4j
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {
    
    @Autowired
    private UnifiedAuthService unifiedAuthService;
    
    @Autowired
    private OrderItemMapper orderItemMapper;
    
    @Autowired
    private CouponMapper couponMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private IConsts consts;

    @Autowired
    private UserCouponService userCouponService;

    @Autowired
    private OrderSplitMapper orderSplitMapper;

    @Autowired
    private ProductService productService;

    @Autowired
    private PointsRecordService pointRecordService;

    @Autowired
    private FileService fileService;

    @Autowired
    private UserCouponMapper userCouponMapper;

    @Autowired
    private UserService  userService;

    @Autowired
    private PointsService pointsService;

    @Autowired
    private OrderQrcodeService orderQrcodeService;

    @Autowired
    private PaymentTaskCompletionStrategy paymentTaskCompletionStrategy;

    @Autowired
    private MallGoodsService mallGoodsService;

    @Override
    public String createOrderNo() {
        String orderNo = this.generateOrderNo();
        Long userId = unifiedAuthService.currentUserId();
        //  防止用户重复提交订单！
        String key =RedisConsts.OrderEnum.order_no_idempotent.getKey()+ "tradeNo:" + userId + orderNo;
        //  setnx + setex;
        stringRedisTemplate.opsForValue().setIfAbsent(key, orderNo, 24, TimeUnit.HOURS);

        return orderNo;
    }

    /**
     * 计算订单初始价格
     * 用户选择商品数量后计算原始总价（未使用抵扣券）
     */
    @Override
    public BigDecimal calculateInitialPrice(OrderSubmitDTO orderSubmitDTO) {
        log.info("开始计算订单初始价格");
        
        if (CollUtil.isEmpty(orderSubmitDTO.getItems())) {
            throw AppException.ofInternal();
        }
        
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (OrderSubmitDTO.OrderItemDTO item : orderSubmitDTO.getItems()) {
            Product product = productService.lambdaQuery().eq(Product::getId, item.getItemId()).eq(Product::getAccountId, item.getMerchantId()).eq(Product::getIsDeleted, 0).one();
            if (product == null){
                throw AppException.ofInternal(ResponseEnum.ORDER_PRODUCT_NOT_ON_SALE);
            }

            item.setItemPrice(product.getProductPrice());
            item.setMerchantId(product.getAccountId());
            item.setItemName(product.getProductName());
            // 验证商品信息
            if (item.getItemPrice() == null || item.getItemCount() == null) {
                throw AppException.ofInternal("商品价格或数量不能为空");
            }
            
            BigDecimal itemTotal = item.getItemPrice().multiply(new BigDecimal(item.getItemCount()));
            totalPrice = totalPrice.add(itemTotal);
        }
        
        log.info("订单初始价格计算完成，总价：{}", totalPrice);
        return totalPrice;
    }


    /**
     * 实时计算订单价格
     * 用户选择抵扣券后实时计算最终支付价格
     */
    @Override
    public OrderPriceCalculateDTO calculateRealTimePrice(OrderSubmitDTO orderSubmitDTO) {
        log.info("开始实时计算订单价格");
        
        OrderPriceCalculateDTO result = new OrderPriceCalculateDTO();
        
        // 1. 计算商品原始价格
        BigDecimal goodsAmount = calculateInitialPrice(orderSubmitDTO);
        result.setGoodsAmount(goodsAmount);
        
        // 2. 计算抵扣券优惠金额
        BigDecimal couponDiscountAmount = BigDecimal.ZERO;

        List<OrderSubmitDTO.OrderCouponDTO> orderCoupons = orderSubmitDTO.getOrderCoupons();
        if (CollUtil.isNotEmpty(orderCoupons)) {
            for (OrderSubmitDTO.OrderCouponDTO orderCoupon : orderCoupons) {
                Long couponId = orderCoupon.getCouponId();
                Coupon coupon = couponMapper.selectById(couponId);
                BigDecimal couponValue = coupon.getCouponValue();
                Integer couponCount = orderCoupon.getCouponCount();
                BigDecimal couponDiscount = couponValue.multiply(new BigDecimal(couponCount));
                couponDiscountAmount = couponDiscountAmount.add(couponDiscount);
            }
        }
        
        result.setCouponDiscountAmount(couponDiscountAmount);
        
        // 3. 计算最终金额
        BigDecimal finalAmount = goodsAmount.subtract(couponDiscountAmount);
        if (finalAmount.compareTo(BigDecimal.ZERO) < 0) {
            finalAmount = BigDecimal.ZERO; // 不能小于0
        }
        
        result.setTotalAmount(finalAmount);
        result.setPaymentAmount(finalAmount);
        
        log.info("实时价格计算完成，商品总价：{}，抵扣金额：{}，实付金额：{}", 
                goodsAmount, couponDiscountAmount, finalAmount);
        
        return result;
    }


    /**
     * 提交订单
     * 最终提交订单并创建订单记录
     */
    @Override
    @Transactional
    public OrderResultDTO submitOrder(OrderSubmitDTO orderSubmitDTO) {
        Long userId = unifiedAuthService.currentUserId();
        orderSubmitDTO.setUserId(userId);
        log.info("开始提交订单");
        String orderNo = orderSubmitDTO.getOrderNo();
        // 1. 防重复提交检查
        if (!checkSubmitDuplicate(orderNo)) {
            throw AppException.ofInternal(ResponseEnum.ORDER_ALREADY_SUBMIT);
        }

        try {
//            // 2. 使用优惠券
//            validateAndLockFinalResources(orderSubmitDTO);

            // 3. 创建订单主记录
            Order order = createOrderRecord(orderSubmitDTO, orderNo);

            // 4. 创建订单明细
            createOrderItems(orderNo, orderSubmitDTO.getItems(),userId);

//            // 5. 创建分账记录  分账 分积分
//            createOrderSplit(order);


            // 6. 构建返回结果
            OrderResultDTO result = new OrderResultDTO();
            result.setOrderNo(orderNo);
            result.setPaymentAmount(order.getPaymentAmount());
            PointsChangeMessage build = PointsChangeMessage.builder()
                    .userId(userId)
                    .pointsChange(order.getPaymentAmount())
                    .recordType(PointsRecordTypeEnum.USER_CONSUME.getCode())
                    .sourceType(PointsSourceTypeEnum.CONSUME.getCode())
                    .sourceId(order.getId())
                    .title("消费")
                    .description("用于消费商品")
                    .operationType(PointsOperationTypeEnum.DEDUCT.getCode())
                    .build();
            pointsService.deductPoints(build);

            // 3. 构造二维码对象
            OrderQrcode orderQrcode = OrderQrcode.builder()
                    .orderId(order.getId())
                    .qrcodeContent(orderNo)
                    .status(0)
                    .build();

            // 4. 插入数据库
            orderQrcodeService.save(orderQrcode);
            OrderResultDTO orderByOrderNo = getOrderByOrderNo(orderNo);
            result.setQrCodeBase64(orderByOrderNo.getQrCodeBase64());
            result.setProductItems(orderByOrderNo.getProductItems());

            paymentTaskCompletionStrategy.isTaskCompleted(order);


            log.info("订单提交成功，订单号：{}，支付金额：{}", orderNo, order.getPaymentAmount());
            return result;

        } catch (Exception e) {
            log.error("订单提交失败", e);
            // 回滚资源锁定
//            rollbackResourceLock(orderSubmitDTO);
            throw AppException.ofInternal(ResponseEnum.ORDER_SUBMIT_FAIL);
        }
    }



    /*
     * 检查提交重复
     */
    private boolean checkSubmitDuplicate(String orderNo) {
        Long userId = unifiedAuthService.currentUserId();
        String key =RedisConsts.OrderEnum.order_no_idempotent.getKey()+ "tradeNo:" + userId + orderNo;
        String sciptText = "if redis.call(\"get\",KEYS[1]) == ARGV[1]\n" +
                "then\n" +
                "    return redis.call(\"del\",KEYS[1])\n" +
                "else\n" +
                "    return 0\n" +
                "end";
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setScriptText(sciptText);
        script.setResultType(Long.class);
        Long count = (Long) this.stringRedisTemplate.execute(script, Arrays.asList(key), orderNo);
        if (count == 0) {
            return false;
        }
        return true;
    }

    /**
     * 生成订单号 毫秒级时间戳 + 两位代号 + 3 位随机数字 + 6 位 Redis 数字
     *
     * @return
     */
    @Override
    public String generateOrderNo() {
        String time = LocalDateTimeUtil.format(LocalDateTimeUtil.now(), DatePattern.PURE_DATETIME_MS_PATTERN);
        int randomInt = RandomUtil.randomInt(100, 1000);
        String increment =
                stringRedisTemplate.opsForValue().increment(RedisConsts.OrderEnum.order_no_suf.getKey()) + "";
        String suf = increment.substring(increment.length() - 6);
        return String.format("%s%s%03d%s", time, consts.project().getOrderCode(), randomInt, suf);
    }

    /**
     * 创建订单记录
     */
    private Order createOrderRecord(OrderSubmitDTO orderSubmitDTO, String orderNo) {
        //计算实时价格 带抵扣券
        OrderPriceCalculateDTO priceResult = calculateRealTimePrice(orderSubmitDTO);

        Points points = pointsService.lambdaQuery().eq(Points::getUserId, orderSubmitDTO.getUserId()).one();
        if (points.getAvailablePoints().compareTo(priceResult.getPaymentAmount()) < 0) {
            throw AppException.ofInternal(ResponseEnum.INSUFFICIENT_POINTS);
        }

        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(orderSubmitDTO.getUserId());
        order.setMerchantId(orderSubmitDTO.getItems().get(0).getMerchantId());
        order.setGoodsAmount(priceResult.getGoodsAmount());
        order.setTotalAmount(priceResult.getGoodsAmount());
        order.setPaymentAmount(priceResult.getPaymentAmount());
        order.setCouponDiscountAmount(priceResult.getCouponDiscountAmount());
        order.setOrderStatus(OrderStatusEnum.COMPLETED.getCode());
        order.setOrderType(orderSubmitDTO.getOrderType());
        order.setCurrency(orderSubmitDTO.getCurrency());
        order.setSource(orderSubmitDTO.getSource());
        order.setRemark(orderSubmitDTO.getRemark());
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        order.setPaymentChannel(orderSubmitDTO.getPaymentChannel());
        order.setVerifyStatus(OrderVerificationStatusEnum.UNVERIFIED.getCode());
        if ("NORMAL".equals(orderSubmitDTO.getOrderType())){
            order.setPaymentTime(LocalDateTime.now());
        }
        List<OrderSubmitDTO.OrderCouponDTO> orderCoupons = orderSubmitDTO.getOrderCoupons();
        if (!CollectionUtils.isEmpty(orderCoupons)){
            int sum = orderCoupons.stream()
                    .filter(coupon -> coupon != null && coupon.getCouponCount() != null)
                    .mapToInt(OrderSubmitDTO.OrderCouponDTO::getCouponCount)
                    .sum();
            order.setCouponCount(sum);
        }else {
            order.setCouponCount(0);
        }
        List<OrderSubmitDTO.OrderItemDTO> items = orderSubmitDTO.getItems();
        order.setItemCategoryCount(items.size());
        baseMapper.insert(order);
        return order;
    }

    /**
     * 创建订单明细
     */
    private void createOrderItems(String orderNo, List<OrderSubmitDTO.OrderItemDTO> items, Long userId) {
        for (OrderSubmitDTO.OrderItemDTO itemDTO : items) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderNo(orderNo);
            orderItem.setUserId(userId);
            orderItem.setItemId(itemDTO.getItemId());
            orderItem.setItemName(itemDTO.getItemName());
            orderItem.setMerchantId(itemDTO.getMerchantId());
            orderItem.setItemCount(itemDTO.getItemCount());
            orderItem.setItemPrice(itemDTO.getItemPrice());
            orderItem.setItemType(itemDTO.getItemType());
            orderItem.setCreateTime(LocalDateTime.now());
            
            orderItemMapper.insert(orderItem);
        }
    }


    /**
     * 创建分账记录
     */
    private void createOrderSplit(Order order) {
        BigDecimal goodsAmount = order.getGoodsAmount();
        BigDecimal paymentAmount = order.getPaymentAmount();
        BigDecimal couponDiscountAmount = order.getCouponDiscountAmount();
        BigDecimal merchantAmount= BigDecimal.ZERO;
        OrderSplit orderSplit = new OrderSplit();
        if (couponDiscountAmount.compareTo(paymentAmount)==0){
            merchantAmount = goodsAmount;
            orderSplit.setSplitRate(new BigDecimal("1.00"));
            order.setOrderPointsSplitAmount(BigDecimal.ZERO);
            this.lambdaUpdate().eq(Order::getOrderNo, order.getOrderNo()).set(Order::getOrderPointsSplitAmount,  order.getOrderPointsSplitAmount()).eq(Order::getPointsStatus,  OrderSplitPointsEnum.NOT_NEED.getCode()).update();
        }else {
            // 商家分账70%，平台30%
            merchantAmount = order.getPaymentAmount().multiply(new BigDecimal("0.70")).setScale(2, RoundingMode.HALF_UP);
//            BigDecimal orderPointsSplitAmount = order.getPaymentAmount().subtract(merchantAmount).multiply(BigDecimal.TEN);
            //30% 的10% 换算成积分给用户分红
            BigDecimal orderPointsSplitAmount = order.getPaymentAmount().subtract(merchantAmount);
            order.setOrderPointsSplitAmount(orderPointsSplitAmount);
            orderSplit.setSplitRate(new BigDecimal("0.70"));
            this.lambdaUpdate().eq(Order::getOrderNo, order.getOrderNo()).set(Order::getOrderPointsSplitAmount,  order.getOrderPointsSplitAmount()).eq(Order::getPointsStatus,  OrderSplitPointsEnum.WAIT.getCode()).update();
        }
        orderSplit.setOrderNo(order.getOrderNo());
        orderSplit.setMerchantId(order.getMerchantId());
        orderSplit.setSplitType("PLATFORM");
        orderSplit.setSplitAmount(merchantAmount);
        orderSplit.setSplitStatus(SplitStatusEnum.WAIT.getCode());
        orderSplit.setCreateTime(LocalDateTime.now());
        orderSplitMapper.insert(orderSplit);
    }

    /**
     * 最终校验并锁定资源
     */
    private void validateAndLockFinalResources(OrderSubmitDTO orderSubmitDTO) {
        //锁定优惠券
        List<OrderSubmitDTO.OrderCouponDTO> orderCoupons = orderSubmitDTO.getOrderCoupons();
        // 标记优惠券为使用状态
       userCouponService.useCoupons(orderCoupons, orderSubmitDTO.getOrderNo());
    }

    /**
     * 回滚资源锁定
     */
    private void rollbackResourceLock(OrderSubmitDTO orderSubmitDTO) {
        // 抵扣券锁定等
        userCouponService.revokeCoupons(orderSubmitDTO.getOrderNo());
        log.info("回滚订单资源锁定");
    }

    @Override
    public Page<OrderVO> getUserOrderList(OrderListQueryParam queryParam) {
        Page<Order> page = new Page<>(queryParam.getPageNum(), queryParam.getPageSize());

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, queryParam.getUserId())
                .eq(Order::getDeleted, 0)
                .orderByDesc(Order::getCreateTime);

        // 状态筛选
        if (StrUtil.isNotBlank(queryParam.getOrderStatus())) {
            if ("UNVERIFIED".equals(queryParam.getOrderStatus())) {
                wrapper.eq(Order::getVerifyStatus, OrderVerificationStatusEnum.UNVERIFIED.getCode());
            } else {
                wrapper.and(w->w.eq(Order::getVerifyStatus, OrderVerificationStatusEnum.VERIFIED.getCode())
                        .or()
                        .eq(Order::getOrderStatus, OrderStatusEnum.COMPLETED.getCode()).eq(Order::getOrderType, OrderTypeEnum.MALL.getCode()));
            }
        }else {

            wrapper.and(w->w.eq(Order::getOrderType, OrderTypeEnum.NORMAL.getCode())
                    .or()
                    .eq(Order::getOrderStatus, OrderStatusEnum.COMPLETED.getCode()).eq(Order::getOrderType, OrderTypeEnum.MALL.getCode()))

            ;

        }
        // 关键词搜索：商家名称或商品名称模糊搜索
        if (StrUtil.isNotBlank(queryParam.getKeyword())) {
            String keyword = "%" + queryParam.getKeyword() + "%";
            wrapper.and(w -> w.apply(
                    "(EXISTS(SELECT 1 FROM zynn_merchant m WHERE m.account_id = zynn_order.merchant_id AND m.merchant_name LIKE {0}) " +
                            "OR EXISTS(SELECT 1 FROM zynn_order_item oi WHERE oi.order_no = zynn_order.order_no AND oi.item_name LIKE {0}))",
                    keyword
            ));
        }

        // 时间范围筛选
        if (StringUtils.isNotBlank(queryParam.getTimeValue())) {
            wrapper.ge(Order::getCreateTime,  DateUtil.getMonthStart(queryParam.getTimeValue()));
            wrapper.le(Order::getCreateTime, DateUtil.getMonthEnd(queryParam.getTimeValue()));
        }

        Page<Order> orderPage = this.page(page, wrapper);


        Page<OrderVO> result = new Page<>();

        List<OrderVO> orderVOs = orderPage.getRecords().stream().map(order -> {
            OrderVO vo = new OrderVO();
            BeanUtil.copyProperties(order, vo);
            if (OrderTypeEnum.NORMAL.getCode().equals(order.getOrderType())){
                Merchant merchant = unifiedAuthService.merchantByActive(order.getMerchantId());
                vo.setIsCoupon(!(order.getCouponCount() == 0));

                if (OrderVerificationStatusEnum.VERIFIED.getCode().equals(order.getVerifyStatus())){
                    vo.setOrderStatus(OrderStatusEnum.COMPLETED.getCode());
                }else {
                    vo.setOrderStatus(OrderVerificationStatusEnum.UNVERIFIED.getCode());
                }

                // 2. 设置商家名称
                vo.setMerchantName(merchant.getMerchantName());

                // 查询订单项详情
                List<Long> items = orderItemMapper.selectList(
                        new LambdaQueryWrapper<OrderItem>()
                                .eq(OrderItem::getOrderNo, order.getOrderNo())
                ).stream().map(OrderItem::getItemId).collect(Collectors.toList());
                List<Long> collect = productService.lambdaQuery().in(Product::getId, items).list().stream().map(Product::getMainImageId).collect(Collectors.toList());
                List<SimpleFileDTO> files = fileService.getFiles(collect);
                vo.setProductImages(files);

                // 3. 处理支付金额：除退款状态外返回负数
                BigDecimal processedAmount = processPaymentAmountUser(order.getOrderStatus(), order.getPaymentAmount());
                vo.setPaymentAmount(processedAmount);
            } else if (OrderTypeEnum.MALL.getCode().equals(order.getOrderType())) {
                //积分订单数据
                SimpleFileDTO simpleFile = fileService.getSimpleFile(2787L);
                vo.setMerchantName("商城购买积分");
                List<SimpleFileDTO> list = new ArrayList<>();
                list.add(simpleFile);
                vo.setProductImages(list);
            }
            return vo;

        }).collect(Collectors.toList());

        result.setRecords(orderVOs);
        result.setTotal(orderPage.getTotal());
        return result;
    }

    private String processOrderStatus(String orderStatus) {
        if (OrderStatusEnum.CANCELLED.getCode().equals(orderStatus) ||
                OrderStatusEnum.CANCEL.getCode().equals(orderStatus)) {
            return "CANCEL";
        }
        return orderStatus;
    }

    private BigDecimal processPaymentAmountUser(String orderStatus, BigDecimal paymentAmount) {
        if (paymentAmount == null) {
            return BigDecimal.ZERO;
        }

        if (OrderStatusEnum.REFUND.getCode().equals(orderStatus)) {
            return paymentAmount.abs();
        }
        return paymentAmount.negate();
    }

    @Override
    public OrderDetailDTO getOrderDetail(String orderNo, Long userId) {
        // 查询订单基本信息
        Order order = this.lambdaQuery()
                .eq(Order::getOrderNo, orderNo)
                .eq(Order::getUserId, userId)
                .eq(Order::getDeleted, 0)
                .one();
        if (order == null) {
            throw AppException.ofInternal("订单不存在或无权访问");
        }

        OrderDetailDTO result = new OrderDetailDTO();
        BeanUtil.copyProperties(order, result);
        result.setOrderId(order.getId());
        if (OrderTypeEnum.NORMAL.getCode().equals(order.getOrderType())) {
            // 设置订单状态描述
            OrderStatusEnum statusEnum = OrderStatusEnum.getByCode(order.getOrderStatus());
            if (statusEnum != null) {
                result.setOrderStatusDesc(statusEnum.getDesc());
            }
            // 查询订单项详情
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>()
                            .eq(OrderItem::getOrderNo, orderNo)
            );
            List<OrderDetailDTO.ProductItem> productItems = new ArrayList<>();
            String productDesc = "";
            boolean isFirstProduct = true;
            for (OrderItem item : items) {
                OrderDetailDTO.ProductItem productItem = new OrderDetailDTO.ProductItem();
                productItem.setProductName(item.getItemName());
                Product product = productService.getById(item.getItemId());
                productItem.setProductCoverFile(fileService.getSimpleFile(product.getMainImageId()));
                productItem.setProductPrice(item.getItemPrice());
                productItem.setProductCount(item.getItemCount());

                if (isFirstProduct) {
                    String productName = product.getProductName();
                    if (items.size() == 1) {
                        productDesc = productName;
                    } else {
                        productDesc = productName + "等商品";
                    }
                    isFirstProduct = false;
                }
                productItems.add(productItem);
            }

            //店铺名称  店铺图片
            Merchant merchant = unifiedAuthService.merchantByActive(order.getMerchantId());
            result.setMerchantName(merchant.getMerchantName());

            SimpleFileDTO coverFile = fileService.getSimpleFile(Long.valueOf(merchant.getCoverImage()));
            result.setCoverFile(coverFile);

            PointsRecord pointsRecord = pointRecordService.getPointsRecord(userId, order.getId(), PointsSourceTypeEnum.DIVIDEND.getCode());
            if (Objects.nonNull(pointsRecord)) {
                result.setPointNum(pointsRecord.getPointsChange());
            }

            //计算优惠券使用的额度
            List<AvailableCouponVO> availableCouponVOS = userCouponMapper.selectCouponByOrderNo(order.getOrderNo());
            if (!CollectionUtil.isEmpty(availableCouponVOS)) {
                BigDecimal totalCouponValue = availableCouponVOS.stream()
                        .map(AvailableCouponVO::getCouponValue)
                        .filter(Objects::nonNull)  // 过滤null值
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                result.setPaymentChannel(order.getPaymentChannel() + "、" + totalCouponValue + "抵扣券");
                result.setCouponAmount(totalCouponValue);
            } else {
                result.setPaymentChannel(order.getPaymentChannel());
                result.setCouponAmount(BigDecimal.ZERO);
            }
            // 商品说明
            result.setProductDesc(productDesc);
            result.setProductItems(productItems);

            result.setPaymentTime(order.getPaymentTime());
            if (OrderVerificationStatusEnum.VERIFIED.getCode().equals(order.getVerifyStatus())){
                result.setOrderStatus(OrderStatusEnum.COMPLETED.getCode());
            }else {
                result.setOrderStatus(OrderVerificationStatusEnum.UNVERIFIED.getCode());
            }
            result.setPaymentChannel(PaymentChannelEnum.POINT.getCode());
        } else if (OrderTypeEnum.MALL.getCode().equals(order.getOrderType())) {
            List<OrderDetailDTO.ProductItem> productItems = new ArrayList<>();
            SimpleFileDTO simpleFile = fileService.getSimpleFile(2787L);
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>()
                            .eq(OrderItem::getOrderNo, orderNo)
            );
            for (OrderItem item : items) {
                MallGoods mallGoods = mallGoodsService.lambdaQuery().eq(MallGoods::getId, item.getItemId()).one();
                OrderDetailDTO.ProductItem productItem = new OrderDetailDTO.ProductItem();
                productItem.setProductCoverFile(simpleFile);
                productItem.setProductValue(mallGoods.getPrice());
                productItem.setProductName(mallGoods.getName());
                productItem.setProductCount(item.getItemCount());
                productItem.setCurrency(mallGoods.getCurrency());
                productItems.add(productItem);
            }

            result.setProductItems(productItems);
            result.setOrderStatus(processOrderStatus(order.getOrderStatus()));
        }


        return result;
    }


    @Override
    public Page<OrderVO> getMerchantOrderList(OrderListQueryParam queryParam, Long merchantId) {

        Page<OrderVO> page = new Page<>(queryParam.getPageNum(), queryParam.getPageSize());

        Page<OrderVO> result = baseMapper.selectMerchantOrderListEnhanced(page, queryParam, merchantId);
        List<OrderVO> records = result.getRecords();
        for (OrderVO record : records) {
            if (OrderTypeEnum.NORMAL.getCode().equals(record.getOrderType())){
                List<SimpleFileDTO> files = fileService.getFiles(record.getProductImageIdList());
                if (!CollectionUtils.isEmpty(files)) {
                    record.setProductImages(files);
                }
                record.setOrderStatus("COMPLETED");
            } else if (OrderTypeEnum.MALL.getCode().equals(record.getOrderType())) {
                SimpleFileDTO simpleFile = fileService.getSimpleFile(2787L);
                List<SimpleFileDTO> list = new ArrayList<>();
                list.add(simpleFile);
                record.setProductImages(list);
                record.setOrderStatus("COMPLETED");
            }

        }

        return result;
    }

    @Override
    public OrderDetailDTO getMerchantOrderDetail(String orderNo, Long merchantId) {
        // 查询订单基本信息
        Order order = this.lambdaQuery()
                .eq(Order::getOrderNo, orderNo)
                .eq(Order::getMerchantId, merchantId)
                .eq(Order::getDeleted, 0)
                .one();
        if (order == null) {
            throw AppException.ofInternal();
        }

        OrderDetailDTO result = new OrderDetailDTO();
        BeanUtil.copyProperties(order, result);
        result.setOrderId(order.getId());

        if (OrderTypeEnum.NORMAL.getCode().equals(order.getOrderType())){

            // 查询订单项详情
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>()
                            .eq(OrderItem::getOrderNo, orderNo)
            );

            List<OrderDetailDTO.ProductItem> productItems = new ArrayList<>();
            String productDesc = "";
            boolean isFirstProduct = true;
            for (OrderItem item : items) {
                OrderDetailDTO.ProductItem productItem = new OrderDetailDTO.ProductItem();
                productItem.setProductName(item.getItemName());
                Product product = productService.getById(item.getItemId());
                productItem.setProductCoverFile(fileService.getSimpleFile(product.getMainImageId()));
                productItem.setProductPrice(item.getItemPrice());
                productItem.setProductCount(item.getItemCount());
                productItem.setProductValue(product.getProductValue());

                if (isFirstProduct) {
                    String productName = product.getProductName();
                    if (items.size() == 1) {
                        productDesc = productName;
                    } else {
                        productDesc = productName + "等商品";
                    }
                    isFirstProduct = false;
                }
                productItems.add(productItem);
            }

            Merchant merchant = unifiedAuthService.merchantByActive(order.getMerchantId());
            result.setMerchantName(merchant.getMerchantName());

//            PointsRecord pointsRecord = pointRecordService.getPointsRecord(merchantId, order.getId(), PointsSourceTypeEnum.DIVIDEND.getCode());
//            if (Objects.nonNull(pointsRecord)){
//                result.setPointNum(pointsRecord.getPointsChange());
//            }else {
//                result.setPointNum(BigDecimal.ZERO);
//            }

//            List<AvailableCouponVO> availableCouponVOS = userCouponMapper.selectCouponByOrderNo(order.getOrderNo());
//
//            BigDecimal totalCouponValue = availableCouponVOS.stream()
//                    .map(AvailableCouponVO::getCouponValue)
//                    .filter(Objects::nonNull)  // 过滤null值
//                    .reduce(BigDecimal.ZERO, BigDecimal::add);
//            if (totalCouponValue.compareTo(BigDecimal.ZERO) > 0) {
//                result.setPaymentChannel(order.getPaymentChannel() + "、" + totalCouponValue + "抵扣券");
//                result.setCouponAmount(totalCouponValue);
//            } else {
//                result.setPaymentChannel(order.getPaymentChannel());
//                result.setCouponAmount(BigDecimal.ZERO);
//            }

            User  user = userService.lambdaQuery().eq(User::getAccountId, order.getUserId()).one();
            result.setUserNickname(user.getNickname());

            // 商品说明
            result.setProductDesc(productDesc);
            result.setOrderStatus(processOrderStatus(order.getVerifyStatus()));
            result.setProductItems(productItems);
            result.setPaymentChannel(PaymentChannelEnum.POINT.getCode());
        }else if (OrderTypeEnum.MALL.getCode().equals(order.getOrderType())){
            List<OrderDetailDTO.ProductItem> productItems = new ArrayList<>();
            SimpleFileDTO simpleFile = fileService.getSimpleFile(2787L);
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>()
                            .eq(OrderItem::getOrderNo, orderNo)
            );
            for (OrderItem item : items) {
                MallGoods mallGoods = mallGoodsService.lambdaQuery().eq(MallGoods::getId, item.getItemId()).one();
                OrderDetailDTO.ProductItem productItem = new OrderDetailDTO.ProductItem();
                productItem.setProductCoverFile(simpleFile);
                productItem.setProductValue(mallGoods.getPrice());
                productItem.setProductName(mallGoods.getName());
                productItem.setProductCount(item.getItemCount());
                productItem.setCurrency(mallGoods.getCurrency());
                productItems.add(productItem);
            }

            result.setProductItems(productItems);
        }

        return result;
    }
    /**
     * 取消订单
     *
     * @param orderNos    要取消的订单号
     * @param orderStatus 订单状态 可选值 CANCEL，CANCELLED
     */
    @Override
    public void cancelOrder(Set<String> orderNos, OrderStatusEnum orderStatus) {
        if (CollUtil.isEmpty(orderNos)) {
            return;
        }
        if (!StringUtils.equalsAny(orderStatus.name(), OrderStatusEnum.CANCELLED.name(),
                OrderStatusEnum.CANCEL.name())) {
            throw AppException.ofInternal("订单状态: {} 不可用", orderStatus.name());
        }
        lambdaUpdate().set(Order::getOrderStatus, orderStatus.name()).in(Order::getOrderNo, orderNos).update();
        log.info("订单{}:{}", orderStatus.getDesc(), JacksonUtil.json(orderNos));
    }

    @Override
    public OrderResultDTO getOrderByOrderNo(String orderNo) {
        try {
            Order order = this.lambdaQuery().eq(Order::getOrderNo, orderNo).one();
            if (Objects.isNull( order)) {
                throw AppException.ofInternal(ResponseEnum.ARGUMENT_NOT_VALID);

            }
            // 查询订单项详情
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>()
                            .eq(OrderItem::getOrderNo, orderNo)
            );
            OrderResultDTO orderResultDTO = new OrderResultDTO();
            List<OrderResultDTO.ProductItem> productItems = new ArrayList<>();
            for (OrderItem item : items) {
                OrderResultDTO.ProductItem productItem = new OrderResultDTO.ProductItem();
                productItem.setProductName(item.getItemName());
                Product product = productService.getById(item.getItemId());
                productItem.setProductCoverFile(fileService.getSimpleFile(product.getMainImageId()));
                productItem.setProductPrice(item.getItemPrice());
                productItem.setProductCount(item.getItemCount());
                productItems.add(productItem);
            }
            orderResultDTO.setProductItems(productItems);
            orderResultDTO.setOrderNo(order.getOrderNo());

            byte[] qrCodeBytes = QRCodeUtil.generateQRCode(orderNo);
            String base64QRCode = Base64.getEncoder().encodeToString(qrCodeBytes);
            orderResultDTO.setQrCodeBase64(base64QRCode);
            return orderResultDTO;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public OrderQrcodeVerifyVO verifyOrderQrcode(String orderNo) {
        Long merchantId =  unifiedAuthService.currentUserId();
        Order order = this.lambdaQuery().eq(Order::getOrderNo, orderNo).one();
        if (Objects.isNull(order)){
            throw AppException.ofInternal(ResponseEnum.ARGUMENT_NOT_VALID);
        }
        if (!Objects.equals(order.getMerchantId(), merchantId)){
            throw AppException.ofInternal(ResponseEnum.ARGUMENT_NOT_VALID);
        }
        OrderQrcode orderQrcode = orderQrcodeService.lambdaQuery().eq(OrderQrcode::getOrderId, order.getId()).one();
        if (Objects.isNull(orderQrcode)){
            throw AppException.ofInternal(ResponseEnum.ARGUMENT_NOT_VALID);
        }
        OrderQrcodeVerifyVO orderQrcodeVerifyVO = new OrderQrcodeVerifyVO();
        if (orderQrcode.getStatus() == 1) {
            orderQrcodeVerifyVO.setStatus(2);
            return orderQrcodeVerifyVO;
        }else {
            orderQrcodeVerifyVO.setStatus(1);
            orderQrcode.setStatus(1);
            orderQrcodeService.updateById(orderQrcode);
        }
        this.lambdaUpdate().eq(Order::getOrderNo, orderNo).set(Order::getVerifyStatus, OrderVerificationStatusEnum.VERIFIED.getCode()).update();
        return orderQrcodeVerifyVO;
    }

    @Override
    public OrderQrcodeVerifyVO verifyOrderStatus(String orderNo) {
        OrderQrcodeVerifyVO orderQrcodeVerifyVO = new OrderQrcodeVerifyVO();
        OrderQrcode orderQrcode = orderQrcodeService.lambdaQuery().eq(OrderQrcode::getQrcodeContent, orderNo).one();
        orderQrcodeVerifyVO.setStatus(orderQrcode.getStatus());
        return orderQrcodeVerifyVO;
    }
}
