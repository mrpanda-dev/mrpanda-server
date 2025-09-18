package com.zynn.mrpanda.service.impl;

import cn.hutool.json.JSONUtil;
import com.zynn.mrpanda.common.contentaudit.AliyunContentAuditUtil;
import com.zynn.mrpanda.common.enums.AuditStatusEnum;
import com.zynn.mrpanda.model.dto.SimpleFileDTO;
import com.zynn.mrpanda.model.entity.MerchantAudit;
import com.zynn.mrpanda.model.param.MerchantParam;
import com.zynn.mrpanda.service.ContentAuditService;
import com.zynn.mrpanda.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * @author caibq
 * @date 2025/6/19
 * @description: 审核服务实现
 */
@Slf4j
@Service
public class ContentAuditServiceImpl implements ContentAuditService{

    @Autowired
    private AliyunContentAuditUtil aliyunContentAuditUtil;

    @Autowired
    private FileService fileService;

    @Override
    public CompletableFuture<Map<String, AliyunContentAuditUtil.AuditResult>> auditTextsAsync(List<String> textContents) {
        if (CollectionUtils.isEmpty(textContents)) {
            return CompletableFuture.completedFuture(new HashMap<>());
        }

        // 过滤空文本
        List<String> validTexts = textContents.stream()
                .filter(StringUtils::hasText)
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);

        if (validTexts.isEmpty()) {
            log.warn("没有有效的文字内容需要审核");
            return CompletableFuture.completedFuture(new HashMap<>());
        }

        log.info("开始文字内容审核，数量：{}", validTexts.size());

