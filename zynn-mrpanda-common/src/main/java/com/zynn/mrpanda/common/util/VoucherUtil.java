package com.zynn.mrpanda.common.util;

import cn.hutool.core.util.IdUtil;
import cn.hutool.crypto.digest.HMac;
import cn.hutool.crypto.digest.HmacAlgorithm;

/**
 * 凭证工具类
 */
public class VoucherUtil {
    private static final String SECRET_KEY = "zynn-mrpanda-voucher-secret";

    /**
     * 生成凭证编号
     */
    public static String generateVoucherCode() {
        return IdUtil.getSnowflakeNextIdStr();
    }

    /**
     * 生成二维码内容（包含签名）
     */
    public static String generateQRContent(String voucherCode) {
        long timestamp = System.currentTimeMillis();
        String data = voucherCode + "|" + timestamp;
        String signature = generateSignature(data);
        return data + "|" + signature;
    }

    /**
     * 验证二维码内容
     */
    public static boolean verifyQRContent(String qrContent) {
        try {
            String[] parts = qrContent.split("\\|");
            if (parts.length != 3) {
                return false;
            }

            String voucherCode = parts[0];
            String timestamp = parts[1];
            String signature = parts[2];

            String data = voucherCode + "|" + timestamp;
            String expectedSignature = generateSignature(data);

            return signature.equals(expectedSignature);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 从二维码内容中提取凭证编号
     */
    public static String extractVoucherCode(String qrContent) {
        try {
            String[] parts = qrContent.split("\\|");
            return parts.length >= 1 ? parts[0] : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 生成签名
     */
    private static String generateSignature(String data) {
        HMac hMac = new HMac(HmacAlgorithm.HmacSHA256, SECRET_KEY.getBytes());
        return hMac.digestHex(data);
    }
}
