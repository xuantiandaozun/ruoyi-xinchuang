package com.xc.admin.system.dept.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.dev33.satoken.annotation.SaCheckPermission;

import com.xc.admin.system.dept.domain.DeptQuery;
import com.xc.admin.system.dept.domain.SysDept;
import com.xc.admin.system.dept.service.DeptService;
import com.xc.admin.system.log.domain.OperLog;
import com.xc.framework.web.AjaxResult;

@RestController
@RequestMapping("/system/dept")
public class DeptController {

    private final DeptService deptService;

    public DeptController(DeptService deptService) {
        this.deptService = deptService;
    }

    @SaCheckPermission("system:dept:list")
    @GetMapping("/list")
    public AjaxResult list(DeptQuery query) {
        if (query == null) {
            query = new DeptQuery();
        }
        return AjaxResult.ok("查询成功", deptService.tree(query.getDeptName(), query.getStatus()));
    }

    @SaCheckPermission("system:dept:query")
    @GetMapping("/{deptId:\\d+}")
    public AjaxResult get(@PathVariable Long deptId) {
        return AjaxResult.ok("查询成功", deptService.get(deptId));
    }

    @OperLog(title = "部门", businessType = 1)
    @SaCheckPermission("system:dept:add")
    @PostMapping
    public AjaxResult add(@RequestBody SysDept dept) {
        deptService.add(dept);
        return AjaxResult.ok("已新增部门", null);
    }

    @OperLog(title = "部门", businessType = 2)
    @SaCheckPermission("system:dept:edit")
    @PutMapping
    public AjaxResult update(@RequestBody SysDept dept) {
        deptService.update(dept);
        return AjaxResult.ok("已保存", null);
    }

    @OperLog(title = "部门", businessType = 3)
    @SaCheckPermission("system:dept:remove")
    @DeleteMapping("/{deptId}")
    public AjaxResult remove(@PathVariable Long deptId) {
        deptService.remove(deptId);
        return AjaxResult.ok("已删除", null);
    }
}
