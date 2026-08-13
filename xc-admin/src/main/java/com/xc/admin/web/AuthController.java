package com.xc.admin.web;

import com.xc.common.core.AjaxResult;
import com.xc.common.core.LoginBody;
import com.xc.system.service.AuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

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
}
