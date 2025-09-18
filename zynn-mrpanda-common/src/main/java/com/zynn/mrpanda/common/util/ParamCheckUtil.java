package com.zynn.mrpanda.common.util;

import com.zynn.mrpanda.common.exception.AppException;
import org.springframework.util.CollectionUtils;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @description: 参数校验器
 * @author:  dingpengkai
 * @date:  2024/6/5 14:34
 */
public final class ParamCheckUtil {
    private ParamCheckUtil() {

    }
    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    public static <T> void check(T parameter) {
        Set<ConstraintViolation<T>> constraintViolations = VALIDATOR.validate(parameter);
        if (!CollectionUtils.isEmpty(constraintViolations)) {
            String details = constraintViolations.stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining("; "));
            throw AppException.ofInternal(details);
        }
    }

}
