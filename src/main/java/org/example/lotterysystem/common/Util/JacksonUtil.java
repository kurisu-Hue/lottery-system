package org.example.lotterysystem.common.Util;

import org.springframework.boot.json.AbstractJsonParser;
import org.springframework.boot.json.JsonParseException;
import org.springframework.util.ReflectionUtils;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.concurrent.Callable;

//序列化
public class JacksonUtil {
    //实现单例
    private JacksonUtil() {
    }

    private final static ObjectMapper OBJECT_MAPPER;
    static {
        OBJECT_MAPPER = new ObjectMapper();
    }

    public static ObjectMapper getObjectMapper() {
        return OBJECT_MAPPER;
    }

    private static  <T> T tryParse(Callable<T> parser) {
    return tryParse(parser,JsonParseException.class);
    }

    private static  <T> T tryParse(Callable<T> parser, Class<? extends Exception> check) {
        try {
            return parser.call();
        }
        catch (Exception ex) {
            if (check.isInstance(ex)) {
                throw new JsonParseException(ex);
            }

            throw new IllegalStateException(ex);
        }
    }
    //序列化
    public static String writeValueAsString(Object value) {
        return JacksonUtil.tryParse(()->
                JacksonUtil.getObjectMapper().writeValueAsString(value));
    }

    //反序列化String
    public static <T> T readValue(String content,Class<T> valueType) {
        return JacksonUtil.tryParse(()->
                JacksonUtil.getObjectMapper().readValue(content,valueType));
    }

    //反序列化List
    public static <T> List<T> readListValue(String content,Class<?> parameterClasses) {
        return JacksonUtil.tryParse(()->
                JacksonUtil.getObjectMapper().readValue(content,JacksonUtil.getObjectMapper().
                        getTypeFactory().constructParametricType(List.class, parameterClasses)));
    }

    }

