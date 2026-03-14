package org.javasm.jade.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebResourceConfig implements WebMvcConfigurer {

    private static final String LINUX_IMAGE_DIR = "/usr/docker/Jade/jade-deploy/images/";
    private static final String URL_MAPPING = "/images/**";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String resourceLocation = "file:" + LINUX_IMAGE_DIR;

        // 注册资源处理器：URL路径映射到本地文件目录
        registry.addResourceHandler(URL_MAPPING)
                .addResourceLocations(resourceLocation)
                // 可选：设置缓存时间，优化图片访问性能
                .setCachePeriod(3600);
    }
}