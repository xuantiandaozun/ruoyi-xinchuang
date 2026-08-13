package com.xc.admin.system.menu.controller;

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

import com.xc.admin.system.log.domain.OperLog;
import com.xc.admin.system.menu.domain.SysMenu;
import com.xc.admin.system.menu.service.MenuService;
import com.xc.framework.web.AjaxResult;

@RestController
@RequestMapping("/system/menu")
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/routers")
    public AjaxResult routers() {
        return AjaxResult.ok("查询成功", menuService.routers());
    }

    @SaCheckPermission("system:menu:list")
    @GetMapping("/list")
    public AjaxResult list(@RequestParam(required = false) String menuName,
                           @RequestParam(required = false) String status) {
        return AjaxResult.ok("查询成功", menuService.tree(menuName, status));
    }

    @SaCheckPermission("system:menu:query")
    @GetMapping("/{menuId:\\d+}")
    public AjaxResult get(@PathVariable Long menuId) {
        return AjaxResult.ok("查询成功", menuService.get(menuId));
    }

    @OperLog(title = "菜单", businessType = 1)
    @SaCheckPermission("system:menu:add")
    @PostMapping
    public AjaxResult add(@RequestBody SysMenu menu) {
        menuService.add(menu);
        return AjaxResult.ok("已新增菜单", null);
    }

    @OperLog(title = "菜单", businessType = 2)
    @SaCheckPermission("system:menu:edit")
    @PutMapping
    public AjaxResult update(@RequestBody SysMenu menu) {
        menuService.update(menu);
        return AjaxResult.ok("已保存", null);
    }

    @OperLog(title = "菜单", businessType = 3)
    @SaCheckPermission("system:menu:remove")
    @DeleteMapping("/{menuId}")
    public AjaxResult remove(@PathVariable Long menuId) {
        menuService.remove(menuId);
        return AjaxResult.ok("已删除", null);
    }
}
