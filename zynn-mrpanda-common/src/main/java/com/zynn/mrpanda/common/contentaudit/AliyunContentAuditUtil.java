package com.zynn.mrpanda.common.contentaudit;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.imageaudit20191230.Client;
import com.aliyun.imageaudit20191230.models.*;
import com.aliyun.teaopenapi.models.Config;
import com.aliyun.green20220302.models.TextModerationRequest;
import com.aliyun.green20220302.models.TextModerationResponse;
import com.aliyun.green20220302.models.TextModerationResponseBody;
import com.aliyun.teautil.models.RuntimeOptions;
import com.zynn.mrpanda.common.config.AliyunAuditProperties;
import com.zynn.mrpanda.common.enums.AuditStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author caibq
 * @date 2025/6/19
 * @description: 阿里云内容审核工具类 - 支持多线程审核
 * 
 * 支持功能：
 * 1. 图片审核：基于 imageaudit20191230 SDK
 * 2. 文本审核：基于 green20220302 SDK  
 * 3. 混合审核：图片+文本并行审核
 * 4. 多线程并发：支持批量高效审核
 * 5. 自动故障转移：多区域自动切换
 */
@Slf4j
@Component
public class AliyunContentAuditUtil {


    @Autowired
    private AliyunAuditProperties auditProperties;

    private Client client;

    /**
     * 审核专用线程池
     */
    @Autowired
    @Qualifier("threadPoolTaskExecutorAliyunContentAudit")
    private ThreadPoolTaskExecutor auditThreadPool;

    @PostConstruct
    public void init() throws Exception {
        // 初始化阿里云图片审核客户端
        Config config = new Config()
                .setAccessKeyId(auditProperties.getAccessKeyId())
                .setAccessKeySecret(auditProperties.getAccessKeySecret())
                .setEndpoint(auditProperties.getEndpoint())
                .setConnectTimeout(auditProperties.getConnectTimeout())
                .setReadTimeout(auditProperties.getReadTimeout());

        this.client = new Client(config);

        log.info("阿里云内容审核工具类初始化完成");
    }

    // ==================== 图片审核方法 ====================

    /**
     * 单张图片内容安全审核
     * 支持的审核场景：
     * - porn: 图片智能鉴黄
     * - terrorism: 图片敏感内容识别
     * - ad: 图片垃圾广告识别
     * - live: 图片不良场景识别
     * - logo: 图片Logo识别
     *
     * @param imageUrl 图片URL
     * @param scenes   审核场景列表
     * @return 审核结果
     */
    public AuditResult scanImage(String imageUrl, List<String> scenes) {
        if (!StringUtils.hasText(imageUrl)) {
            return AuditResult.failed("图片URL不能为空");
        }

        if (CollectionUtils.isEmpty(scenes)) {
            // 默认使用基础审核场景
            scenes = Arrays.asList("porn", "terrorism","live");
        }

        try {
            // 构建审核任务
            ScanImageRequest.ScanImageRequestTask task = new ScanImageRequest.ScanImageRequestTask()
                    .setImageURL(imageUrl)
                    .setDataId(UUID.randomUUID().toString()); // 唯一标识

            ScanImageRequest request = new ScanImageRequest()
                    .setScene(scenes)
                    .setTask(Arrays.asList(task));

            log.info("开始审核图片：{}，场景：{}", imageUrl, scenes);
            ScanImageResponse response = client.scanImage(request);

            if (response == null || response.getBody() == null) {
                return AuditResult.failed("审核服务响应异常");
            }

            AuditResult result = parseImageScanResult(response.getBody());
            log.info("图片审核完成：{}，结果：{}", imageUrl, result.getMessage());
            return result;

        } catch (Exception e) {
            log.error("图片内容审核失败：{}，错误：{}", imageUrl, e.getMessage(), e);
            return AuditResult.failed("图片审核失败：" + e.getMessage());
        }
    }

    /**
     * 异步图片审核
     */
    @Async
    public CompletableFuture<AuditResult> scanImageAsync(String imageUrl, List<String> scenes) {
        return CompletableFuture.supplyAsync(() -> scanImage(imageUrl, scenes), auditThreadPool.getThreadPoolExecutor());
    }

