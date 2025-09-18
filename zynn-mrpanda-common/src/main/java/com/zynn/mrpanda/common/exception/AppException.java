package com.zynn.mrpanda.common.exception;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import org.apache.commons.lang3.ArrayUtils;

/**
 * @description: 通用自定义异常
 * @author:  dingpengkai
 * @date:  2024/5/30 16:19
 */
public class AppException extends RuntimeException {
    //异常编号
    private int code;

    private AppException(int code, String messgge, Throwable cause) {
        super(messgge, cause);
        this.code = code;
    }

    public static AppException ofError(ResponseEnum error) {
        return AppException.builder().code(error.getCode()).message(error.getMessage()).build();
    }
    public static AppException ofInternal(ResponseEnum error) {
        return AppException.builder().code(error.getCode()).message(error.getMessage()).build();
    }

    /**
     * 动态参数的异常处理
     * @param error
     * @param args：动态参数数组
     * @return
     */
    public static AppException ofInternal(ResponseEnum error, Object... args) {
        return AppException.builder().code(error.getCode()).message(error.getMessage(args)).build();
    }

    public static AppException ofInternal(String message, Throwable cause) {
        return AppException.builder().code(ResponseEnum.BIZ_ERR.getCode()).cause(cause).message(message)
                        .build();
    }

    public static AppException ofInternal(String message) {
        return AppException.builder().code(ResponseEnum.BIZ_ERR.getCode()).message(message).build();
    }

    public static AppException ofInternal(String errorMsgTemplate, Object... params) {
        return AppException.builder().code(ResponseEnum.BIZ_ERR.getCode()).message(StrUtil.format(errorMsgTemplate,
                params)).build();
    }

    public static AppException ofInternal(Throwable cause) {
        return AppException.builder().code(ResponseEnum.BIZ_ERR.getCode()).message(cause.getMessage()).cause(cause)
                        .build();
    }

    public static AppException ofInternal() {
        return AppException.builder().code(ResponseEnum.BIZ_ERR.getCode())
                .message(ResponseEnum.BIZ_ERR.getMessage()).build();
    }

    /**
     * builder
     *
     * @return builder
     */
    public static AppExceptionBuilder builder() {
        return new AppExceptionBuilder();
    }

    /**
     * inner builder
     */
    public static class AppExceptionBuilder {
        private int code;
        private String message;
        private Throwable cause;

        public AppExceptionBuilder code(final int code) {
            this.code = code;
            return this;
        }

        public AppExceptionBuilder message(String message, Object... args) {
            Assert.notNull(message, "message cannot be null");
            if (ArrayUtils.isNotEmpty(args)) {
                this.message = StrUtil.format(message, args);
            } else {
                this.message = message;
            }
            return this;
        }

        public AppExceptionBuilder cause(final Throwable cause) {
            this.cause = cause;
            return this;
        }

        public AppException build() {
            Assert.notEmpty(message, "error message cannot be empty");
            return new AppException(code, message, cause);
        }
    }

    public int getCode() {
        return code;
    }

}
