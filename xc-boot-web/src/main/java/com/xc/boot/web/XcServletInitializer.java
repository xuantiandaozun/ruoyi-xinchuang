package com.xc.boot.web;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * WAR 部署到 TongWeb 7 时由启动类继承本类。javax 只允许出现在 xc-boot-web。
 */
public abstract class XcServletInitializer extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(applicationClass());
    }

    protected abstract Class<?> applicationClass();
}
