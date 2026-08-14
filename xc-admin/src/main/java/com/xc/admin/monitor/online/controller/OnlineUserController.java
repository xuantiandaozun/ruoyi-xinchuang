package com.xc.admin.monitor.online.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.dev33.satoken.annotation.SaCheckPermission;

import com.xc.admin.monitor.online.domain.OnlineUserQuery;
import com.xc.admin.monitor.online.service.OnlineUserService;
import com.xc.admin.system.log.domain.OperLog;
import com.xc.framework.web.AjaxResult;

@RestController
@RequestMapping("/monitor/online")
public class OnlineUserController {

    private final OnlineUserService onlineUserService;

    public OnlineUserController(OnlineUserService onlineUserService) {
        this.onlineUserService = onlineUserService;
    }

    @SaCheckPermission("monitor:online:list")
    @GetMapping("/list")
    public AjaxResult list(OnlineUserQuery query) {
        return AjaxResult.ok("查询成功", onlineUserService.page(query));
    }

    @OperLog(title = "在线用户", businessType = 3)
    @SaCheckPermission("monitor:online:forceLogout")
    @DeleteMapping("/{tokenId}")
    public AjaxResult forceLogout(@PathVariable String tokenId) {
        onlineUserService.forceLogout(tokenId);
        return AjaxResult.ok("已强退", null);
    }
}
