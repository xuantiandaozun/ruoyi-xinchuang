package com.xc.framework.web;

import com.xc.common.core.AjaxResult;
import com.xc.common.exception.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ServiceException.class)
    public AjaxResult handleService(ServiceException e) {
        return AjaxResult.fail(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public AjaxResult handleOther(Exception e) {
        log.error("未处理异常", e);
        return AjaxResult.fail("服务暂时不可用，请稍后重试");
    }
}
