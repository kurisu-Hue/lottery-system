package org.example.lotterysystem.common.config;

import com.baomidou.mybatisplus.autoconfigure.ConfigurationCustomizer;
import org.example.lotterysystem.dao.handler.EncryptTypeHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置
 * <p>
 * 这里用代码显式注册 EncryptTypeHandler，不再依赖 yaml 的 type-handlers-package：
 * 该配置项必须写在 mybatis-plus 顶层，写在 mybatis-plus.configuration 下会被静默忽略，
 * 一旦漏配，eq(字段, new Encrypt(x)) 这种条件就会静默查不到数据
 * <p>
 * 注意：这里没有注册分页插件。3.5.9 之后 PaginationInnerInterceptor 被拆到了
 * mybatis-plus-jsqlparser 里，需要的页面自己加上那条依赖后再注册
 * MybatisPlusInterceptor，否则 selectPage 不报错但会静默返回全表数据
 */
@Configuration
public class MybatisPlusConfig {

    @Bean
    public ConfigurationCustomizer encryptTypeHandlerCustomizer() {
        return configuration -> configuration.getTypeHandlerRegistry().register(EncryptTypeHandler.class);
    }
}
