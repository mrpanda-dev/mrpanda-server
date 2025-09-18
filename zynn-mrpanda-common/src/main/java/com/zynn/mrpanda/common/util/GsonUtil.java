package com.zynn.mrpanda.common.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.reflect.TypeUtils;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

/**
 * @author:  dingpengkai
 * @date:  2024/5/31 11:52
 */
@Slf4j
public final class GsonUtil {
    private GsonUtil() {

    }

    private static final class InnerGson {
        public static final Gson GSON;

        static {
            GSON = new GsonBuilder()
                            //关闭对 = & '' 等符号的转义
                            .disableHtmlEscaping()
                            .serializeNulls()
                            .setDateFormat("yyyy-MM-dd HH:mm:ss")
                            .create();
        }
    }

    public static Gson getGson() {
        return InnerGson.GSON;
    }

    /**
     * @param obj
     * @return
     */
    public static String json(Object obj) {
        return getGson().toJson(obj);
    }

    public static <T> T fromJson(String json, Class<T> classOfT) {
        return getGson().fromJson(json, classOfT);
    }

    /**
     * json字符串转 List
     * @param json
     * @param classOfT
     * @param <T>
     * @return
     */
    public static <T> List<T> fromJsonToList(String json, Class<T> classOfT) {
        ParameterizedType type = TypeUtils.parameterize(List.class, classOfT);
        return getGson().fromJson(json, type);
    }

    public static <T> List<T> convertJsonToList(String json, Class clazz) {
        Type type = new ParameterizedTypeImpl(clazz);
        return getGson().fromJson(json, type);
    }

    public static class ParameterizedTypeImpl implements ParameterizedType {
        Class clazz;

        public ParameterizedTypeImpl(Class clz) {
            clazz = clz;
        }

        @Override
        public Type[] getActualTypeArguments() {
            return new Type[] {clazz};
        }

        @Override
        public Type getRawType() {
            return List.class;
        }

        @Override
        public Type getOwnerType() {
            return null;
        }
    }

}

