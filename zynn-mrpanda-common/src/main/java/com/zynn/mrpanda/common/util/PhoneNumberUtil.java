package com.zynn.mrpanda.common.util;

import org.apache.commons.lang3.StringUtils;

/**
 * @author caibq
 * @date 2025/8/18
 * @description:
 */
public class PhoneNumberUtil {


    /**
     * 规范化手机号码为E.164格式
     */
    public static String normalizePhoneNumber(String phoneNumber) {
        if (StringUtils.isBlank(phoneNumber)) {
            return phoneNumber;
        }

        // 移除所有空格、横线等符号
        String cleanNumber = phoneNumber.replaceAll("[\\s\\-\\(\\)]", "");

        // 移除前导+号
        if (cleanNumber.startsWith("+")) {
            cleanNumber = cleanNumber.substring(1);
        }

        return cleanNumber;
    }

    /**
     * 判断是否为国内手机号
     */
    public static boolean isDomesticNumber(String phoneNumber) {
        String normalized = normalizePhoneNumber(phoneNumber);
        if (StringUtils.isBlank(normalized)) {
            return false;
        }

        // 以86开头或者11位数字（默认国内）
        return normalized.startsWith("86") || (normalized.length() == 11 && normalized.matches("^1[3-9]\\d{9}$"));
    }

    /**
     * 判断是否为香港手机号
     */
    public static boolean isHongKongNumber(String phoneNumber) {
        String normalized = normalizePhoneNumber(phoneNumber);
        return StringUtils.isNotBlank(normalized) && normalized.startsWith("852");
    }

    /**
     * 判断是否为国际手机号
     */
    public static boolean isInternationalNumber(String phoneNumber) {
        return !isDomesticNumber(phoneNumber);
    }

    /**
     * 获取国家/地区代码
     */
    public static String getCountryCode(String phoneNumber) {
        String normalized = normalizePhoneNumber(phoneNumber);
        if (StringUtils.isBlank(normalized)) {
            return null;
        }

        if (normalized.startsWith("86")) {
            return "86";
        } else if (normalized.startsWith("852")) {
            return "852";
        } else if (normalized.startsWith("853")) {
            return "853";
        } else if (normalized.startsWith("886")) {
            return "886";
        }

        // 其他国际号码，取前1-4位作为国家代码
        if (normalized.length() >= 10) {
            for (int i = 1; i <= Math.min(4, normalized.length() - 7); i++) {
                String code = normalized.substring(0, i);
                if (isValidCountryCode(code)) {
                    return code;
                }
            }
        }

        return null;
    }

    /**
     * 简单的国家代码验证（可扩展）
     */
    private static boolean isValidCountryCode(String code) {
        // 这里可以维护一个完整的国家代码列表
        return code.matches("^[1-9]\\d{0,3}$");
    }

    /**
     * 格式化显示手机号（脱敏）
     */
    public static String maskPhoneNumber(String phoneNumber) {
        if (StringUtils.isBlank(phoneNumber) || phoneNumber.length() < 7) {
            return phoneNumber;
        }

        String normalized = normalizePhoneNumber(phoneNumber);
        if (normalized.length() <= 7) {
            return normalized;
        }

        int len = normalized.length();
        return normalized.substring(0, 3) + "****" + normalized.substring(len - 4);
    }
}
