package com.xc.admin.system.user.controller;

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
import com.xc.admin.system.user.domain.ChangeStatusBody;
import com.xc.admin.system.user.domain.ResetPwdBody;
import com.xc.admin.system.user.domain.SysUser;
import com.xc.admin.system.user.domain.UserQuery;
import com.xc.admin.system.user.service.UserService;
import com.xc.framework.web.AjaxResult;

@RestController
@RequestMapping("/system/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @SaCheckPermission("system:user:list")
    @GetMapping("/list")
    public AjaxResult list(UserQuery query) {
        return AjaxResult.ok("查询成功", userService.page(query));
    }

    @SaCheckPermission("system:user:query")
    @GetMapping("/{userId:\\d+}")
    public AjaxResult get(@PathVariable Long userId) {
        return AjaxResult.ok("查询成功", userService.get(userId));
    }

    @SaCheckPermission("system:user:list")
    @GetMapping("/initPassword")
    public AjaxResult initPassword() {
        return AjaxResult.ok("查询成功", userService.initPassword());
    }

    @SaCheckPermission("system:user:list")
    @GetMapping("/deptOptions")
    public AjaxResult deptOptions() {
        return AjaxResult.ok("查询成功", userService.deptOptions());
    }

    @SaCheckPermission("system:user:list")
    @GetMapping("/roleOptions")
    public AjaxResult roleOptions() {
        return AjaxResult.ok("查询成功", userService.roleOptions());
    }

    @OperLog(title = "用户", businessType = 1)
    @SaCheckPermission("system:user:add")
    @PostMapping
    public AjaxResult add(@RequestBody SysUser user) {
        userService.add(user);
        return AjaxResult.ok("已新增用户", null);
    }

    @OperLog(title = "用户", businessType = 2)
    @SaCheckPermission("system:user:edit")
    @PutMapping
    public AjaxResult update(@RequestBody SysUser user) {
        userService.update(user);
        return AjaxResult.ok("已保存", null);
    }

    @OperLog(title = "用户", businessType = 3)
    @SaCheckPermission("system:user:remove")
    @DeleteMapping("/{userIds}")
    public AjaxResult remove(@PathVariable Long[] userIds) {
        userService.remove(userIds);
        return AjaxResult.ok("已删除", null);
    }

    @OperLog(title = "用户", businessType = 2)
    @SaCheckPermission("system:user:resetPwd")
    @PutMapping("/resetPwd")
    public AjaxResult resetPwd(@RequestBody ResetPwdBody body) {
        userService.resetPwd(body);
        return AjaxResult.ok("密码已重置，请通知对方使用新密码登录", null);
    }

    @OperLog(title = "用户", businessType = 2)
    @SaCheckPermission("system:user:edit")
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody ChangeStatusBody body) {
        userService.changeStatus(body);
        return AjaxResult.ok("0".equals(body.getStatus()) ? "账号已启用" : "账号已停用", null);
    }
}
