package com.xc.admin.system.log.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.xc.admin.system.log.domain.LogPolicy;
import com.xc.admin.system.log.domain.LogProperties;
import com.xc.admin.system.log.domain.LogQuery;
import com.xc.admin.system.log.domain.SysLoginLog;
import com.xc.admin.system.log.domain.SysOperLog;
import com.xc.admin.system.log.mapper.SysLoginLogMapper;
import com.xc.admin.system.log.mapper.SysOperLogMapper;
import com.xc.framework.security.ClientInfo;
import com.xc.framework.web.PageData;
import com.xc.framework.web.ServiceException;

@Service
public class LogService {

    private static final Logger log = LoggerFactory.getLogger(LogService.class);

    private final SysOperLogMapper sysOperLogMapper;
    private final SysLoginLogMapper sysLoginLogMapper;
    private final LogProperties logProperties;

    public LogService(SysOperLogMapper sysOperLogMapper, SysLoginLogMapper sysLoginLogMapper,
                      LogProperties logProperties) {
        this.sysOperLogMapper = sysOperLogMapper;
        this.sysLoginLogMapper = sysLoginLogMapper;
        this.logProperties = logProperties;
    }

    public LogPolicy policy() {
        return new LogPolicy(logProperties.getRetainDays());
    }

    public PageData<SysOperLog> pageOper(LogQuery query) {
        LambdaQueryWrapper<SysOperLog> wrapper = new LambdaQueryWrapper<SysOperLog>()
                .select(SysOperLog.class, info -> !isClobColumn(info.getColumn()))
                .like(StringUtils.hasText(query.getOperName()), SysOperLog::getOperName, query.getOperName())
                .like(StringUtils.hasText(query.getTitle()), SysOperLog::getTitle, query.getTitle())
                .eq(query.getStatus() != null && !query.getStatus().isEmpty(), SysOperLog::getStatus,
                        parseInt(query.getStatus()))
                .orderByDesc(SysOperLog::getOperId);
        Page<SysOperLog> page = sysOperLogMapper.selectPage(query.toPage(), wrapper);
        return PageData.of(page);
    }

    public SysOperLog getOper(Long operId) {
        if (operId == null) {
            throw new ServiceException("记录不存在");
        }
        SysOperLog row = sysOperLogMapper.selectById(operId);
        if (row == null) {
            throw new ServiceException("记录不存在");
        }
        return row;
    }

    public PageData<SysLoginLog> pageLogin(LogQuery query) {
        LambdaQueryWrapper<SysLoginLog> wrapper = new LambdaQueryWrapper<SysLoginLog>()
                .like(StringUtils.hasText(query.getUserName()), SysLoginLog::getUserName, query.getUserName())
                .eq(StringUtils.hasText(query.getStatus()), SysLoginLog::getStatus, query.getStatus())
                .orderByDesc(SysLoginLog::getInfoId);
        Page<SysLoginLog> page = sysLoginLogMapper.selectPage(query.toPage(), wrapper);
        return PageData.of(page);
    }

    public void removeOper(Long[] operIds) {
        if (operIds == null || operIds.length == 0) {
            throw new ServiceException("请选择要删除的记录");
        }
        for (Long operId : operIds) {
            sysOperLogMapper.deleteById(operId);
        }
    }

    public void removeLogin(Long[] infoIds) {
        if (infoIds == null || infoIds.length == 0) {
            throw new ServiceException("请选择要删除的记录");
        }
        for (Long infoId : infoIds) {
            sysLoginLogMapper.deleteById(infoId);
        }
    }

    public int cleanExpiredOper() {
        Date cutoff = cutoff();
        return sysOperLogMapper.delete(new LambdaQueryWrapper<SysOperLog>()
                .lt(SysOperLog::getOperTime, cutoff));
    }

    public int cleanExpiredLogin() {
        Date cutoff = cutoff();
        return sysLoginLogMapper.delete(new LambdaQueryWrapper<SysLoginLog>()
                .lt(SysLoginLog::getLoginTime, cutoff));
    }

    public void recordLogin(String userName, boolean success, String msg) {
        try {
            SysLoginLog row = new SysLoginLog();
            row.setUserName(userName == null ? "" : userName);
            row.setIpaddr(ClientInfo.ip());
            row.setStatus(success ? "0" : "1");
            row.setMsg(msg == null ? "" : msg);
            sysLoginLogMapper.insert(row);
        } catch (Exception e) {
            log.warn("写入登录记录失败", e);
        }
    }

    public void recordOper(SysOperLog row) {
        try {
            sysOperLogMapper.insert(row);
        } catch (Exception e) {
            log.warn("写入操作记录失败", e);
        }
    }

    private Date cutoff() {
        int days = logProperties.getRetainDays();
        if (days <= 0) {
            throw new ServiceException("未配置日志保留天数，不会清理");
        }
        return Date.from(Instant.now().minus(Duration.ofDays(days)));
    }

    private static boolean isClobColumn(String column) {
        return "OPER_PARAM".equalsIgnoreCase(column) || "JSON_RESULT".equalsIgnoreCase(column);
    }

    private static Integer parseInt(String status) {
        if (status == null || status.isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(status);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
