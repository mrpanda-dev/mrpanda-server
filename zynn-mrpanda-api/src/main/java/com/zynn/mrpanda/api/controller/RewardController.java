package com.zynn.mrpanda.api.controller;

import com.google.zxing.WriterException;
import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.common.util.QRCodeUtil;
import com.zynn.mrpanda.model.entity.QrCode;
import com.zynn.mrpanda.model.entity.RewardVoucher;
import com.zynn.mrpanda.model.mq.PointsChangeMessage;
import com.zynn.mrpanda.model.param.RewardVoucherParam;
import com.zynn.mrpanda.model.vo.RewardVO;
import com.zynn.mrpanda.model.vo.activity.RewardVoucherVO;
import com.zynn.mrpanda.service.RewardVoucherService;
import com.zynn.mrpanda.service.UnifiedAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.validation.Valid;
import org.springframework.http.HttpHeaders;

import java.io.IOException;
import java.util.Objects;

/**
 * 奖励相关接口
 */
@Slf4j
@RestController
@RequestMapping("/reward")
public class RewardController {
    @Resource
    private RewardVoucherService rewardVoucherService;

    @Autowired
    private UnifiedAuthService unifiedAuthService;

//    /**
//     * 领取奖励  内部使用接口
//     */
//    @PostMapping("/generate")
//    public R<RewardVoucherVO> generateVoucher(@Valid @RequestBody RewardVoucherParam param) {
//        RewardVoucherVO voucher = rewardVoucherService.generateVoucher(param);
//        return R.ok(voucher);
//    }

    /**
     * 获取奖励的二维码（二维码存的奖励凭证）
     */
    @GetMapping("/qrcode")
    public R<RewardVO> getQRCode(@RequestParam Long sessionId) throws IOException, WriterException {
        Long userId = unifiedAuthService.currentUserId();
        String voucherCode = rewardVoucherService.lambdaQuery().eq(RewardVoucher::getUserId, userId).eq(RewardVoucher::getSessionId, sessionId).one().getVoucherCode();

        byte[] qrCodeBytes = QRCodeUtil.generateQRCode(voucherCode);
        RewardVO rewardVO = new RewardVO();
        String base64QRCode = "data:image/png;base64," +
                java.util.Base64.getEncoder().encodeToString(qrCodeBytes);
        rewardVO.setQrCode(base64QRCode);
        rewardVO.setEarnedPoints(10);
        return R.ok(rewardVO);
    }

    /**
     * 查询凭证状态
     */
    @GetMapping("/status")
    public R<RewardVoucherVO> getVoucherStatus(@RequestParam String voucherCode) {
        RewardVoucherVO voucher = rewardVoucherService.getVoucherStatus(voucherCode);
        return R.ok(voucher);
    }


}
