package com.xc.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xc.common.core.LoginBody;
import com.xc.common.core.LoginUser;
import com.xc.common.exception.ServiceException;
import com.xc.framework.security.SecurityUtils;
import com.xc.framework.security.TokenService;
import com.xc.system.domain.SysUser;
import com.xc.system.mapper.SysUserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(SysUserMapper sysUserMapper, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.sysUserMapper = sysUserMapper;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public Map<String, String> login(LoginBody body) {
        if (body == null || !StringUtils.hasText(body.getUsername()) || !StringUtils.hasText(body.getPassword())) {
            throw new ServiceException("请输入账号和密码");
        }
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUserName, body.getUsername().trim())
                .eq(SysUser::getDelFlag, "0"));
        if (user == null || !passwordEncoder.matches(body.getPassword(), user.getPassword())) {
            throw new ServiceException("账号或密码不正确");
        }
        if ("1".equals(user.getStatus())) {
            throw new ServiceException("账号已停用");
        }
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getUserId());
        loginUser.setUserName(user.getUserName());
        loginUser.setNickName(user.getNickName());
        String token = tokenService.create(loginUser);
        Map<String, String> data = new HashMap<>();
        data.put("token", token);
        return data;
    }

    public LoginUser profile() {
        LoginUser current = SecurityUtils.getLoginUser();
        if (current == null) {
            throw new ServiceException("请先登录");
        }
        LoginUser view = new LoginUser();
        view.setUserId(current.getUserId());
        view.setUserName(current.getUserName());
        view.setNickName(current.getNickName());
        return view;
    }

    public void logout() {
        LoginUser current = SecurityUtils.getLoginUser();
        if (current != null) {
            tokenService.remove(current.getToken());
        }
    }
}
