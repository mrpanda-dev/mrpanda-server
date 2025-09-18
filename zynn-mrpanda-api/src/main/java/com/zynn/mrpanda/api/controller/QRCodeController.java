package com.zynn.mrpanda.api.controller;

import com.zynn.mrpanda.common.result.R;
import com.zynn.mrpanda.common.util.QRCodeUtil;
import com.zynn.mrpanda.dao.mapper.QrCodeMapper;
import com.zynn.mrpanda.model.entity.QrCode;
import com.zynn.mrpanda.service.UnifiedAuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * @author caibq
 * @date 2025/6/24
 * @description: 二维码
 */
@Slf4j
@RestController
@RequestMapping("/qr-code")
public class QRCodeController {


    @Autowired
    private UnifiedAuthService unifiedAuthService;

    @Autowired
    private QrCodeMapper qrCodeMapper;


    /**
     * 根据传参生成二维码
     */
    @RequestMapping("/generate")
    public R<String> generateQRCode() throws Exception {
        Long merchantId = unifiedAuthService.currentUserId();
        QrCode qrCode = qrCodeMapper.selectByAccountId(merchantId);
        if (Objects.isNull(qrCode)) {
            byte[] qrCodeBytes = QRCodeUtil.generateQRCode(String.valueOf(merchantId));

            String base64QRCode = "data:image/png;base64," +
                    java.util.Base64.getEncoder().encodeToString(qrCodeBytes);
            QrCode qrCode1 = new QrCode();
            qrCode1.setAccountId(merchantId);
            qrCode1.setQrCodeBase64(base64QRCode);
            qrCodeMapper.saveOrUpdate(qrCode1);
            return R.ok(base64QRCode);
        }
        return R.ok(qrCode.getQrCodeBase64());

    }



}
