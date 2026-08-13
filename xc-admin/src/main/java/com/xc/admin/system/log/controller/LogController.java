package com.xc.admin.system.log.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.xc.admin.system.log.domain.LogQuery;
import com.xc.admin.system.log.service.LogService;
import com.xc.framework.web.AjaxResult;

@RestController
@RequestMapping("/system/log")
public class LogController {

    private final LogService logService;

    public LogController(LogService logService) {
        this.logService = logService;
    }

    @GetMapping("/oper/list")
    public AjaxResult operList(LogQuery query) {
        return AjaxResult.ok("查询成功", logService.pageOper(query));
    }

    @DeleteMapping("/oper/{operIds}")
    public AjaxResult removeOper(@PathVariable Long[] operIds) {
        logService.removeOper(operIds);
        return AjaxResult.ok("已删除", null);
    }

    @DeleteMapping("/oper/clean")
    public AjaxResult cleanOper() {
        logService.cleanOper();
        return AjaxResult.ok("操作记录已清空", null);
    }

    @GetMapping("/login/list")
    public AjaxResult loginList(LogQuery query) {
        return AjaxResult.ok("查询成功", logService.pageLogin(query));
    }

    @DeleteMapping("/login/{infoIds}")
    public AjaxResult removeLogin(@PathVariable Long[] infoIds) {
        logService.removeLogin(infoIds);
        return AjaxResult.ok("已删除", null);
    }

    @DeleteMapping("/login/clean")
    public AjaxResult cleanLogin() {
        logService.cleanLogin();
        return AjaxResult.ok("登录记录已清空", null);
    }
}
