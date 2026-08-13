package com.xc.admin.system.log.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.dev33.satoken.annotation.SaCheckPermission;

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

    @SaCheckPermission("monitor:log:list")
    @GetMapping("/policy")
    public AjaxResult policy() {
        return AjaxResult.ok("查询成功", logService.policy());
    }

    @SaCheckPermission("monitor:log:list")
    @GetMapping("/oper/list")
    public AjaxResult operList(LogQuery query) {
        return AjaxResult.ok("查询成功", logService.pageOper(query));
    }

    @SaCheckPermission("monitor:log:list")
    @GetMapping("/oper/{operId}")
    public AjaxResult operDetail(@PathVariable Long operId) {
        return AjaxResult.ok("查询成功", logService.getOper(operId));
    }

    @SaCheckPermission("monitor:log:remove")
    @DeleteMapping("/oper/{operIds}")
    public AjaxResult removeOper(@PathVariable Long[] operIds) {
        logService.removeOper(operIds);
        return AjaxResult.ok("已删除", null);
    }

    @SaCheckPermission("monitor:log:remove")
    @DeleteMapping("/oper/clean")
    public AjaxResult cleanOper() {
        int count = logService.cleanExpiredOper();
        return AjaxResult.ok("已清理 " + count + " 条过期操作记录", count);
    }

    @SaCheckPermission("monitor:log:list")
    @GetMapping("/login/list")
    public AjaxResult loginList(LogQuery query) {
        return AjaxResult.ok("查询成功", logService.pageLogin(query));
    }

    @SaCheckPermission("monitor:log:remove")
    @DeleteMapping("/login/{infoIds}")
    public AjaxResult removeLogin(@PathVariable Long[] infoIds) {
        logService.removeLogin(infoIds);
        return AjaxResult.ok("已删除", null);
    }

    @SaCheckPermission("monitor:log:remove")
    @DeleteMapping("/login/clean")
    public AjaxResult cleanLogin() {
        int count = logService.cleanExpiredLogin();
        return AjaxResult.ok("已清理 " + count + " 条过期登录记录", count);
    }
}
