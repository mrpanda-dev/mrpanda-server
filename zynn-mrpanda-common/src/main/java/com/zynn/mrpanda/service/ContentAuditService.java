package com.zynn.mrpanda.service;

import com.zynn.mrpanda.common.contentaudit.AliyunContentAuditUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * @author caibq
 * @date 2025/6/19
 * @description: 内容审核服务
 */
public interface ContentAuditService {

    /**
     * 文字内容异步审核
     *
     * @param textContents 文字内容列表
     * @return 文字审核结果映射 Map<content, AuditResult>
     */
    CompletableFuture<Map<String, AliyunContentAuditUtil.AuditResult>> auditTextsAsync(List<String> textContents);

    /**
     * 图片内容异步审核（基于文件ID）
     *
     * @param imageFileIds 图片文件ID列表
     * @return 图片审核结果映射 Map<fileId, AuditResult>
     */
    CompletableFuture<Map<Long, AliyunContentAuditUtil.AuditResult>> auditImagesByFileIdsAsync(List<Long> imageFileIds);

    /**
     * 混合内容异步审核（文字+图片，基于文件ID）
     *
     * @param textContents 文字内容列表
     * @param imageFileIds 图片文件ID列表
     * @return 混合审核结果
     */
    CompletableFuture<MixedContentAuditResult> auditMixedContentAsync(List<String> textContents, List<Long> imageFileIds);

    /**
     * 商家信息审核（文字+图片，顺序审核，遇错即停）
     * 对外异步，内部顺序执行
     *
     * @param textContentMap 文字内容映射 Map<字段名, 文字内容>
     * @param imageFileIds 图片文件ID列表
     * @return 商家审核结果
     */
    CompletableFuture<MerchantAuditResult> auditMerchantContentSequentialAsync(Map<String, String> textContentMap, List<Long> imageFileIds);


    /**
     * 混合内容审核结果封装类
     */
    class MixedContentAuditResult {
        private Map<String, AliyunContentAuditUtil.AuditResult> textResults;      // 文字审核结果
        private Map<Long, AliyunContentAuditUtil.AuditResult> imageResults;       // 图片审核结果 Map<fileId, result>
        private long timestamp;

        public MixedContentAuditResult() {
            this.timestamp = System.currentTimeMillis();
        }

        public MixedContentAuditResult(Map<String, AliyunContentAuditUtil.AuditResult> textResults,
                                       Map<Long, AliyunContentAuditUtil.AuditResult> imageResults) {
            this.textResults = textResults != null ? textResults : new java.util.HashMap<>();
            this.imageResults = imageResults != null ? imageResults : new java.util.HashMap<>();
            this.timestamp = System.currentTimeMillis();
        }

        /**
         * 判断整体审核是否通过
         */
        public boolean isAllPass() {
            boolean textPass = textResults.values().stream().allMatch(AliyunContentAuditUtil.AuditResult::isSuccess);
            boolean imagePass = imageResults.values().stream().allMatch(AliyunContentAuditUtil.AuditResult::isSuccess);
            return textPass && imagePass;
        }

        /**
         * 获取失败的审核项
         */
        public List<String> getFailedItems() {
            List<String> failed = new java.util.ArrayList<>();

            textResults.entrySet().stream()
                    .filter(entry -> entry.getValue().isFailed())
                    .forEach(entry -> failed.add("文字:" + entry.getKey().substring(0, Math.min(entry.getKey().length(), 20)) + "..."));

            imageResults.entrySet().stream()
                    .filter(entry -> entry.getValue().isFailed())
                    .forEach(entry -> failed.add("图片ID:" + entry.getKey()));

            return failed;
        }

        /**
         * 获取审核状态
         */
        public com.zynn.mrpanda.common.enums.AuditStatusEnum getOverallStatus() {
            if (isAllPass()) {
                return com.zynn.mrpanda.common.enums.AuditStatusEnum.AUDIT_SUCCESS;
            }

            boolean hasReview = textResults.values().stream().anyMatch(AliyunContentAuditUtil.AuditResult::isReviewing) ||
                    imageResults.values().stream().anyMatch(AliyunContentAuditUtil.AuditResult::isReviewing);

            return hasReview ? com.zynn.mrpanda.common.enums.AuditStatusEnum.AUDITING : com.zynn.mrpanda.common.enums.AuditStatusEnum.AUDIT_FAILED;
        }

        // Getters and Setters
        public Map<String, AliyunContentAuditUtil.AuditResult> getTextResults() { return textResults; }
        public void setTextResults(Map<String, AliyunContentAuditUtil.AuditResult> textResults) { this.textResults = textResults; }
        public Map<Long, AliyunContentAuditUtil.AuditResult> getImageResults() { return imageResults; }
        public void setImageResults(Map<Long, AliyunContentAuditUtil.AuditResult> imageResults) { this.imageResults = imageResults; }
        public long getTimestamp() { return timestamp; }
        public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    }
    /**
     * 商家审核结果封装类
     */
    @Getter
    @Setter
    class MerchantAuditResult {
        private boolean success;                    // 整体是否成功
        private String failureReason;              // 失败原因
        private List<String> failedFieldNames;     // 失败的字段名称列表
        private Map<String, String> failedFieldContents; // 失败字段及其内容 Map<字段名, 内容>
        private Long failedImageFileId;            // 失败的图片文件ID
        private Map<String, AliyunContentAuditUtil.AuditResult> textResults;  // 所有文字审核结果
        private Map<Long, AliyunContentAuditUtil.AuditResult> imageResults;   // 所有图片审核结果
        private long timestamp;

        // 默认构造函
        public MerchantAuditResult() {
            this.timestamp = System.currentTimeMillis();
            this.failedFieldNames = new ArrayList<>();           // 必须初始化
            this.failedFieldContents = new HashMap<>();          // 必须初始化
            this.textResults = new HashMap<>();                  // 添加初始化
            this.imageResults = new HashMap<>();                 // 添加初始化
        }

        /**
         * 添加失败字段
         */
        public void addFailedField(String fieldName, String content) {
            // 防御性编程，确保集合已初始化
            if (this.failedFieldNames == null) {
                this.failedFieldNames = new ArrayList<>();
            }
            if (this.failedFieldContents == null) {
                this.failedFieldContents = new HashMap<>();
            }

            if (!this.failedFieldNames.contains(fieldName)) {
                this.failedFieldNames.add(fieldName);
            }
            this.failedFieldContents.put(fieldName, content);
        }

        /**
         * 获取失败字段摘要信息
         */
        public String getFailedFieldsSummary() {
            if (failedFieldNames == null || failedFieldNames.isEmpty()) {
                return null;
            }
            return String.join(",", failedFieldNames);
        }

    }

}
