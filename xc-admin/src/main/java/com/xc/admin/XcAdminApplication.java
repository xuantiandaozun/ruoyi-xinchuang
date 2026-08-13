package com.xc.admin;

import com.xc.boot.web.XcServletInitializer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.xc")
public class XcAdminApplication extends XcServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(XcAdminApplication.class, args);
    }

    @Override
    protected Class<?> applicationClass() {
        return XcAdminApplication.class;
    }
}
