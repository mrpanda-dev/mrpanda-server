package com.zynn.mrpanda.common.config;

import com.zynn.mrpanda.common.I18NLocaleResolver;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

/**
 * @Description:
 * @Author: XingWeiLei
 */
@Configuration
public class I18nConfiguration {

    @Bean
    public org.springframework.web.servlet.LocaleResolver localeResolver(){
        return new I18NLocaleResolver();
    }

    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:i18n/messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setDefaultLocale(java.util.Locale.CHINESE);
        // 缓存时间
        messageSource.setCacheSeconds(3600*24);
        return messageSource;
    }
    @Bean
    public LocalValidatorFactoryBean validator(MessageSource messageSource) {
        LocalValidatorFactoryBean validatorFactoryBean = new LocalValidatorFactoryBean();
        validatorFactoryBean.setValidationMessageSource(messageSource);
        return validatorFactoryBean;
    }


}
