package com.zynn.mrpanda.common.filter;

import cn.hutool.core.text.StrPool;
import com.google.common.collect.Maps;
import com.zynn.mrpanda.common.util.Converter;
import com.zynn.mrpanda.common.util.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.util.ContentCachingRequestWrapper;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Enumeration;
import java.util.Map;

/**
 * @author dingpengkai
 * @date 2024-08-28
 */
@Deprecated
@Slf4j
public class RequestLogFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        // Wrapper 封装 Request 和 Response
        ContentCachingRequestWrapper cachingRequest = new ContentCachingRequestWrapper(request);

        // 继续执行请求链
        chain.doFilter(cachingRequest, response);

        Map<String, Object> paramMap = Maps.newLinkedHashMap();

        Enumeration<String> parameterNames = request.getParameterNames();
        while (parameterNames.hasMoreElements()) {
            String paramName = parameterNames.nextElement();
            String[] paramValues = request.getParameterValues(paramName);
            paramMap.put(paramName, String.join(", ", paramValues));
        }

        // 请求方法
        String method = request.getMethod();

        // URI
        String uri = request.getRequestURI();
        // 请求体
        byte[] requestContent = cachingRequest.getContentAsByteArray();

        String body = StrPool.EMPTY_JSON;
        if (requestContent.length > 0) {
            body = Converter.replaceBlank(new String(requestContent));
        }

        log.info("[{}] 调用 [{}] RequestParam: {} , RequestBody: {}", method, uri, JacksonUtil.json(paramMap), body);

    }
}
