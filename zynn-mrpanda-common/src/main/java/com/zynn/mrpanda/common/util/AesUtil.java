package com.zynn.mrpanda.common.util;

import cn.hutool.crypto.Mode;
import cn.hutool.crypto.Padding;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.exception.AppException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Base64;

/**
 * AES加解密工具类
 * 基于hutool实现，支持移动端加密、后端解密场景
 *
 * @author
 */
@Slf4j
public class AesUtil {

    /**
     * AES密钥 (Base64编码)
     */
    private static final String SECRET_KEY = "zynn2025mrpanda98765432101234569";

    /**
     * AES加密实例
     */
    private static final AES aes = new AES(Mode.ECB, Padding.PKCS5Padding, SECRET_KEY.getBytes());
    /**
     * AES加密 - 返回Base64字符串
     *
     * @param content 待加密内容
     * @return 加密后的Base64字符串，输入为空时返回原值
     */
    public static String encrypt(String content) {
        if (StringUtils.isBlank(content)) {
            return content;
        }

        try {
            return aes.encryptBase64(content);
        } catch (Exception e) {
            log.error("AES加密失败: {}", e.getMessage(), e);
            throw new RuntimeException("加密失败", e);
        }
    }

    /**
     * AES解密 - 解密Base64字符串
     *
     * @param content 待解密的Base64字符串
     * @return 解密后的原文，输入为空时返回原值
     */
    public static String decrypt(String content) {
        if (StringUtils.isBlank(content)) {
            return content;
        }

        try {
            return aes.decryptStr(content);
        } catch (Exception e) {
            log.error("AES解密失败: {}", e.getMessage(), e);
            throw AppException.ofInternal(ResponseEnum.ARGUMENT_NOT_VALID);
        }
    }

    /**
     * 测试加解密功能
     */
    public static void main(String[] args) {
        String testData = "{\n" +
                "    \"sessionId\":234,\n" +
                "    \"areaId\": 你好\n" +
                "}";

        System.out.println("原始数据: " + testData);

        String encrypted = encrypt(testData);
        System.out.println("加密后: " + encrypted);

        String decrypted = decrypt("lONL3koRXUpoOd44RW8Hig==");
        System.out.println("解密后: " + decrypted);
    }
}