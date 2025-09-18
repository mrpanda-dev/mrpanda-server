package com.zynn.mrpanda.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.common.consts.RedisConsts;
import com.zynn.mrpanda.common.enums.AuditStatusEnum;
import com.zynn.mrpanda.common.enums.PointsOperationTypeEnum;
import com.zynn.mrpanda.common.enums.PointsRecordTypeEnum;
import com.zynn.mrpanda.common.enums.PointsSourceTypeEnum;
import com.zynn.mrpanda.common.exception.AppException;
import com.zynn.mrpanda.dao.mapper.MerchantMapper;
import com.zynn.mrpanda.dao.mapper.OrderStatisticsMapper;
import com.zynn.mrpanda.dao.mapper.TaskMapper;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import com.zynn.mrpanda.model.entity.Merchant;
import com.zynn.mrpanda.model.entity.MerchantAudit;
import com.zynn.mrpanda.model.mq.PointsChangeMessage;
import com.zynn.mrpanda.model.param.DirectorParam;
import com.zynn.mrpanda.model.param.ExploreParam;
import com.zynn.mrpanda.model.param.MerchantParam;
import com.zynn.mrpanda.model.vo.DashboardStatisticsVO;
import com.zynn.mrpanda.model.vo.ExploreVO;
import com.zynn.mrpanda.model.vo.MerchantInfoVO;
import com.zynn.mrpanda.model.vo.OrderQrcodeVerifyVO;
import com.zynn.mrpanda.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 商家表服务实现类
 *
 * @author dingpengkai
 * @since 2024-12-26
 */
@Service
@Slf4j
public class MerchantServiceImpl extends ServiceImpl<MerchantMapper, Merchant> implements MerchantService {

    @Resource
    @Lazy
    private UnifiedAuthService unifiedAuthService;

    @Resource
    private FileService fileService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ContentAuditService contentAuditService;

    @Autowired
    private MerchantAuditService merchantAuditService;

    @Autowired
    private OrderStatisticsMapper orderStatisticsMapper;

    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private PointsService pointsService;

    @Override
    @Transactional
    public Boolean updateCurrentMerchant(MerchantParam param) {

        Merchant merchant = unifiedAuthService.merchantByActive(null);
        if (Objects.isNull(merchant)) {
            throw AppException.ofInternal("账户不可用状态~");
        }

        MerchantAudit merchantAudit = new MerchantAudit();
        merchantAudit.setMerchantAccountId(merchant.getAccountId());
        merchantAudit.setMerchantName(param.getMerchantName());
        merchantAudit.setDescription(param.getDescription());
        merchantAudit.setPhone(param.getPhone());
        merchantAudit.setBusinessHours(param.getBusinessHours());
        merchantAudit.setLongitude(param.getLongitude());
        merchantAudit.setLatitude(param.getLatitude());
        merchantAudit.setImageFileIds(param.getImageFileIdsAsString());
        merchantAudit.setCoverImage(param.getCoverImage());
        merchantAudit.setAuditStatus(AuditStatusEnum.AUDITING.getCode()); // 设置为审核中
        merchantAudit.setAddress(param.getAddress());
        merchantAudit.setMerchantType(param.getMerchantType());
        merchantAudit.setArea(param.getArea());


        // 保存审核记录
        Long auditId = merchantAuditService.createMerchantAuditRecord(merchantAudit);


        // 更新商家表的审核状态为审核中（不更新具体信息）
        merchant.setAuditStatus(AuditStatusEnum.AUDITING.getCode());
        boolean result = updateById(merchant);


        // 异步启动审核流程（不阻塞当前方法）
        asyncStartMerchantAudit(auditId, param);

        /**
         * 清空redis缓存
         */
        String key = RedisConsts.AccountEnum.merchant_info.getKey() + merchant.getAccountId();
        stringRedisTemplate.delete(key);

        return result;
    }

    private void asyncStartMerchantAudit(Long auditId, MerchantParam param) {
        log.info("开始异步审核流程，审核记录ID：{}", auditId);

        List<Long> imageFileIds = new ArrayList<>(param.getImageFileIds());
        Integer coverImage = param.getCoverImage();
        if (coverImage != null) {
            imageFileIds.add(Long.valueOf(coverImage));
        }

        // 构建文字内容映射，明确标识每个字段
        Map<String, String> textContentMap = new HashMap<>();
        if (StringUtils.isNotBlank(param.getMerchantName())) {
            textContentMap.put("merchantName", param.getMerchantName());
        }
        if (StringUtils.isNotBlank(param.getDescription())) {
            textContentMap.put("description", param.getDescription());
        }

        try {
            // 异步执行审核，不阻塞当前线程
            CompletableFuture<ContentAuditService.MerchantAuditResult> auditFuture =
                    contentAuditService.auditMerchantContentSequentialAsync(textContentMap, imageFileIds);

            // 异步处理审核结果
            auditFuture.whenComplete((auditResult, throwable) -> {
                handleAuditResult(auditId, auditResult, throwable);
            });

            log.info("商家审核任务已提交到审核服务，审核记录ID：{}", auditId);

        } catch (Exception e) {
            log.error("提交商家审核任务失败，审核记录ID：{}，错误：{}", auditId, e.getMessage(), e);
            // 审核提交失败，直接设置为审核失败
            merchantAuditService.updateAuditResult(auditId, AuditStatusEnum.AUDIT_FAILED.getCode(),
                    "审核任务提交失败：" + e.getMessage(),
                    null, null, null, null);
        }

    }

