package com.zynn.mrpanda.common;

import cn.hutool.core.util.ObjectUtil;
import org.apache.commons.lang.StringUtils;
import org.springframework.web.servlet.LocaleResolver;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Locale;

/**
 * @Description: 拦截请求，设置语言
 * @Author: XingWeiLei
 */
public class I18NLocaleResolver implements LocaleResolver {
    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        //获取请求中的语言参数
        String language = request.getHeader("language");
        Locale locale = Locale.CHINESE;
        if (ObjectUtil.equals(language, "zh_TW")) {
            // 如果请求头中携带了国际化的参数，创建对应的 Locale 对象
            locale = Locale.TRADITIONAL_CHINESE;
        } else if (ObjectUtil.equals(language, "en_US")){
            //如果没有，使用默认的中文简体。
            locale = Locale.US;
        }
        return locale;
    }

    @Override
    public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {

    }
}
