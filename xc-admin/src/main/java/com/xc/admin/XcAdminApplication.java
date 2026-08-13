package com.xc.admin;

import com.xc.boot.web.XcServletInitializer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(scanBasePackages = "com.xc", exclude = UserDetailsServiceAutoConfiguration.class)
public class XcAdminApplication extends XcServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(XcAdminApplication.class, args);
    }

    @Override
    protected Class<?> applicationClass() {
        return XcAdminApplication.class;
    }
}
