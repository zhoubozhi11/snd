package com.example.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 注意 Windows 路径要加 file:/ 前缀，并且用 / 斜杠，不要用 \
        registry.addResourceHandler("/converted/**")
                .addResourceLocations("file:/D:/downloaded/");
    }
}