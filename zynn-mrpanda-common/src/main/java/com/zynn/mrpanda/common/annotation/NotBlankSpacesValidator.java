package com.zynn.mrpanda.common.annotation;

import cn.hutool.core.util.ObjectUtil;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

/**
 * @Description:
 * @Author: XingWeiLei
 */
public class NotBlankSpacesValidator implements ConstraintValidator<NotBlankSpaces, String> {
    @Override
    public void initialize(NotBlankSpaces constraintAnnotation) {
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // 判断字符串是否全是空格
        return ObjectUtil.isNotEmpty(value) && ObjectUtil.isNotEmpty(value.trim());
    }
}