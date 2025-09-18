package com.zynn.mrpanda.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zynn.mrpanda.dao.mapper.MerchantAuditMapper;
import com.zynn.mrpanda.model.entity.MerchantAudit;
import com.zynn.mrpanda.service.MerchantAuditService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @author caibq
 * @date 2025/6/20
 * @description:
 */
@Slf4j
@Service
public class MerchantAuditServiceImpl extends ServiceImpl<MerchantAuditMapper, MerchantAudit> implements MerchantAuditService {

    @Override
    public MerchantAudit getLatestByMerchantAccountId(Long merchantAccountId) {
        LambdaQueryWrapper<MerchantAudit> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MerchantAudit::getMerchantAccountId, merchantAccountId)
                .eq(MerchantAudit::getIsDeleted, 0)
                .orderByDesc(MerchantAudit::getCreateTime)
                .last("LIMIT 1");
        return getOne(queryWrapper);
    }

    @Override
    public Long createMerchantAuditRecord(MerchantAudit merchantAudit) {
        boolean result = save(merchantAudit);
        if (result) {
            log.info("创建商家审核记录成功，ID：{}，商家账户ID：{}", merchantAudit.getId(), merchantAudit.getMerchantAccountId());
            return merchantAudit.getId();
        } else {
            log.error("创建商家审核记录失败，商家账户ID：{}", merchantAudit.getMerchantAccountId());
            return null;
        }
    }

    @Override
    public boolean updateAuditResult(Long id, Integer auditStatus, String failureReason, List<String> failedFieldNames, Map<String, String> failedFieldContents, Long failedImageFileId, String auditDetails) {
        LambdaUpdateWrapper<MerchantAudit> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(MerchantAudit::getId, id)
                .set(MerchantAudit::getAuditStatus, auditStatus)
                .set(MerchantAudit::getAuditTime, LocalDateTime.now());

        if (failureReason != null) {
            updateWrapper.set(MerchantAudit::getFailureReason, failureReason);
        }
        if (failedFieldNames != null && !failedFieldNames.isEmpty()) {
            updateWrapper.set(MerchantAudit::getFailedFieldNames, String.join(" ", failedFieldNames));
        }
        if (failedFieldContents != null && !failedFieldContents.isEmpty()) {
            updateWrapper.set(MerchantAudit::getFailedFieldDetails, JSONUtil.toJsonStr(failedFieldContents));
        }
        if (failedImageFileId != null) {
            updateWrapper.set(MerchantAudit::getFailedImageFileId, failedImageFileId);
        }
        if (auditDetails != null) {
            updateWrapper.set(MerchantAudit::getAuditDetails, auditDetails);
        }

        return update(updateWrapper);
    }
}
