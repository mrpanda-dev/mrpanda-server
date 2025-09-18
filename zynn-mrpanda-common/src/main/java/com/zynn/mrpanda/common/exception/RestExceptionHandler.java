package com.zynn.mrpanda.common.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.zynn.mrpanda.common.enums.ResponseEnum;
import com.zynn.mrpanda.common.result.R;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;
import java.util.Objects;

/**
 * @description: 全局异常拦截处理
 * @author: dingpengkai
 * @date: 2024/5/30 16:30
 */
@Slf4j
@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<R<Void>> appException(AppException e) {
        log.error("自定义异常(AppException)：", e);
        return ResponseEntity.ok().body(R.fail(e.getCode(), e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<R<Void>> methodArgumentNotValidException(MethodArgumentNotValidException e) {
        String defaultMessage = Objects.requireNonNull(e.getBindingResult().getFieldError()).getDefaultMessage();
        log.error("参数校验异常(MethodArgumentNotValidException)：" + defaultMessage, e);
        return ResponseEntity.ok().body(R.badRequestError(defaultMessage));
    }

    @ExceptionHandler(value = BindException.class)
    public ResponseEntity<R<Void>> bindException(BindException e) {
        List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();
        String messages = StringUtils.join(fieldErrors.stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage).toArray(), ";");
        log.error("参数校验异常(BindException)：" + messages, e);
        return ResponseEntity.ok().body(R.badRequestError(messages));
    }

    @ExceptionHandler(value = IllegalArgumentException.class)
    public ResponseEntity<R<Void>> illegalArgumentException(IllegalArgumentException e) {
        String message = e.getMessage();
        log.error("非法参数异常 (IllegalArgumentException)：" + message, e);
        return ResponseEntity.ok().body(R.badRequestError(message));
    }

    @ExceptionHandler(value = HttpMessageNotReadableException.class)
    public ResponseEntity<R<Void>> httpMessageNotReadableException(HttpMessageNotReadableException e) {
        log.error("参数解析异常(HttpMessageNotReadableException)：", e);
        return ResponseEntity.ok().body(R.badRequestError("参数解析异常：" + e.getMessage()));
    }

    @ExceptionHandler(value = NotLoginException.class)
    public ResponseEntity<R<Void>> notLoginException(NotLoginException e) {
        log.error("未登录异常：", e);

        // 判断是否是被顶下线的情况
        if (e.getMessage() != null && e.getMessage().contains("已被顶下线")) {
            return ResponseEntity.ok().body(R.fail(ResponseEnum.TOKEN_KICKED_OUT.getCode(),
                    ResponseEnum.TOKEN_KICKED_OUT.getMessage()));
        }

        // 其他未登录情况
        return ResponseEntity.ok().body(R.fail(ResponseEnum.NO_LOGIN.getCode(),
                ResponseEnum.NO_LOGIN.getMessage()));
    }

    @ExceptionHandler(value = NotPermissionException.class)
    public ResponseEntity<R<Void>> notPermissionException(NotPermissionException e) {
        log.error("用户权限校验异常,", e);
        return ResponseEntity.ok().body(R.fail(ResponseEnum.NO_PERMISSION.getCode(),
                ResponseEnum.NO_PERMISSION.getMessage()));
    }

    @ExceptionHandler(value = NotRoleException.class)
    public ResponseEntity<R<Void>> notRoleException(NotRoleException e) {
        log.error("用户角色校验异常,", e);
        return ResponseEntity.ok().body(R.fail(ResponseEnum.NO_ROLE_PERMISSION.getCode(),
                ResponseEnum.NO_ROLE_PERMISSION.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<R<Void>> exception(Exception e) {
        // 将异常堆栈信息转化为字符串
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        e.printStackTrace(pw);
        String stackTrace = sw.toString();
        log.error(stackTrace);
//        return ResponseEntity.ok().body(R.internalError(stackTrace));
        // 所有异常统一处理
        return ResponseEntity.ok().body(R.internalError(ResponseEnum.SYSTEM_INNER_ERR.getMessage()));
    }

}
