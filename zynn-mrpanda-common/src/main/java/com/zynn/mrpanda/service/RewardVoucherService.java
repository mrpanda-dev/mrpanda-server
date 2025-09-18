package com.zynn.mrpanda.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zynn.mrpanda.model.dto.activity.VerifyVoucherDTO;
import com.zynn.mrpanda.model.entity.RewardVoucher;
import com.zynn.mrpanda.model.param.RewardVoucherParam;
import com.zynn.mrpanda.model.vo.activity.RewardVoucherVO;

/**
 * 奖励凭证服务接口
 */
public interface RewardVoucherService extends IService<RewardVoucher> {
    /**
     * 生成奖励凭证
     */
    Boolean generateVoucher(RewardVoucherParam dto);

    /**
     * 获取二维码
     */
    byte[] getQRCode(String voucherCode);

    /**
     * 核销凭证
     */
    RewardVoucherVO verifyVoucher(VerifyVoucherDTO dto);

    /**
     * 查询凭证状态
     */
    RewardVoucherVO getVoucherStatus(String voucherCode);
}