    /**
     * 处理审核结果
     */
    private void handleAuditResult(Long auditId, ContentAuditService.MerchantAuditResult auditResult, Throwable throwable) {
        try {
            // 获取审核记录
            MerchantAudit merchantAudit = merchantAuditService.getById(auditId);
            if (merchantAudit == null) {
                log.error("审核记录不存在，审核记录ID：{}", auditId);
                return;
            }

            if (throwable != null) {
                // 审核过程异常
                merchantAuditService.updateAuditResult(auditId, AuditStatusEnum.AUDIT_FAILED.getCode(),
                        "审核服务异常：" + throwable.getMessage(),
                        null, null, null, null);
                return;
            }

            if (auditResult == null) {
                merchantAuditService.updateAuditResult(auditId, AuditStatusEnum.AUDIT_FAILED.getCode(),
                        "审核结果获取失败", null, null, null, null);
                return;
            }

            if (!auditResult.isSuccess()) {

                // 将审核详细结果转为JSON保存
                String auditDetails = JSONUtil.toJsonStr(auditResult);

                merchantAuditService.updateAuditResult(auditId, AuditStatusEnum.AUDIT_FAILED.getCode(),
                        auditResult.getFailureReason(),
                        auditResult.getFailedFieldNames(),
                        auditResult.getFailedFieldContents(),
                        auditResult.getFailedImageFileId(),
                        auditDetails);

            } else {
                // 审核通过，更新商家主表信息
                log.info("商家信息审核通过，审核记录ID：{}，开始更新商家主表", auditId);

                updateMerchantFromAuditRecord(merchantAudit);

                // 更新审核记录状态为通过
                merchantAuditService.updateAuditResult(auditId, AuditStatusEnum.AUDIT_SUCCESS.getCode(),
                        null, null, null, null, null);
            }

        } catch (Exception e) {
            log.error("处理商家审核结果异常，审核记录ID：{}，错误：{}", auditId, e.getMessage(), e);
            merchantAuditService.updateAuditResult(auditId, AuditStatusEnum.AUDIT_FAILED.getCode(),
                    "处理审核结果异常：" + e.getMessage(),
                    null, null, null, null);
        }
    }
    /**
     * 审核通过后，将审核记录中的信息更新到商家主表
     */
    private void updateMerchantFromAuditRecord(MerchantAudit merchantAudit) {
        try {
            Merchant merchant = this.lambdaQuery().eq(Merchant::getAccountId, merchantAudit.getMerchantAccountId()).one();
            if (merchant == null) {
                log.error("商家不存在，商家账户ID：{}", merchantAudit.getMerchantAccountId());
                return;
            }

            // 将审核通过的信息更新至主表
            merchant.setMerchantName(merchantAudit.getMerchantName());
            merchant.setDescription(merchantAudit.getDescription());
            merchant.setPhone(merchantAudit.getPhone());
            merchant.setBusinessHours(merchantAudit.getBusinessHours());
            merchant.setLongitude(merchantAudit.getLongitude());
            merchant.setLatitude(merchantAudit.getLatitude());
            merchant.setImageFileIds(merchantAudit.getImageFileIds());
            merchant.setCoverImage(merchantAudit.getCoverImage());
            merchant.setAuditStatus(AuditStatusEnum.AUDIT_SUCCESS.getCode());
            merchant.setAuditTime(LocalDateTime.now());
            merchant.setAddress(merchantAudit.getAddress());
            merchant.setMerchantType(merchantAudit.getMerchantType());
            merchant.setArea(merchantAudit.getArea());

            boolean result = updateById(merchant);
            if (result) {
                // 更新缓存
                String key = RedisConsts.AccountEnum.merchant_info.getKey() + merchant.getAccountId();
                stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(merchant), 24, TimeUnit.HOURS);

                log.info("商家信息更新成功，商家ID：{}，商家名称：{}", merchant.getAccountId(), merchant.getMerchantName());
            } else {
                log.error("商家信息更新失败，商家ID：{}", merchant.getId());
            }

        } catch (Exception e) {
            log.error("更新商家主表异常，商家账户ID：{}，错误：{}", merchantAudit.getMerchantAccountId(), e.getMessage(), e);
        }
    }



    @Override
    public MerchantInfoVO getCurrentMerchantInfo(Long merchantId) {
        try {
            // 获取当前商家信息
            Merchant merchant = unifiedAuthService.merchantByActive(merchantId);
            if (merchant == null) {
                log.warn("未找到当前活跃商家信息");
                return null;
            }
            // 创建返回对象并复制基本属性
            MerchantInfoVO merchantInfoVO = new MerchantInfoVO();
            BeanUtils.copyProperties(merchant, merchantInfoVO);

            if(!Objects.equals(merchant.getAuditStatus(), AuditStatusEnum.AUDIT_SUCCESS.getCode())){
                // 查询最新的审核记录
                List<MerchantAudit> list = merchantAuditService.lambdaQuery()
                        .eq(MerchantAudit::getMerchantAccountId, merchant.getAccountId())
                        .orderByDesc(MerchantAudit::getCreateTime)
                        .list();
                if (list.isEmpty()){
                    return merchantInfoVO;
                }

                BeanUtils.copyProperties(list.get(0), merchantInfoVO);
                merchantInfoVO.setAuditStatus(list.get(0).getAuditStatus());
            }

            // 处理相册图片文件
            processImageFiles(merchant, merchantInfoVO);

            // 处理封面图片文件
            processCoverFile(merchant, merchantInfoVO);

            log.info("获取商家信息成功，商家ID：{}", merchant.getId());
            return merchantInfoVO;

        } catch (Exception e) {
            log.error("获取当前商家信息失败", e);
            throw new RuntimeException("获取商家信息失败", e);
        }
    }
    /**
     * 处理相册图片文件
     */
    private void processImageFiles(Merchant merchant, MerchantInfoVO merchantInfoVO) {
        String imageFileIds = merchant.getImageFileIds();
        if (StringUtils.isNotBlank(imageFileIds)) {
            try {
                // 解析文件ID字符串
                List<Long> fileIdList = Arrays.stream(imageFileIds.split(","))
                        .filter(StringUtils::isNotBlank)
                        .map(String::trim)
                        .map(Long::valueOf)
                        .collect(Collectors.toList());

                if (!fileIdList.isEmpty()) {
                    List<SimpleFileDTO> files = fileService.getFiles(fileIdList);
                    merchantInfoVO.setImageFiles(files);
                }
            } catch (Exception e) {
                log.error("处理商家相册图片失败，商家ID：{}，图片IDs：{}", merchant.getId(), imageFileIds, e);
                merchantInfoVO.setImageFiles(Collections.emptyList());
            }
        } else {
            merchantInfoVO.setImageFiles(Collections.emptyList());
        }
    }

    /**
     * 处理封面图片文件
     */
    private void processCoverFile(Merchant merchant, MerchantInfoVO merchantInfoVO) {
        Integer coverImage = merchant.getCoverImage();
        if (coverImage != null && coverImage > 0) {
            try {
                SimpleFileDTO coverFile = fileService.getSimpleFile(Long.valueOf(coverImage));
                merchantInfoVO.setCoverFile(coverFile);
            } catch (Exception e) {
                log.error("处理商家封面图片失败，商家ID：{}，封面图片ID：{}", merchant.getId(), coverImage, e);
                merchantInfoVO.setCoverFile(null);
            }
        }
    }

    @Override
    public List<ExploreVO> exploreNearbyMerchants(ExploreParam param) {
        try {
            BigDecimal radius = new BigDecimal("2.5");
            List<Merchant> merchants = baseMapper.findMerchantsWithinRadius(
                    param.getLongitude(),
                    param.getLatitude(),
                    radius,
                    param.getMerchantType()
            );

            if (merchants.isEmpty()) {
                return Collections.emptyList();
            }

            // 转换为VO
            return merchants.stream().map(merchant -> {
                ExploreVO vo = new ExploreVO();
                BeanUtils.copyProperties(merchant, vo);
                vo.setMerchantId(merchant.getId());

                return vo;
            }).collect(Collectors.toList());

        } catch (Exception e) {
            log.error("探索附近商家失败", e);
            throw new RuntimeException("探索附近商家失败", e);
        }
    }

    @Override
    public Boolean bindDirector(DirectorParam param) {
        Long accountId = unifiedAuthService.currentUserId();
        String directorCode = this.lambdaQuery().eq(Merchant::getAccountId, accountId).one().getDirectorCode();
        if (StringUtils.isNotBlank(directorCode)){
            return false;
        }
        boolean res = this.lambdaUpdate().eq(Merchant::getAccountId, accountId).set(Merchant::getDirectorCode, param.getDirectorCode()).set(Merchant::getStatus, 1).update();

//        PointsChangeMessage pointsChangeMessageMer = PointsChangeMessage.builder()
//                .userId(accountId)
//                .pointsChange(BigDecimal.valueOf(100))
//                .recordType(PointsRecordTypeEnum.SYSTEM_REWARD.getCode())
//                .sourceType(PointsSourceTypeEnum.REWARD.getCode())
//                .sourceId(0L)
//                .title("理事邀请赠送")
//                .description("理事邀请赠送")
//                .operationType(PointsOperationTypeEnum.ADD.getCode())
//                .build();
//        pointsService.addPoints(pointsChangeMessageMer);


        String key = RedisConsts.AccountEnum.merchant_info.getKey() + accountId;
        stringRedisTemplate.delete(key);
        return res;

    }

    @Override
    public DashboardStatisticsVO getDashboardStatistics(Long merchantId) {
        Merchant merchant = unifiedAuthService.merchantByActive(null);
        merchantId=merchant.getAccountId();
        DashboardStatisticsVO vo = new DashboardStatisticsVO();

        try {
            // 计算今日和昨日的时间范围
            LocalDate today = LocalDate.now();
            LocalDate yesterday = today.minusDays(1);

            LocalDateTime todayStart = LocalDateTime.of(today, LocalTime.MIN);
            LocalDateTime todayEnd = LocalDateTime.of(today.plusDays(1), LocalTime.MIN);
            LocalDateTime yesterdayStart = LocalDateTime.of(yesterday, LocalTime.MIN);
            LocalDateTime yesterdayEnd = LocalDateTime.of(today, LocalTime.MIN);

            // 1. 统计今日收入
            BigDecimal todayIncome = orderStatisticsMapper.getTotalIncome(merchantId, todayStart, todayEnd);
            vo.setTodayIncome(todayIncome != null ? todayIncome : BigDecimal.ZERO);

            // 2. 统计昨日收入
            BigDecimal yesterdayIncome = orderStatisticsMapper.getTotalIncome(merchantId, yesterdayStart, yesterdayEnd);
            vo.setYesterdayIncome(yesterdayIncome != null ? yesterdayIncome : BigDecimal.ZERO);

            // 3. 统计今日支付订单数
            Integer todayOrderCount = orderStatisticsMapper.getPaymentOrderCount(merchantId, todayStart, todayEnd);
            vo.setTodayPaymentOrderCount(todayOrderCount != null ? todayOrderCount : 0);

            // 4. 统计昨日支付订单数
            Integer yesterdayOrderCount = orderStatisticsMapper.getPaymentOrderCount(merchantId, yesterdayStart, yesterdayEnd);
            vo.setYesterdayPaymentOrderCount(yesterdayOrderCount != null ? yesterdayOrderCount : 0);

            // 5. 统计今日支付用户数
            Integer todayUserCount = orderStatisticsMapper.getPaymentUserCount(merchantId, todayStart, todayEnd);
            vo.setTodayPaymentUserCount(todayUserCount != null ? todayUserCount : 0);

            // 6. 统计昨日支付用户数
            Integer yesterdayUserCount = orderStatisticsMapper.getPaymentUserCount(merchantId, yesterdayStart, yesterdayEnd);
            vo.setYesterdayPaymentUserCount(yesterdayUserCount != null ? yesterdayUserCount : 0);

            // 7. 统计今日退款金额
            BigDecimal todayRefund = orderStatisticsMapper.getRefundAmount(merchantId, todayStart, todayEnd);
            vo.setTodayRefundAmount(todayRefund != null ? todayRefund : BigDecimal.ZERO);

            // 8. 统计昨日退款金额
            BigDecimal yesterdayRefund = orderStatisticsMapper.getRefundAmount(merchantId, yesterdayStart, yesterdayEnd);
            vo.setYesterdayRefundAmount(yesterdayRefund != null ? yesterdayRefund : BigDecimal.ZERO);

            // 9. 发布任务数
            Integer todayTaskCount = taskMapper.getTaskCountByTime(merchantId, todayStart, todayEnd);
            vo.setTodayTaskCount(todayTaskCount != null ? todayTaskCount : 0);
            Integer yesterdayTaskCount = taskMapper.getTaskCountByTime(merchantId, yesterdayStart, yesterdayEnd);
            vo.setYesterdayTaskCount(yesterdayTaskCount != null ? yesterdayTaskCount : 0);
            vo.setDirectorCode(merchant.getDirectorCode());

            log.info("获取仪表盘统计数据成功 - merchantId: {}, 今日收入: {}, 今日订单数: {}",
                    merchantId, vo.getTodayIncome(), vo.getTodayPaymentOrderCount());

        } catch (Exception e) {
            log.error("获取仪表盘统计数据失败 - merchantId: {}", merchantId, e);
            // 返回默认值
            return vo;
        }
        return vo;
    }
}