package org.example.lotterysystem.common.Converter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.AbstractJsonHttpMessageConverter;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.util.Arrays;

@Component
public class MultipartJackson2HttpMessageConverter extends AbstractJsonHttpMessageConverter {

    private final JsonMapper jsonMapper;

    public MultipartJackson2HttpMessageConverter(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
        setSupportedMediaTypes(Arrays.asList(
                MediaType.APPLICATION_OCTET_STREAM,
                MediaType.TEXT_PLAIN,
                MediaType.APPLICATION_JSON));
    }

    // 只承担「读」：响应序列化继续交给 JacksonJsonHttpMessageConverter
    @Override
    public boolean canWrite(Class<?> clazz, MediaType mediaType) {
        return false;
    }

    @Override
    public boolean canRead(Class<?> clazz, MediaType mediaType) {
        // 不劫持 String，避免把普通文本响应读成对象
        return clazz != null
                && !CharSequence.class.isAssignableFrom(clazz)
                && super.canRead(clazz, mediaType);
    }

    @Override
    protected Object readInternal(Type type, Reader reader) throws Exception {
        return jsonMapper.readValue(reader, jsonMapper.getTypeFactory().constructType(type));
    }

    @Override
    protected void writeInternal(Object object, Type type, Writer writer) throws Exception {
        throw new UnsupportedOperationException("只用于读取 multipart part");
    }
}
