package org.example.lotterysystem.common.config;

import org.example.lotterysystem.common.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.io.File;
import java.util.Arrays;
import java.util.List;

@Configuration
public class AppConfig implements WebMvcConfigurer {
    @Autowired
    private LoginInterceptor loginInterceptor;

    @Value("${pic.local-path}")
    private String picLocalPath;

    private final List<String> excludes =  Arrays.asList(
            "/**/*.html",
            "/css/**",
            "/js/**",
            "/pic/**",
            "/*.jpg",
            "/favicon.ico",
            "/**/login",
            "/register",
            "/verification-code/send",
            "/winning-records/show"
    );
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(excludes);
    }

    /**
     * /pic/** 同时映射两个位置，按顺序查找：
     * 1. classpath:/static/pic/  —— 项目自带的静态图（login-left.png、logo.png、logout.svg、侧边栏图标等）
     * 2. ${pic.local-path}       —— 用户上传的奖品图片目录（D:/PIC）
     * <p>
     * 注意：注册 /pic/** 会覆盖 Spring 默认的静态资源处理，所以必须把 classpath 那条也带上，
     * 否则 html 里 ./pic/xxx.png 这类引用会全部 404。
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadLocation = new File(picLocalPath).toURI().toString();
        if (!uploadLocation.endsWith("/")) {
            uploadLocation = uploadLocation + "/";
        }
        registry.addResourceHandler("/pic/**")
                .addResourceLocations(
                        "classpath:/static/pic/",
                        uploadLocation
                );
    }

}