    /**
     * 批量图片审核（多线程并行）
     *
     * @param imageUrls 图片URL列表
     * @param scenes    审核场景
     * @return 审核结果映射 Map<imageUrl, AuditResult>
     */
    public Map<String, AuditResult> scanImagesBatch(List<String> imageUrls, List<String> scenes) {
        if (CollectionUtils.isEmpty(imageUrls)) {
            return new HashMap<>();
        }

        log.info("开始批量审核图片，数量：{}，场景：{}", imageUrls.size(), scenes);

        // 使用并行流进行多线程审核
        Map<String, AuditResult> results = imageUrls.parallelStream()
                .collect(Collectors.toConcurrentMap(
                        imageUrl -> imageUrl,
                        imageUrl -> scanImage(imageUrl, scenes)
                ));

        long successCount = results.values().stream().mapToLong(r -> r.isSuccess() ? 1 : 0).sum();
        long failedCount = results.values().stream().mapToLong(r -> r.isFailed() ? 1 : 0).sum();
        long reviewCount = results.values().stream().mapToLong(r -> r.isReviewing() ? 1 : 0).sum();

        log.info("批量图片审核完成，总数：{}，通过：{}，失败：{}，待审：{}",
                results.size(), successCount, failedCount, reviewCount);

        return results;
    }

    /**
     * 批量图片异步审核
     */
    @Async
    public CompletableFuture<Map<String, AuditResult>> scanImagesBatchAsync(List<String> imageUrls, List<String> scenes) {
        return CompletableFuture.supplyAsync(() -> scanImagesBatch(imageUrls, scenes), auditThreadPool.getThreadPoolExecutor());
    }

    // ==================== 文字审核方法 ====================

    /**
     * 文本内容安全审核
     * 支持的审核场景：
     * - antispam: 文本反垃圾检测
     * - keyword: 关键词检测
     * - terrorism: 暴恐涉政检测
     * - abuse: 辱骂检测
     * - porn: 色情检测
     * - flood: 灌水检测
     * - contraband: 违禁品检测
     * - customized: 自定义检测
     *
     * @param content 文本内容
     * @param scenes  审核场景列表（可选，默认使用通用检测）
     * @return 审核结果
     */
    public AuditResult scanText(String content, List<String> scenes) {
        if (!StringUtils.hasText(content)) {
            return AuditResult.failed("文本内容不能为空");
        }

        if (content.trim().length() == 0) {
            return AuditResult.failed("文本内容不能为空");
        }

        try {
            // 使用文本审核增强版通用服务
            com.aliyun.green20220302.Client textClient = createTextClient();
            
            // 构建检测参数
            JSONObject serviceParameters = new JSONObject();
            serviceParameters.put("content", content);
            serviceParameters.put("dataId", UUID.randomUUID().toString());

            TextModerationRequest textModerationRequest = new TextModerationRequest();
            
            // 文本检测service：使用通用检测服务
            textModerationRequest.setService("comment_detection"); // 通用文本检测
            textModerationRequest.setServiceParameters(serviceParameters.toJSONString());

            log.info("开始审核文本：{}，长度：{}", content.substring(0, Math.min(content.length(), 50)) + "...", content.length());
            
            // 创建RuntimeObject实例并设置运行参数
            RuntimeOptions runtime = new RuntimeOptions();
            runtime.readTimeout = 10000;
            runtime.connectTimeout = 10000;
            
            TextModerationResponse response = textClient.textModerationWithOptions(textModerationRequest, runtime);

            // 自动路由处理
            if (response != null) {
                // 服务端错误，区域切换到cn-beijing
                if (500 == response.getStatusCode() || 
                    (response.getBody() != null && 500 == response.getBody().getCode())) {
                    textClient = createTextClientForBeijing();
                    response = textClient.textModerationWithOptions(textModerationRequest, runtime);
                }
            }

            if (response == null || response.getBody() == null) {
                return AuditResult.failed("文本审核服务响应异常");
            }

            AuditResult result = parseTextScanResult(response.getBody());
            log.info("文本审核完成：{}，结果：{}", content.substring(0, Math.min(content.length(), 20)) + "...", result.getMessage());
            return result;

        } catch (Exception e) {
            log.error("文本内容审核失败，内容：{}，错误：{}", 
                    content.substring(0, Math.min(content.length(), 50)) + "...", e.getMessage(), e);
            return AuditResult.failed("文本审核失败：" + e.getMessage());
        }
    }

    /**
     * 创建文本审核客户端（上海区域）
     */
    private com.aliyun.green20220302.Client createTextClient() throws Exception {
        com.aliyun.teaopenapi.models.Config config = new com.aliyun.teaopenapi.models.Config()
                .setAccessKeyId(auditProperties.getAccessKeyId())
                .setAccessKeySecret(auditProperties.getAccessKeySecret())
                .setRegionId("cn-shanghai")
                .setEndpoint("green-cip.cn-shanghai.aliyuncs.com")
                .setReadTimeout(auditProperties.getReadTimeout())
                .setConnectTimeout(auditProperties.getConnectTimeout());

        return new com.aliyun.green20220302.Client(config);
    }

