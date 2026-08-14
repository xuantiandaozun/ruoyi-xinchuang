package com.xc.admin.monitor.cache.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cn.dev33.satoken.annotation.SaCheckPermission;

import com.xc.admin.monitor.cache.domain.CacheKeyQuery;
import com.xc.admin.monitor.cache.service.CacheService;
import com.xc.admin.system.log.domain.OperLog;
import com.xc.framework.web.AjaxResult;

@RestController
@RequestMapping("/monitor/cache")
public class CacheController {

    private final CacheService cacheService;

    public CacheController(CacheService cacheService) {
        this.cacheService = cacheService;
    }

    @SaCheckPermission("monitor:cache:list")
    @GetMapping
    public AjaxResult info() {
        return AjaxResult.ok("查询成功", cacheService.info());
    }

    @SaCheckPermission("monitor:cache:list")
    @GetMapping("/keys")
    public AjaxResult keys(CacheKeyQuery query) {
        return AjaxResult.ok("查询成功", cacheService.pageKeys(query));
    }

    @SaCheckPermission("monitor:cache:query")
    @GetMapping("/value")
    public AjaxResult value(@RequestParam String cacheKey) {
        return AjaxResult.ok("查询成功", cacheService.getValue(cacheKey));
    }

    @OperLog(title = "缓存", businessType = 3)
    @SaCheckPermission("monitor:cache:remove")
    @DeleteMapping("/key")
    public AjaxResult removeKey(@RequestParam String cacheKey) {
        cacheService.removeKey(cacheKey);
        return AjaxResult.ok("已删除", null);
    }

    @OperLog(title = "缓存", businessType = 3)
    @SaCheckPermission("monitor:cache:remove")
    @DeleteMapping("/prefix")
    public AjaxResult clearOwned() {
        int deleted = cacheService.clearOwned();
        return AjaxResult.ok("已清理 " + deleted + " 条缓存，使用本系统的人员需要重新登录", null);
    }
}
