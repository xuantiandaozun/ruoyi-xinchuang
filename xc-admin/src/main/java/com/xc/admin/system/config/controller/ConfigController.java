package com.xc.admin.system.config.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cn.dev33.satoken.annotation.SaCheckPermission;

import com.xc.admin.system.config.domain.ConfigQuery;
import com.xc.admin.system.config.domain.SysConfig;
import com.xc.admin.system.config.service.ConfigService;
import com.xc.admin.system.log.domain.OperLog;
import com.xc.framework.web.AjaxResult;

@RestController
@RequestMapping("/system/config")
public class ConfigController {

    private final ConfigService configService;

    public ConfigController(ConfigService configService) {
        this.configService = configService;
    }

    @SaCheckPermission("system:config:list")
    @GetMapping("/list")
    public AjaxResult list(ConfigQuery query) {
        if (query == null) {
            query = new ConfigQuery();
        }
        return AjaxResult.ok("查询成功", configService.page(query));
    }

    @SaCheckPermission("system:config:query")
    @GetMapping("/value")
    public AjaxResult value(@RequestParam String configKey) {
        return AjaxResult.ok("查询成功", configService.getValue(configKey));
    }

    @SaCheckPermission("system:config:query")
    @GetMapping("/{configId:\\d+}")
    public AjaxResult get(@PathVariable Long configId) {
        return AjaxResult.ok("查询成功", configService.get(configId));
    }

    @OperLog(title = "参数", businessType = 1)
    @SaCheckPermission("system:config:add")
    @PostMapping
    public AjaxResult add(@RequestBody SysConfig config) {
        configService.add(config);
        return AjaxResult.ok("已新增参数", null);
    }

    @OperLog(title = "参数", businessType = 2)
    @SaCheckPermission("system:config:edit")
    @PutMapping
    public AjaxResult update(@RequestBody SysConfig config) {
        configService.update(config);
        return AjaxResult.ok("已保存", null);
    }

    @OperLog(title = "参数", businessType = 3)
    @SaCheckPermission("system:config:remove")
    @DeleteMapping("/{configIds}")
    public AjaxResult remove(@PathVariable Long[] configIds) {
        configService.remove(configIds);
        return AjaxResult.ok("已删除", null);
    }
}
