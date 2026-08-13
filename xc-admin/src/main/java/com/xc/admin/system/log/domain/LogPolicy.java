package com.xc.admin.system.log.domain;

/**
 * 给操作员看的日志保留策略，不含 cron、CLOB 等实现细节。
 */
public class LogPolicy {

    private int retainDays;

    public LogPolicy() {
    }

    public LogPolicy(int retainDays) {
        this.retainDays = retainDays;
    }

    public int getRetainDays() {
        return retainDays;
    }

    public void setRetainDays(int retainDays) {
        this.retainDays = retainDays;
    }
}
