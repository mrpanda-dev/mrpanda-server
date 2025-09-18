package com.zynn.mrpanda.common.util;

import cn.hutool.core.codec.Base64;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.asymmetric.AsymmetricAlgorithm;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.asymmetric.RSA;
import org.apache.commons.lang3.tuple.Pair;

import java.security.KeyPair;

/**
 * RSA 非对称加密工具类
 *
 * @author dingpengkai
 * @date 2024-11-11
 */
public class RSAUtil {
    /**
     * 公钥加密（解密就要用到对应的私钥）
     *
     * @param msg    明文信息
     * @param pubKey 公钥，用来加密明文
     * @return
     */
    public static String encryptByPublic(String msg, String pubKey) {
        RSA rsa = new RSA(AsymmetricAlgorithm.RSA_ECB_PKCS1.getValue(), null, pubKey);
        return rsa.encryptBase64(msg, KeyType.PublicKey);
    }

    /**
     * 私钥解密
     *
     * @param encryptMsg 公钥加密的密文
     * @param priKey     私钥，用来解密密文
     * @return
     */
    public static String decryptByPrivate(String encryptMsg, String priKey) {
        RSA rsa = new RSA(AsymmetricAlgorithm.RSA_ECB_PKCS1.getValue(), priKey, null);
        return rsa.decryptStr(encryptMsg, KeyType.PrivateKey);
    }

    /**
     * 私钥加密（解密就要用到对应的公钥）
     *
     * @param msg    明文信息
     * @param priKey 私钥，用来加密明文
     * @return
     */
    public static String encryptByPrivate(String msg, String priKey) {
        RSA rsa = new RSA(AsymmetricAlgorithm.RSA_ECB_PKCS1.getValue(), priKey, null);
        return rsa.encryptBase64(msg, KeyType.PrivateKey);
    }

    /**
     * 公钥解密
     *
     * @param encryptMsg 密文
     * @param pubKey     公钥，用来解密
     * @return
     */
    public static String decryptByPublic(String encryptMsg, String pubKey) {
        RSA rsa = new RSA(AsymmetricAlgorithm.RSA_ECB_PKCS1.getValue(), null, pubKey);
        return rsa.decryptStr(encryptMsg, KeyType.PublicKey);
    }

    /**
     * 获取密钥对
     *
     * @return
     */
    public static Pair<String, String> generateKeyPair() {
        KeyPair pair = SecureUtil.generateKeyPair("RSA");
        String publicKey = Base64.encode(pair.getPublic().getEncoded());
        String privateKey = Base64.encode(pair.getPrivate().getEncoded());
        return Pair.of(publicKey, privateKey);
    }
}