    /**
     * 创建文本审核客户端（北京区域）
     */
    private com.aliyun.green20220302.Client createTextClientForBeijing() throws Exception {
        com.aliyun.teaopenapi.models.Config config = new com.aliyun.teaopenapi.models.Config()
                .setAccessKeyId(auditProperties.getAccessKeyId())
                .setAccessKeySecret(auditProperties.getAccessKeySecret())
                .setRegionId("cn-beijing")
                .setEndpoint("green-cip.cn-beijing.aliyuncs.com")
                .setReadTimeout(auditProperties.getReadTimeout())
                .setConnectTimeout(auditProperties.getConnectTimeout());

        return new com.aliyun.green20220302.Client(config);
    }

    /**
     * 异步文字审核
     */
    @Async
    public CompletableFuture<AuditResult> scanTextAsync(String content, List<String> scenes) {
        return CompletableFuture.supplyAsync(() -> scanText(content, scenes), auditThreadPool.getThreadPoolExecutor());
    }

    /**
     * 批量文字审核（多线程并行）
     *
     * @param contents 文本内容列表
     * @param scenes   审核场景
     * @return 审核结果映射 Map<content, AuditResult>
     */
    public Map<String, AuditResult> scanTextsBatch(List<String> contents, List<String> scenes) {
        if (CollectionUtils.isEmpty(contents)) {
            return new HashMap<>();
        }

        log.info("开始批量审核文本，数量：{}，场景：{}", contents.size(), scenes);

        // 使用并行流进行多线程审核
        Map<String, AuditResult> results = contents.parallelStream()
                .collect(Collectors.toConcurrentMap(
                        content -> content.length() > 50 ? content.substring(0, 50) + "..." : content, // 键使用截断的内容
                        content -> scanText(content, scenes)
                ));

        long successCount = results.values().stream().mapToLong(r -> r.isSuccess() ? 1 : 0).sum();
        long failedCount = results.values().stream().mapToLong(r -> r.isFailed() ? 1 : 0).sum();
        long reviewCount = results.values().stream().mapToLong(r -> r.isReviewing() ? 1 : 0).sum();

        log.info("批量文本审核完成，总数：{}，通过：{}，失败：{}，待审：{}",
                results.size(), successCount, failedCount, reviewCount);

        return results;
    }

    /**
     * 批量文字异步审核
     */
    public CompletableFuture<Map<String, AuditResult>> scanTextsBatchAsync(List<String> contents, List<String> scenes) {
        return CompletableFuture.supplyAsync(() -> scanTextsBatch(contents, scenes), auditThreadPool.getThreadPoolExecutor());
    }

    // ==================== 混合审核方法 ====================

    /**
     * 混合内容审核（同时审核图片和文字）
     * 利用多线程并行处理，提高审核效率
     *
     * @param imageUrls 图片URL列表
     * @param texts     文字内容列表
     * @return 混合审核结果
     */
    public MixedAuditResult scanMixedContent(List<String> imageUrls, List<String> texts) {
        log.info("开始混合内容审核，图片数量：{}，文字数量：{}",
                CollectionUtils.isEmpty(imageUrls) ? 0 : imageUrls.size(),
                CollectionUtils.isEmpty(texts) ? 0 : texts.size());

        // 并行执行图片和文字审核
        CompletableFuture<Map<String, AuditResult>> imageFuture = CollectionUtils.isEmpty(imageUrls)
                ? CompletableFuture.completedFuture(new HashMap<>())
                : scanImagesBatchAsync(imageUrls, null);

        CompletableFuture<Map<String, AuditResult>> textFuture = CollectionUtils.isEmpty(texts)
                ? CompletableFuture.completedFuture(new HashMap<>())
                : scanTextsBatchAsync(texts, null);

        try {
            // 等待所有审核完成，最多等待30秒
            Map<String, AuditResult> imageResults = imageFuture.get(30, TimeUnit.SECONDS);
            Map<String, AuditResult> textResults = textFuture.get(30, TimeUnit.SECONDS);

            MixedAuditResult result = new MixedAuditResult(imageResults, textResults);
            log.info("混合内容审核完成，图片：{}，文字：{}", imageResults.size(), textResults.size());
            return result;

        } catch (Exception e) {
            log.error("混合内容审核失败：{}", e.getMessage(), e);
            return new MixedAuditResult(new HashMap<>(), new HashMap<>());
        }
    }

    // ==================== 结果解析方法 ====================

