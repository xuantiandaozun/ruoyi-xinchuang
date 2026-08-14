package com.xc.admin.monitor.server.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.dev33.satoken.annotation.SaCheckPermission;

import com.xc.admin.monitor.server.service.ServerService;
import com.xc.framework.web.AjaxResult;

@RestController
@RequestMapping("/monitor/server")
public class ServerController {

    private final ServerService serverService;

    public ServerController(ServerService serverService) {
        this.serverService = serverService;
    }

    @SaCheckPermission("monitor:server:list")
    @GetMapping
    public AjaxResult current() {
        return AjaxResult.ok("查询成功", serverService.current());
    }
}
