package com.xc.admin.system.log;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.xc.admin.system.log.domain.LogProperties;

@Configuration
@EnableScheduling
@EnableConfigurationProperties(LogProperties.class)
public class LogConfiguration {
}