        // 直接调用已有的异步方法，不需要再包装异步
        return aliyunContentAuditUtil.scanTextsBatchAsync(validTexts, null);
    }

    @Override
    public CompletableFuture<Map<Long, AliyunContentAuditUtil.AuditResult>> auditImagesByFileIdsAsync(List<Long> imageFileIds) {
        if (CollectionUtils.isEmpty(imageFileIds)) {
            return CompletableFuture.completedFuture(new HashMap<>());
        }

        log.info("开始图片内容审核，文件数量：{}", imageFileIds.size());

        return CompletableFuture.supplyAsync(() -> {
            List<String> imageUrls = new ArrayList<>();
            Map<String, Long> urlToFileIdMap = new HashMap<>();

            // 通过文件ID获取图片URL
            for (Long fileId : imageFileIds) {
                try {
                    SimpleFileDTO fileDTO = fileService.getSimpleFile(fileId);
                    if (fileDTO != null && StringUtils.hasText(fileDTO.getUrlPath()) && StringUtils.hasText(fileDTO.getServerPath())) {
                        String imageUrl = "xxxxxxx/" + fileDTO.getServerPath();
                        imageUrls.add(imageUrl);
                        urlToFileIdMap.put(imageUrl, fileId);
                    } else {
                        log.warn("文件ID：{} 无法获取有效的图片URL", fileId);
                    }
                } catch (Exception e) {
                    log.error("获取图片文件失败，文件ID：{}，错误：{}", fileId, e.getMessage());
                }
            }

            if (imageUrls.isEmpty()) {
                log.warn("没有有效的图片URL可供审核");
                return new HashMap<Long, AliyunContentAuditUtil.AuditResult>();
            }

            try {
                // 调用已有的异步方法并等待结果
                CompletableFuture<Map<String, AliyunContentAuditUtil.AuditResult>> future =
                        aliyunContentAuditUtil.scanImagesBatchAsync(imageUrls, null);
                Map<String, AliyunContentAuditUtil.AuditResult> urlResults = future.join();

                // 将URL审核结果转换为文件ID审核结果
                Map<Long, AliyunContentAuditUtil.AuditResult> fileIdResults = new HashMap<>();
                for (Map.Entry<String, AliyunContentAuditUtil.AuditResult> entry : urlResults.entrySet()) {
                    String imageUrl = entry.getKey();
                    Long fileId = urlToFileIdMap.get(imageUrl);
                    if (fileId != null) {
                        fileIdResults.put(fileId, entry.getValue());
                    }
                }

                log.info("图片内容审核完成，审核数量：{}", fileIdResults.size());
                return fileIdResults;

            } catch (Exception e) {
                log.error("图片内容审核异常：{}", e.getMessage(), e);
                return new HashMap<>();
            }
        });
    }

    @Override
    public CompletableFuture<MixedContentAuditResult> auditMixedContentAsync(List<String> textContents, List<Long> imageFileIds) {
        log.info("开始混合内容审核，文字数量：{}，图片数量：{}",
                CollectionUtils.isEmpty(textContents) ? 0 : textContents.size(),
                CollectionUtils.isEmpty(imageFileIds) ? 0 : imageFileIds.size());

        // 并行执行文字和图片审核
        CompletableFuture<Map<String, AliyunContentAuditUtil.AuditResult>> textFuture = auditTextsAsync(textContents);
        CompletableFuture<Map<Long, AliyunContentAuditUtil.AuditResult>> imageFuture = auditImagesByFileIdsAsync(imageFileIds);

        // 组合两个异步结果
        return textFuture.thenCombine(imageFuture, (textResults, imageResults) -> {
            MixedContentAuditResult result = new MixedContentAuditResult(textResults, imageResults);
            log.info("混合内容审核完成，文字：{}项，图片：{}项，整体结果：{}",
                    textResults.size(), imageResults.size(), result.isAllPass() ? "通过" : "未通过");
            return result;
        }).exceptionally(throwable -> {
            log.error("混合内容审核异常：{}", throwable.getMessage(), throwable);
            return new MixedContentAuditResult(new HashMap<>(), new HashMap<>());
        });
    }

    @Override
    public CompletableFuture<MerchantAuditResult> auditMerchantContentSequentialAsync(Map<String, String> textContentMap, List<Long> imageFileIds) {
        return CompletableFuture.supplyAsync(() -> {

            ContentAuditService.MerchantAuditResult result = new ContentAuditService.MerchantAuditResult();
            Map<String, AliyunContentAuditUtil.AuditResult> textResults = new HashMap<>();
            Map<Long, AliyunContentAuditUtil.AuditResult> imageResults = new HashMap<>();

            List<String> textFailureReasons = new ArrayList<>();
            boolean hasTextFailure = false;

            try {

                if (textContentMap != null && !textContentMap.isEmpty()) {
                    log.info("开始审核所有文字字段，总数：{}", textContentMap.size());

                    for (Map.Entry<String, String> entry : textContentMap.entrySet()) {
                        String fieldName = entry.getKey();
                        String content = entry.getValue();

                        if (!StringUtils.hasText(content)) {
                            log.info("跳过空文字字段：{}", fieldName);
                            continue;
                        }

                        log.info("正在审核文字字段：{}，内容：{}", fieldName,
                                content.length() > 20 ? content.substring(0, 20) + "..." : content);

                        try {
                            AliyunContentAuditUtil.AuditResult textResult = aliyunContentAuditUtil.scanText(content, null);
                            textResults.put(fieldName, textResult);

                            if (!textResult.isSuccess()) {
                                hasTextFailure = true;
                                String fieldDisplayName = getFieldDisplayName(fieldName);
                                // 简化失败原因，只显示字段名 + "审核失败"
                                String reason = fieldDisplayName + "审核失败";
                                textFailureReasons.add(reason);

                                // 记录失败字段
                                result.addFailedField(fieldName, content);

                            } else {
                                log.info("文字字段审核通过：{}", fieldName);
                            }

                        } catch (Exception e) {
                            hasTextFailure = true;
                            String fieldDisplayName = getFieldDisplayName(fieldName);
                            // 简化失败原因，只显示字段名 + "审核失败"
                            String reason = fieldDisplayName + "审核失败";
                            textFailureReasons.add(reason);

                            // 记录失败字段
                            result.addFailedField(fieldName, content);

                            // 创建失败的审核结果
                            AliyunContentAuditUtil.AuditResult failedResult = AliyunContentAuditUtil.AuditResult.failed("审核异常：" + e.getMessage());
                            textResults.put(fieldName, failedResult);
                        }
                    }


                    // 记录文字审核失败信息，但继续进行图片审核
                    if (hasTextFailure) {
                        log.warn("文字审核存在失败项，但继续进行图片审核。失败字段：{}，失败原因：{}",
                                result.getFailedFieldsSummary(), String.join("  ", textFailureReasons));
                    }
                }

                // 2. 继续审核图片内容（全部审核完，记录所有失败图片）
                if (!CollectionUtils.isEmpty(imageFileIds)) {
                    log.info("开始图片审核，图片数量：{}", imageFileIds.size());

                    for (Long fileId : imageFileIds) {
                        log.info("正在审核图片，文件ID：{}", fileId);

                        try {
                            // 获取图片URL
                            SimpleFileDTO fileDTO = fileService.getSimpleFile(fileId);
                            if (fileDTO == null || !StringUtils.hasText(fileDTO.getServerPath())) {
                                log.error("无法获取图片文件信息，文件ID：{}", fileId);
                                // 创建失败的审核结果，但不直接返回，继续审核其他图片
                                AliyunContentAuditUtil.AuditResult failedResult = AliyunContentAuditUtil.AuditResult.failed("无法获取图片文件信息");
                                imageResults.put(fileId, failedResult);
                                continue;
                            }

                            String imageUrl = "xxxxxxx/" + fileDTO.getServerPath();

                            // 调用同步审核方法
                            AliyunContentAuditUtil.AuditResult imageResult = aliyunContentAuditUtil.scanImage(imageUrl, null);
                            imageResults.put(fileId, imageResult);


                        } catch (Exception e) {
                            log.error("审核图片异常，文件ID：{}，错误：{}", fileId, e.getMessage(), e);
                            // 创建失败的审核结果，但不直接返回，继续审核其他图片
                            AliyunContentAuditUtil.AuditResult failedResult = AliyunContentAuditUtil.AuditResult.failed("图片审核异常：" + e.getMessage());
                            imageResults.put(fileId, failedResult);
                        }
                    }
                    
                    // 统计图片审核结果
                    long passedImages = imageResults.values().stream().mapToLong(r -> r.isSuccess() ? 1 : 0).sum();
                    long failedImages = imageResults.values().stream().mapToLong(r -> !r.isSuccess() ? 1 : 0).sum();
                    log.info("图片内容审核完成，总数：{}，通过：{}，失败：{}", imageResults.size(), passedImages, failedImages);
                }

                // 3. 综合判断审核结果
                List<String> allFailureReasons = new ArrayList<>();
                
                // 收集文字审核失败原因（去重）
                if (hasTextFailure) {
                    // 使用LinkedHashSet保持顺序并去重
                    Set<String> uniqueTextFailures = new LinkedHashSet<>(textFailureReasons);
                    allFailureReasons.addAll(uniqueTextFailures);
                }
                
                // 检查图片审核结果
                boolean hasImageFailure = imageResults.values().stream().anyMatch(r -> !r.isSuccess());
                if (hasImageFailure) {
                    // 简化图片失败提示，只显示"图片审核失败"
                    allFailureReasons.add("图片审核失败");
                    
                    // 详细日志记录具体失败的图片
                    for (Map.Entry<Long, AliyunContentAuditUtil.AuditResult> entry : imageResults.entrySet()) {
                        if (!entry.getValue().isSuccess()) {
                            log.warn("图片审核失败详情 - 文件ID：{}，原因：{}", entry.getKey(), entry.getValue().getMessage());
                        }
                    }
                }
                
                // 设置最终结果
                boolean overallSuccess = !hasTextFailure && !hasImageFailure;
                result.setSuccess(overallSuccess);
                
                if (!overallSuccess) {
                    result.setFailureReason(String.join("  ", allFailureReasons));
                    log.warn("商家信息审核存在失败项，文字失败：{}，图片失败：{}，详细原因：{}", 
                             hasTextFailure, hasImageFailure, result.getFailureReason());
                } else {
                    log.info("商家信息顺序审核完成，全部通过！文字字段：{}个，图片：{}张", textResults.size(), imageResults.size());
                }
                
                result.setTextResults(textResults);
                result.setImageResults(imageResults);
                return result;

            } catch (Exception e) {
                log.error("商家信息审核异常：{}", e.getMessage(), e);
                result.setSuccess(false);
                result.setFailureReason("审核服务异常：" + e.getMessage());
                result.setTextResults(textResults);
                result.setImageResults(imageResults);
                return result;
            }
        });
    }
    /**
     * 获取字段的显示名称
     */
    private String getFieldDisplayName(String fieldName) {
        switch (fieldName) {
            case "merchantName":
                return "商家名称";
            case "description":
                return "商家介绍";
            case "phone":
                return "联系电话";
            case "businessHours":
                return "营业时间";
            default:
                return "商家信息";
        }
    }
}