    /**
     * 解析图片审核结果
     */
    private AuditResult parseImageScanResult(ScanImageResponseBody responseBody) {
        try {
            if (responseBody.getData() == null || responseBody.getData().getResults() == null) {
                return AuditResult.failed("审核结果解析失败");
            }

            List<ScanImageResponseBody.ScanImageResponseBodyDataResults> results = responseBody.getData().getResults();

            for (ScanImageResponseBody.ScanImageResponseBodyDataResults result : results) {
                if (result == null || result.getSubResults() == null) {
                    continue;
                }

                // 检查每个子结果
                for (ScanImageResponseBody.ScanImageResponseBodyDataResultsSubResults subResult : result.getSubResults()) {
                    String suggestion = subResult.getSuggestion();
                    String label = subResult.getLabel();
                    Float rate = subResult.getRate();

                    if ("block".equals(suggestion)) {
                        String message = String.format("图片包含违规内容 - 类型：%s，置信度：%.2f", label, rate);
                        return AuditResult.failed(message, buildImageDetails(subResult));
                    } else if ("review".equals(suggestion)) {
                        String message = String.format("图片需要人工审核 - 类型：%s，置信度：%.2f", label, rate);
                        return AuditResult.reviewing(message, buildImageDetails(subResult));
                    }
                }
            }

            return AuditResult.success("图片审核通过");
        } catch (Exception e) {
            log.error("解析图片审核结果失败：{}", e.getMessage(), e);
            return AuditResult.failed("审核结果解析异常");
        }
    }

    /**
     * 解析文本审核结果
     */
    private AuditResult parseTextScanResult(TextModerationResponseBody responseBody) {
        try {
            Integer code = responseBody.getCode();
            if (code == null || code != 200) {
                return AuditResult.failed("文本审核失败，错误码：" + code + "，错误信息：" + responseBody.getMessage());
            }

            TextModerationResponseBody.TextModerationResponseBodyData data = responseBody.getData();
            
            if (data == null) {
                return AuditResult.failed("文本审核结果解析失败");
            }

            String labels = data.getLabels();
            String reason = data.getReason();

            // 如果labels和reason都为空，说明审核通过
            if ((labels == null || labels.trim().isEmpty()) && 
                (reason == null || reason.trim().isEmpty())) {
                return AuditResult.success("文本审核通过");
            }

            // 有labels或reason说明存在问题
            String message = String.format("文本包含敏感内容 - 标签：%s，原因：%s", 
                                         labels != null ? labels : "无", 
                                         reason != null ? reason : "无");
            String details = buildTextDetails(labels, reason);
            
            // 根据具体的标签判断是拒绝还是需要人工审核
            if (isTextBlocked(labels)) {
                return AuditResult.failed(message, details);
            } else {
                return AuditResult.reviewing(message, details);
            }

        } catch (Exception e) {
            log.error("解析文本审核结果失败：{}", e.getMessage(), e);
            return AuditResult.failed("文本审核结果解析异常");
        }
    }

    /**
     * 判断文本是否应该被拒绝
     */
    private boolean isTextBlocked(String labels) {
        if (labels == null || labels.trim().isEmpty()) {
            return false;
        }
        
        // 根据具体的业务需求定义哪些标签需要直接拒绝
        String[] blockLabels = {"spam", "abuse", "porn", "terrorism", "politics", "contraband"};
        String lowerLabels = labels.toLowerCase();
        
        for (String blockLabel : blockLabels) {
            if (lowerLabels.contains(blockLabel)) {
                return true;
            }
        }
        
        return false;
    }

    /**
     * 构建文本审核详情
     */
    private String buildTextDetails(String labels, String reason) {
        StringBuilder details = new StringBuilder();
        if (StringUtils.hasText(labels)) {
            details.append("检测标签：").append(labels);
        }
        if (StringUtils.hasText(reason)) {
            if (details.length() > 0) {
                details.append("，");
            }
            details.append("检测原因：").append(reason);
        }
        return details.toString();
    }

    /**
     * 构建图片审核详情
     */
    private String buildImageDetails(ScanImageResponseBody.ScanImageResponseBodyDataResultsSubResults subResult) {
        return String.format("标签：%s，场景：%s，置信度：%.2f",
                subResult.getLabel(), subResult.getScene(), subResult.getRate());
    }

    // ==================== 内部类定义 ====================

    /**
     * 审核结果封装类
     */
    public static class AuditResult {
        private AuditStatusEnum status;
        private String message;
        private String details;
        private long timestamp;

        public AuditResult(AuditStatusEnum status, String message) {
            this.status = status;
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }

