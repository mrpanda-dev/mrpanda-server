package com.zynn.mrpanda.common.util;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * @author: dingpengkai
 * @date: 2024/5/31 11:11
 */
public class JacksonUtil {
    private JacksonUtil() {

    }

    public static ObjectMapper getObjectMapper() {
        return InnerJackson.MAPPER;
    }

    private static final class InnerJackson {
        private static final ObjectMapper MAPPER;

        static {
            MAPPER = new ObjectMapper();
            MAPPER.registerModule(javaTimeModule());
            MAPPER.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
            MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            MAPPER.configure(JsonParser.Feature.ALLOW_UNQUOTED_FIELD_NAMES, true);
        }
    }

    /**
     * 对象转换成json
     *
     * @param obj 对象
     * @return json字符串
     */
    public static String json(Object obj) {
        try {
            return getObjectMapper().writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("convert to json error.", e);
        }
    }


    /**
     * json串转JAVA对象
     *
     * @param content   json串
     * @param valueType 对象类
     * @param <T>       对象类型
     * @return 对象
     */
    public static <T> T parse(String content, Class<T> valueType) {
        try {
            return getObjectMapper().readValue(content, valueType);
        } catch (Exception e) {
            throw new RuntimeException("parse json error.", e);
        }
    }

    /**
     * json串转JAVA对象
     *
     * @param content       json串
     * @param typeReference 对象类
     * @param <T>           对象类型
     * @return 对象
     */
    public static <T> T parse(String content, TypeReference<T> typeReference) {
        try {
            return getObjectMapper().readValue(content, typeReference);
        } catch (Exception e) {
            throw new RuntimeException("parse json error.", e);
        }
    }

    /**
     * json 解析成 JsonNode
     *
     * @param content json串
     * @return 对象
     */
    public static JsonNode parse(String content) {
        try {
            return getObjectMapper().readTree(content);
        } catch (Exception e) {
            throw new RuntimeException("parse json error.", e);
        }
    }

    /**
     * 解析为列表 (单层级)
     *
     * @param json json串
     * @param <T>  列表中数据类型
     * @return 列表
     */
    public static <T> List<T> parseList(final String json, Class<T> clazz) {
        if (StringUtils.isBlank(json)) {
            return null;
        }
        try {
            JavaType javaType = getObjectMapper().getTypeFactory().constructParametricType(List.class, clazz);
            return getObjectMapper().readValue(json, javaType);
        } catch (Exception e) {
            throw new RuntimeException("parse json to list error.", e);
        }
    }


    /**
     * 对时间解析格式的定义
     *
     * @return 时间格式解析
     */
    public static JavaTimeModule javaTimeModule() {

        final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        JavaTimeModule timeModule = new JavaTimeModule();

        timeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(dateTimeFormatter));
        timeModule.addSerializer(LocalDate.class, new LocalDateSerializer(dateFormatter));
        timeModule.addSerializer(LocalTime.class, new LocalTimeSerializer(timeFormatter));

        timeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(dateTimeFormatter));
        timeModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(dateFormatter));
        timeModule.addDeserializer(LocalTime.class, new LocalTimeDeserializer(timeFormatter));

        return timeModule;
    }

}

