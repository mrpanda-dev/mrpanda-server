package com.zynn.mrpanda.api.controller;

import com.zynn.mrpanda.common.contentaudit.AliyunContentAuditUtil;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.service.ContentAuditService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * @author caibq
 * @date 2025/6/19
 * @description: 
 */
@RestController
@RequestMapping("/audit")
@Slf4j
public class AuditController {

    @Autowired
    private AliyunContentAuditUtil auditUtil;

    @Autowired
    private ContentAuditService contentAuditService;

    /**
     * 图片审核
     */
    @PostMapping("/image")
    public R<AliyunContentAuditUtil.AuditResult> auditImage(@RequestParam String imageUrl) {
        AliyunContentAuditUtil.AuditResult result = auditUtil.scanImage(imageUrl, null);
        return R.ok(result);
    }

    /**
     * 文字审核
     */
    @PostMapping("/text")
    public R<AliyunContentAuditUtil.AuditResult> auditText(@RequestParam String content) {
        AliyunContentAuditUtil.AuditResult result = auditUtil.scanText(content, null);
        return R.ok(result);
    }

    /**
     * 批量图片审核
     */
    @PostMapping("/images/batch")
    public R<Map<String, AliyunContentAuditUtil.AuditResult>> auditImagesBatch(
            @RequestBody List<String> imageUrls) {
        Map<String, AliyunContentAuditUtil.AuditResult> results =
                auditUtil.scanImagesBatch(imageUrls, null);
        return R.ok(results);
    }

    /**
     * 批量文字审核
     */
    @PostMapping("/texts/batch")
    public R<Map<String, AliyunContentAuditUtil.AuditResult>> auditTextsBatch(
            @RequestBody List<String> contents) {
        Map<String, AliyunContentAuditUtil.AuditResult> results =
                auditUtil.scanTextsBatch(contents, null);
        return R.ok(results);
    }

    /**
     * 混合内容审核（图片+文字同时审核）
     */
    @PostMapping("/mixed")
    public R<AliyunContentAuditUtil.MixedAuditResult> auditMixedContent(
            @RequestParam(required = false) List<String> imageUrls,
            @RequestParam(required = false) List<String> contents) {

        AliyunContentAuditUtil.MixedAuditResult result =
                auditUtil.scanMixedContent(imageUrls, contents);

//        if (result.isAllPass()) {
//            return R.ok("所有内容审核通过", result);
//        } else {
//            return R.fail("部分内容审核未通过：" + String.join(", ", result.getFailedItems()));
//        }
        return R.ok(result);
    }

    /**
     * 异步图片审核
     */
    @PostMapping("/image/async")
    public R<String> auditImageAsync(@RequestParam String imageUrl) {
        CompletableFuture<AliyunContentAuditUtil.AuditResult> future =
                auditUtil.scanImageAsync(imageUrl, null);

        // 可以立即返回，在回调中处理结果
        future.thenAccept(result -> {
            log.info("异步审核完成：{}", result);
            // 这里可以发送通知、更新数据库等
        });

        return R.ok("审核任务已提交，请稍后查看结果");
    }

    /**
     * 测试图片审核
     */
    @PostMapping("/image/test")
    public R<AliyunContentAuditUtil.AuditResult> testImageAudit(@RequestParam String imageUrl) {
        try {
            AliyunContentAuditUtil.AuditResult result = auditUtil.scanImage(imageUrl, null);
            return R.ok(result);
        } catch (Exception e) {
            log.error("图片审核测试失败：{}", e.getMessage(), e);
            return new R<>(500, "图片审核测试失败：" + e.getMessage());
        }
    }

    /**
     * 测试文本审核
     */
    @PostMapping("/text/test")
    public R<AliyunContentAuditUtil.AuditResult> testTextAudit(@RequestParam String content) {
        try {
            AliyunContentAuditUtil.AuditResult result = auditUtil.scanText(content, null);
            return R.ok(result);
        } catch (Exception e) {
            log.error("文本审核测试失败：{}", e.getMessage(), e);
            return new R<>(500, "文本审核测试失败：" + e.getMessage());
        }
    }

    /**
     * 测试批量文本审核
     */
    @PostMapping("/text/batch")
    public R<Map<String, AliyunContentAuditUtil.AuditResult>> testBatchTextAudit(@RequestBody List<String> contents) {
        try {
            Map<String, AliyunContentAuditUtil.AuditResult> results = auditUtil.scanTextsBatch(contents, null);
            return R.ok(results);
        } catch (Exception e) {
            log.error("批量文本审核测试失败：{}", e.getMessage(), e);
            return new R<>(500, "批量文本审核测试失败：" + e.getMessage());
        }
    }

    /**
     * 测试异步文本审核
     */
    @PostMapping("/text/async")
    public R<String> testAsyncTextAudit(@RequestParam String content) {
        try {
            CompletableFuture<AliyunContentAuditUtil.AuditResult> future = auditUtil.scanTextAsync(content, null);
            
            // 为了演示，这里等待结果（实际应用中应该异步处理）
            AliyunContentAuditUtil.AuditResult result = future.get();
            
            return R.ok("异步文本审核完成，结果：" + result.toString());
        } catch (Exception e) {
            log.error("异步文本审核测试失败：{}", e.getMessage(), e);
            return new R<>(500, "异步文本审核测试失败：" + e.getMessage());
        }
    }

