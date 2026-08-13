package com.xc.framework.web;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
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

    @ExceptionHandler(NotLoginException.class)
    public AjaxResult handleNotLogin(NotLoginException e) {
        return AjaxResult.unauthorized("请先登录");
    }

    @ExceptionHandler({NotPermissionException.class, NotRoleException.class})
    public AjaxResult handleDenied() {
        return AjaxResult.forbidden("没有权限做这项操作");
    }

    @ExceptionHandler(Exception.class)
    public AjaxResult handleOther(Exception e) {
        log.error("未处理异常", e);
        return AjaxResult.fail("服务暂时不可用，请稍后重试");
    }
}
