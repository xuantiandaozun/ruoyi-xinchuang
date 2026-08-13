package com.xc.admin.system.log.domain;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "xc.log")
public class LogProperties {

    /**
     * 操作记录、登录记录保留天数。到期由定时任务删除。0 表示不自动删。
     */
    private int retainDays = 90;

    /**
     * 清理任务 cron。默认每天 2:00。不要为此上 Quartz。
     */
    private String cleanupCron = "0 0 2 * * ?";

    /**
     * 单条请求/返回写入上限（字符）。0 表示不截。默认 1MB，防止一次写入打满内存。
     */
    private int maxBodyChars = 1048576;

    public int getRetainDays() {
        return retainDays;
    }

    public void setRetainDays(int retainDays) {
        this.retainDays = retainDays;
    }

    public String getCleanupCron() {
        return cleanupCron;
    }

    public void setCleanupCron(String cleanupCron) {
        this.cleanupCron = cleanupCron;
    }

    public int getMaxBodyChars() {
        return maxBodyChars;
    }

    public void setMaxBodyChars(int maxBodyChars) {
        this.maxBodyChars = maxBodyChars;
    }
}
