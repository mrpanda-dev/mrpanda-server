package com.zynn.mrpanda.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.entity.MerchantAudit;

import java.util.List;
import java.util.Map;

/**
 * @author caibq
 * @date 2025/6/20
 * @description: 店铺信息审核工具类
 */
public interface MerchantAuditService extends IService<MerchantAudit> {
    /**
     * 根据商家账户ID获取最新的审核记录
     */
    MerchantAudit getLatestByMerchantAccountId(Long merchantAccountId);

    /**
     * 创建商家审核记录
     */
    Long createMerchantAuditRecord(MerchantAudit merchantAudit);

    /**
     * 更新审核结果（支持多字段失败）
     */
    boolean updateAuditResult(Long id, Integer auditStatus, String failureReason,
                              List<String> failedFieldNames, Map<String, String> failedFieldContents,
                              Long failedImageFileId, String auditDetails);


}
