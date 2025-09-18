package com.zynn.mrpanda.common.util;

import cn.hutool.core.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import java.util.Locale;

/**
 * @Description: 用于获取国际化消息。
 * @Author: XingWeiLei
 */
@Component
public class MessageUtil {

    private static MessageSource messageSource;

    public static String getMessage(String messageKey, Object... dynamicValues) {
        return messageSource.getMessage(messageKey, dynamicValues, LocaleContextHolder.getLocale());
    }

    public static String getMessage(String messageKey, Locale locale, Object... dynamicValues) {
        return messageSource.getMessage(messageKey, dynamicValues, locale);
    }

    public static Boolean isDefaultLanguage() {
        return ObjectUtil.equals(LocaleContextHolder.getLocale(), Locale.CHINESE);
    }

    @Autowired
    public void setMessageSource(MessageSource messageSource1) {
        messageSource = messageSource1;
    }

}
