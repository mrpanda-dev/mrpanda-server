package com.zynn.mrpanda.common.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import java.io.IOException;

/**
 * @author dingpengkai
 * @description: 敏感字段序列化器
 * @date 2024-10-09
 */
public class SensitiveFieldSerializer extends ToStringSerializer {
    @Override
    public void serialize(Object value, JsonGenerator gen, SerializerProvider provider)
            throws IOException {
        gen.writeString("[******]");
    }
}
