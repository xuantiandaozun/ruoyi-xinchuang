package com.xc.admin.system.user.service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import cn.dev33.satoken.stp.StpUtil;

import com.xc.admin.system.log.service.LogService;
import com.xc.admin.system.user.domain.LoginBody;
import com.xc.admin.system.user.domain.SysUser;
import com.xc.admin.system.user.mapper.SysUserMapper;
import com.xc.framework.security.ClientInfo;
import com.xc.framework.security.LoginUser;
import com.xc.framework.security.SecurityUtils;
import com.xc.framework.web.ServiceException;

@Service
public class AuthService {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;
    private final LogService logService;

    public AuthService(SysUserMapper sysUserMapper, PasswordEncoder passwordEncoder,
                       UserService userService, LogService logService) {
        this.sysUserMapper = sysUserMapper;
        this.passwordEncoder = passwordEncoder;
        this.userService = userService;
        this.logService = logService;
    }

    public Map<String, String> login(LoginBody body) {
        if (body == null || !StringUtils.hasText(body.getUsername()) || !StringUtils.hasText(body.getPassword())) {
            throw new ServiceException("请输入账号和密码");
        }
        String username = body.getUsername().trim();
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUserName, username)
                .eq(SysUser::getDelFlag, "0"));
        if (user == null || !passwordEncoder.matches(body.getPassword(), user.getPassword())) {
            logService.recordLogin(username, false, "账号或密码不正确");
            throw new ServiceException("账号或密码不正确");
        }
        if ("1".equals(user.getStatus())) {
            logService.recordLogin(username, false, "账号已停用");
            throw new ServiceException("账号已停用");
        }
        StpUtil.login(user.getUserId());
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getUserId());
        loginUser.setUserName(user.getUserName());
        loginUser.setNickName(user.getNickName());
        loginUser.setToken(StpUtil.getTokenValue());
        loginUser.setLoginIp(ClientInfo.ip());
        loginUser.setLoginTime(new Date());
        loginUser.setClient(ClientInfo.userAgent());
        StpUtil.getTokenSession().set(SecurityUtils.LOGIN_USER_KEY, loginUser);
        userService.recordLogin(user.getUserId(), ClientInfo.ip());
        logService.recordLogin(username, true, "登录成功");
        Map<String, String> data = new HashMap<>();
        data.put("token", StpUtil.getTokenValue());
        return data;
    }

    public LoginUser profile() {
        LoginUser current = SecurityUtils.getLoginUser();
        if (current == null) {
            throw new ServiceException("请先登录");
        }
        return current;
    }

    public void logout() {
        if (!StpUtil.isLogin()) {
            return;
        }
        String username = SecurityUtils.getUsername();
        StpUtil.logout();
        logService.recordLogin(username, true, "退出成功");
    }
}
