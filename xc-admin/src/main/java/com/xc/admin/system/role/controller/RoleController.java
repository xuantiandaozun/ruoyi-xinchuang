package com.xc.admin.system.role.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.dev33.satoken.annotation.SaCheckPermission;

import com.xc.admin.system.log.domain.OperLog;
import com.xc.admin.system.menu.service.MenuService;
import com.xc.admin.system.role.domain.RoleQuery;
import com.xc.admin.system.role.domain.RoleStatusBody;
import com.xc.admin.system.role.domain.SysRole;
import com.xc.admin.system.role.service.RoleService;
import com.xc.framework.web.AjaxResult;

@RestController
@RequestMapping("/system/role")
public class RoleController {

    private final RoleService roleService;
    private final MenuService menuService;

    public RoleController(RoleService roleService, MenuService menuService) {
        this.roleService = roleService;
        this.menuService = menuService;
    }

    @SaCheckPermission("system:role:list")
    @GetMapping("/list")
    public AjaxResult list(RoleQuery query) {
        return AjaxResult.ok("查询成功", roleService.page(query));
    }

    @SaCheckPermission("system:role:list")
    @GetMapping("/menuTree")
    public AjaxResult menuTree() {
        return AjaxResult.ok("查询成功", menuService.assignableTree());
    }

    @SaCheckPermission("system:role:query")
    @GetMapping("/{roleId:\\d+}")
    public AjaxResult get(@PathVariable Long roleId) {
        return AjaxResult.ok("查询成功", roleService.get(roleId));
    }

    @OperLog(title = "角色", businessType = 1)
    @SaCheckPermission("system:role:add")
    @PostMapping
    public AjaxResult add(@RequestBody SysRole role) {
        roleService.add(role);
        return AjaxResult.ok("已新增角色", null);
    }

    @OperLog(title = "角色", businessType = 2)
    @SaCheckPermission("system:role:edit")
    @PutMapping
    public AjaxResult update(@RequestBody SysRole role) {
        roleService.update(role);
        return AjaxResult.ok("已保存", null);
    }

    @OperLog(title = "角色", businessType = 3)
    @SaCheckPermission("system:role:remove")
    @DeleteMapping("/{roleIds}")
    public AjaxResult remove(@PathVariable Long[] roleIds) {
        roleService.remove(roleIds);
        return AjaxResult.ok("已删除", null);
    }

    @OperLog(title = "角色", businessType = 2)
    @SaCheckPermission("system:role:edit")
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody RoleStatusBody body) {
        roleService.changeStatus(body.getRoleId(), body.getStatus());
        return AjaxResult.ok("0".equals(body.getStatus()) ? "角色已启用" : "角色已停用", null);
    }
}