    /**
     * 测试混合内容审核
     */
    @PostMapping("/mixed/test")
    public R<AliyunContentAuditUtil.MixedAuditResult> testMixedAudit(
            @RequestParam(required = false) List<String> imageUrls,
            @RequestParam(required = false) List<String> texts) {
        try {
            AliyunContentAuditUtil.MixedAuditResult result = auditUtil.scanMixedContent(imageUrls, texts);
            return R.ok(result);
        } catch (Exception e) {
            log.error("混合内容审核测试失败：{}", e.getMessage(), e);
            return new R<>(500, "混合内容审核测试失败：" + e.getMessage());
        }
    }

    /**
     * 审核功能状态检查
     */
    @GetMapping("/status")
    public R<String> checkAuditStatus() {
        try {
            // 简单的功能测试
            AliyunContentAuditUtil.AuditResult textResult = auditUtil.scanText("测试文本", null);
            
            return R.ok("审核功能正常，文本审核状态：" + textResult.getStatus());
        } catch (Exception e) {
            log.error("审核功能状态检查失败：{}", e.getMessage(), e);
            return new R<>(500, "审核功能异常：" + e.getMessage());
        }
    }

    @GetMapping("/merchant-sequential")
    public R<Map<String, Object>> testMerchantSequentialAudit() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 固定正常的测试数据
            Map<String, String> textContentMap = new HashMap<>();
            textContentMap.put("merchantName", "草泥马");
            textContentMap.put("description", "草泥马");

            List<Long> imageFileIds = Arrays.asList(2549l,2575l);

            log.info("开始测试正常内容审核");

            long startTime = System.currentTimeMillis();

            CompletableFuture<ContentAuditService.MerchantAuditResult> future =
                    contentAuditService.auditMerchantContentSequentialAsync(textContentMap, imageFileIds);

            ContentAuditService.MerchantAuditResult auditResult = future.get(30, TimeUnit.SECONDS);

            long endTime = System.currentTimeMillis();

            result.put("testType", "正常内容测试");
            result.put("success", auditResult.isSuccess());
            result.put("executionTime", (endTime - startTime) + "ms");
            result.put("failureReason", auditResult.getFailureReason());
            result.put("failedFields", auditResult.getFailedFieldNames());
            result.put("failedImageId", auditResult.getFailedImageFileId());
            result.put("textResultsCount", auditResult.getTextResults() != null ? auditResult.getTextResults().size() : 0);
            result.put("imageResultsCount", auditResult.getImageResults() != null ? auditResult.getImageResults().size() : 0);
            result.put("timestamp", LocalDateTime.now().toString());

            log.info("正常内容测试完成，结果：{}", auditResult);

            return R.ok(result);

        } catch (Exception e) {
            log.error("正常内容测试失败", e);
            result.put("success", false);
            result.put("error", e.getMessage());
            return R.ok(result);
        }
    }

    /**
     * 测试商家审核功能（修改后版本）- 返回简化失败原因
     */
    @GetMapping("/test-merchant-audit-v2")
    public R<Map<String, Object>> testMerchantAuditV2() {
        Map<String, Object> result = new HashMap<>();

        try {
            // 固定测试数据，包含会审核失败的内容
            Map<String, String> textContentMap = new HashMap<>();
            textContentMap.put("merchantName", "草泥马商店");  // 会审核失败
            textContentMap.put("description", "我们是一家正规的商店，提供优质服务"); // 正常内容

            List<Long> imageFileIds = Arrays.asList(2549L);

            log.info("开始测试商家审核功能V2");

            long startTime = System.currentTimeMillis();

            CompletableFuture<ContentAuditService.MerchantAuditResult> future =
                    contentAuditService.auditMerchantContentSequentialAsync(textContentMap, imageFileIds);

            ContentAuditService.MerchantAuditResult auditResult = future.get(30, TimeUnit.SECONDS);

            long endTime = System.currentTimeMillis();

            result.put("testType", "商家审核V2测试");
            result.put("success", auditResult.isSuccess());
            result.put("failureReason", auditResult.getFailureReason());
            result.put("executionTime", endTime - startTime + "ms");
            
            // 统计审核结果
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalTextFields", auditResult.getTextResults().size());
            statistics.put("passedTextFields", auditResult.getTextResults().values().stream().mapToLong(r -> r.isSuccess() ? 1 : 0).sum());
            statistics.put("failedTextFields", auditResult.getTextResults().values().stream().mapToLong(r -> !r.isSuccess() ? 1 : 0).sum());
            statistics.put("totalImages", auditResult.getImageResults().size());
            statistics.put("passedImages", auditResult.getImageResults().values().stream().mapToLong(r -> r.isSuccess() ? 1 : 0).sum());
            statistics.put("failedImages", auditResult.getImageResults().values().stream().mapToLong(r -> !r.isSuccess() ? 1 : 0).sum());
            result.put("statistics", statistics);

            // 详细结果
            Map<String, Object> details = new HashMap<>();
            details.put("textResults", auditResult.getTextResults());
            details.put("imageResults", auditResult.getImageResults());
            result.put("details", details);

            log.info("商家审核V2测试完成，整体结果：{}，失败原因：{}", 
                    auditResult.isSuccess() ? "成功" : "失败", auditResult.getFailureReason());

            return R.ok(result);

        } catch (Exception e) {
            log.error("商家审核V2测试异常：{}", e.getMessage(), e);
            result.put("error", "测试异常：" + e.getMessage());
            result.put("success", false);
            return R.ok(result);
        }
    }
}