        public AuditResult(AuditStatusEnum status, String message, String details) {
            this.status = status;
            this.message = message;
            this.details = details;
            this.timestamp = System.currentTimeMillis();
        }

        public static AuditResult success(String message) {
            return new AuditResult(AuditStatusEnum.AUDIT_SUCCESS, message);
        }

        public static AuditResult failed(String message) {
            return new AuditResult(AuditStatusEnum.AUDIT_FAILED, message);
        }

        public static AuditResult failed(String message, String details) {
            return new AuditResult(AuditStatusEnum.AUDIT_FAILED, message, details);
        }

        public static AuditResult reviewing(String message) {
            return new AuditResult(AuditStatusEnum.AUDITING, message);
        }

        public static AuditResult reviewing(String message, String details) {
            return new AuditResult(AuditStatusEnum.AUDITING, message, details);
        }

        // Getters and Setters
        public AuditStatusEnum getStatus() { return status; }
        public void setStatus(AuditStatusEnum status) { this.status = status; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getDetails() { return details; }
        public void setDetails(String details) { this.details = details; }
        public long getTimestamp() { return timestamp; }
        public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

        public boolean isSuccess() {
            return AuditStatusEnum.AUDIT_SUCCESS.equals(this.status);
        }

        public boolean isFailed() {
            return AuditStatusEnum.AUDIT_FAILED.equals(this.status);
        }

        public boolean isReviewing() {
            return AuditStatusEnum.AUDITING.equals(this.status);
        }

        @Override
        public String toString() {
            return String.format("AuditResult{status=%s, message='%s', details='%s'}",
                    status, message, details);
        }
    }

    /**
     * 混合审核结果封装类
     */
    public static class MixedAuditResult {
        private Map<String, AuditResult> imageResults;
        private Map<String, AuditResult> textResults;
        private long timestamp;

        public MixedAuditResult(Map<String, AuditResult> imageResults, Map<String, AuditResult> textResults) {
            this.imageResults = imageResults != null ? imageResults : new HashMap<>();
            this.textResults = textResults != null ? textResults : new HashMap<>();
            this.timestamp = System.currentTimeMillis();
        }

        /**
         * 判断整体审核是否通过
         */
        public boolean isAllPass() {
            boolean imagePass = imageResults.values().stream().allMatch(AuditResult::isSuccess);
            boolean textPass = textResults.values().stream().allMatch(AuditResult::isSuccess);
            return imagePass && textPass;
        }

        /**
         * 获取失败的审核项
         */
        public List<String> getFailedItems() {
            List<String> failed = new ArrayList<>();

            imageResults.entrySet().stream()
                    .filter(entry -> entry.getValue().isFailed())
                    .forEach(entry -> failed.add("图片:" + entry.getKey()));

            textResults.entrySet().stream()
                    .filter(entry -> entry.getValue().isFailed())
                    .forEach(entry -> failed.add("文字:" + entry.getKey().substring(0, Math.min(entry.getKey().length(), 20)) + "..."));

            return failed;
        }

        /**
         * 获取需要人工审核的项
         */
        public List<String> getReviewItems() {
            List<String> review = new ArrayList<>();

            imageResults.entrySet().stream()
                    .filter(entry -> entry.getValue().isReviewing())
                    .forEach(entry -> review.add("图片:" + entry.getKey()));

            textResults.entrySet().stream()
                    .filter(entry -> entry.getValue().isReviewing())
                    .forEach(entry -> review.add("文字:" + entry.getKey().substring(0, Math.min(entry.getKey().length(), 20)) + "..."));

            return review;
        }

        // Getters and Setters
        public Map<String, AuditResult> getImageResults() { return imageResults; }
        public void setImageResults(Map<String, AuditResult> imageResults) { this.imageResults = imageResults; }
        public Map<String, AuditResult> getTextResults() { return textResults; }
        public void setTextResults(Map<String, AuditResult> textResults) { this.textResults = textResults; }
        public long getTimestamp() { return timestamp; }
        public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    }

    /**
     * 销毁方法，关闭线程池
     */
    @PreDestroy
    public void destroy() {
        if (auditThreadPool != null) {
            ThreadPoolExecutor executor = auditThreadPool.getThreadPoolExecutor();
            if (executor != null && !executor.isShutdown()) {
                executor.shutdown();
                try {
                    if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                        executor.shutdownNow();
                    }
                } catch (InterruptedException e) {
                    executor.shutdownNow();
                    Thread.currentThread().interrupt();
                }
                log.info("审核线程池已关闭");
            }
        }
    }
}
