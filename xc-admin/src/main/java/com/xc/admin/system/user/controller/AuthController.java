package com.xc.admin.system.user.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.xc.admin.system.log.domain.OperLog;
import com.xc.admin.system.user.domain.LoginBody;
import com.xc.admin.system.user.domain.ProfileBody;
import com.xc.admin.system.user.domain.UpdatePwdBody;
import com.xc.admin.system.user.service.AuthService;
import com.xc.framework.web.AjaxResult;

@RestController
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public AjaxResult login(@RequestBody LoginBody body) {
        return AjaxResult.ok("登录成功", authService.login(body));
    }

    @PostMapping("/logout")
    public AjaxResult logout() {
        authService.logout();
        return AjaxResult.ok("已退出", null);
    }

    @GetMapping("/system/user/profile")
    public AjaxResult profile() {
        return AjaxResult.ok("操作成功", authService.profile());
    }

    @OperLog(title = "个人中心", businessType = 2)
    @PutMapping("/system/user/profile")
    public AjaxResult updateProfile(@RequestBody ProfileBody body) {
        authService.updateProfile(body);
        return AjaxResult.ok("资料已保存", null);
    }

    @OperLog(title = "个人中心", businessType = 2)
    @PutMapping("/system/user/profile/updatePwd")
    public AjaxResult updatePwd(@RequestBody UpdatePwdBody body) {
        authService.updatePwd(body);
        return AjaxResult.ok("密码已更新，请使用新密码重新登录", null);
    }
}
