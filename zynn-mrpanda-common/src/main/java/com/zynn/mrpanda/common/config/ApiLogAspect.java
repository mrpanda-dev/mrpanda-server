package com.zynn.mrpanda.common.config;

import com.zynn.mrpanda.common.util.Converter;
import com.zynn.mrpanda.common.util.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author dingpengkai
 * @description: 接口调用日志 AOP
 * @date 2024-08-29
 */
@Slf4j
@Aspect
@Order(20)
@Component
public class ApiLogAspect {

    // 定义一个切点：所有被 ApiLog 注解修饰的方法会织入advice
//    @Pointcut("execution(public * com.zynn.*.controller..*Controller.*(..))")
    @Pointcut("execution(public * com.zynn.mrpanda..controller..*Controller.*(..))")
    private void pointcut() {
    }

    // Before表示 advice() 将在目标方法执行前执行
    @Before("pointcut()")
    public void advice(JoinPoint joinPoint) {

        // 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();

        // uri
        String uri = request.getRequestURI();

        // 请求方法
        String method = request.getMethod();

        // 获取方法参数名称
        Signature signature = joinPoint.getSignature();
        MethodSignature methodSignature = (MethodSignature) signature;
        String[] parameterNames = methodSignature.getParameterNames();

        // 控制器方法参数列表
        Object[] args = joinPoint.getArgs();
        Map<String, Object> paramMap = new LinkedHashMap<>();
        for (int i = 0; i < args.length; i++) {
            if (args[i] instanceof ServletRequest
                    || args[i] instanceof ServletResponse
                    || args[i] instanceof MultipartFile) {
                continue;
            }
            //去除字符串中的空字符
            if (args[i] instanceof String) {
                args[i] = Converter.replaceBlank((String) args[i]);
            }
            paramMap.put(parameterNames[i], args[i]);
        }
//        // 当某些字段太敏感，或者是太长时，就不显示
//        SimplePropertyPreFilter filters = new SimplePropertyPreFilter();
//        filters.getExcludes().addAll(Sets.newHashSet("password", "file", "base64File"));
//        String param = JSON.toJSONString(paramMap, filters);

        log.info("[{}] 调用 [{}] 请求参数： {}", method, uri, JacksonUtil.json(paramMap));
    }

}
