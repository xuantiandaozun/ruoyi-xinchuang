package com.xc.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication(scanBasePackages = "com.xc", exclude = {
        RedisAutoConfiguration.class,
        RedisRepositoriesAutoConfiguration.class
}, excludeName = "cn.dev33.satoken.dao.SaTokenDaoRedisJackson")
public class XcAdminApplication extends SpringBootServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(XcAdminApplication.class, args);
    }

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(XcAdminApplication.class);
    }
}
