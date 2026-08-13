package com.xc.admin.system.log.aspect;

import java.util.Date;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import com.xc.admin.system.log.domain.OperLog;
import com.xc.admin.system.log.domain.SysOperLog;
import com.xc.admin.system.log.service.LogService;
import com.xc.framework.security.ClientInfo;
import com.xc.framework.security.SecurityUtils;
import com.xc.framework.web.ServiceException;

@Aspect
@Component
public class OperLogAspect {

    private final LogService logService;
    private final OperLogPayload payload;

    public OperLogAspect(LogService logService, OperLogPayload payload) {
        this.logService = logService;
        this.payload = payload;
    }

    @Around("@annotation(operLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperLog operLog) throws Throwable {
        long start = System.currentTimeMillis();
        SysOperLog row = new SysOperLog();
        row.setTitle(operLog.title());
        row.setBusinessType(operLog.businessType());
        row.setOperatorType(1);
        row.setOperName(SecurityUtils.getUsername());
        row.setOperIp(ClientInfo.ip());
        row.setOperUrl(ClientInfo.uri());
        row.setRequestMethod(ClientInfo.method());
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        row.setMethod(signature.getDeclaringType().getSimpleName() + "." + signature.getName());
        row.setOperParam(payload.request(joinPoint));
        try {
            Object result = joinPoint.proceed();
            row.setStatus(0);
            row.setJsonResult(payload.response(result));
            return result;
        } catch (Throwable e) {
            row.setStatus(1);
            String message = e instanceof ServiceException ? e.getMessage() : "操作失败";
            row.setErrorMsg(truncate(message, 2000));
            throw e;
        } finally {
            row.setOperTime(new Date());
            row.setCostTime(System.currentTimeMillis() - start);
            logService.recordOper(row);
        }
    }

    private static String truncate(String value, int max) {
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, max);
    }
}
