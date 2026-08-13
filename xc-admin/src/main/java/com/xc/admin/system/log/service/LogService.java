package com.xc.admin.system.log.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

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

    public LogService(SysOperLogMapper sysOperLogMapper, SysLoginLogMapper sysLoginLogMapper) {
        this.sysOperLogMapper = sysOperLogMapper;
        this.sysLoginLogMapper = sysLoginLogMapper;
    }

    public PageData<SysOperLog> pageOper(LogQuery query) {
        LambdaQueryWrapper<SysOperLog> wrapper = new LambdaQueryWrapper<SysOperLog>()
                .like(StringUtils.hasText(query.getOperName()), SysOperLog::getOperName, query.getOperName())
                .like(StringUtils.hasText(query.getTitle()), SysOperLog::getTitle, query.getTitle())
                .eq(query.getStatus() != null && !query.getStatus().isEmpty(), SysOperLog::getStatus,
                        parseInt(query.getStatus()))
                .orderByDesc(SysOperLog::getOperId);
        Page<SysOperLog> page = sysOperLogMapper.selectPage(query.toPage(), wrapper);
        return PageData.of(page);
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

    public void cleanOper() {
        sysOperLogMapper.delete(new LambdaQueryWrapper<SysOperLog>().ge(SysOperLog::getOperId, 1));
    }

    public void cleanLogin() {
        sysLoginLogMapper.delete(new LambdaQueryWrapper<SysLoginLog>().ge(SysLoginLog::getInfoId, 1));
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
