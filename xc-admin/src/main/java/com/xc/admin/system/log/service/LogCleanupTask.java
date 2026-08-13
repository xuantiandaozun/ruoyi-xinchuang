package com.xc.admin.system.log.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.xc.admin.system.log.domain.LogProperties;

@Component
public class LogCleanupTask {

    private static final Logger log = LoggerFactory.getLogger(LogCleanupTask.class);

    private final LogService logService;
    private final LogProperties logProperties;

    public LogCleanupTask(LogService logService, LogProperties logProperties) {
        this.logService = logService;
        this.logProperties = logProperties;
    }

    @Scheduled(cron = "${xc.log.cleanup-cron:0 0 2 * * ?}")
    public void cleanup() {
        if (logProperties.getRetainDays() <= 0) {
            return;
        }
        try {
            int oper = logService.cleanExpiredOper();
            int login = logService.cleanExpiredLogin();
            log.info("已按保留天数清理操作记录 {} 条、登录记录 {} 条", oper, login);
        } catch (Exception e) {
            log.warn("定时清理日志失败", e);
        }
    }
}
