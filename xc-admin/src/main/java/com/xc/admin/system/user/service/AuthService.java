package com.xc.admin.system.user.service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;

import cn.dev33.satoken.stp.StpUtil;

import com.xc.admin.system.log.service.LogService;
import com.xc.admin.system.user.domain.LoginBody;
import com.xc.admin.system.user.domain.ProfileBody;
import com.xc.admin.system.user.domain.ProfileInfo;
import com.xc.admin.system.user.domain.SysUser;
import com.xc.admin.system.user.domain.UpdatePwdBody;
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

    public ProfileInfo profile() {
        LoginUser current = requireLogin();
        SysUser user = userService.get(current.getUserId());
        if (!Objects.equals(current.getNickName(), user.getNickName())) {
            current.setNickName(user.getNickName());
            StpUtil.getTokenSession().set(SecurityUtils.LOGIN_USER_KEY, current);
        }
        ProfileInfo info = new ProfileInfo();
        info.setUserId(user.getUserId());
        info.setUserName(user.getUserName());
        info.setNickName(user.getNickName());
        info.setEmail(user.getEmail());
        info.setPhoneNumber(user.getPhoneNumber());
        info.setSex(user.getSex());
        info.setDeptName(user.getDeptName());
        info.setRoleNames(user.getRoleNames());
        info.setCreateTime(user.getCreateTime());
        info.setLoginDate(user.getLoginDate());
        info.setLoginIp(user.getLoginIp());
        info.setRoles(current.getRoles());
        info.setPermissions(current.getPermissions());
        return info;
    }

    public void updateProfile(ProfileBody body) {
        LoginUser current = requireLogin();
        if (body == null || !StringUtils.hasText(body.getNickName())) {
            throw new ServiceException("请填写名称");
        }
        String nickName = body.getNickName().trim();
        if (nickName.isEmpty() || nickName.length() > 64) {
            throw new ServiceException("名称不能为空，最多 64 字");
        }
        String sex = StringUtils.hasText(body.getSex()) ? body.getSex().trim() : "0";
        if (!"0".equals(sex) && !"1".equals(sex) && !"2".equals(sex)) {
            throw new ServiceException("请选择性别");
        }
        String email = blankToEmpty(body.getEmail());
        String phone = blankToEmpty(body.getPhoneNumber());
        if (email.length() > 64) {
            throw new ServiceException("邮箱最多 64 字");
        }
        if (phone.length() > 16) {
            throw new ServiceException("手机号最多 16 位");
        }
        Date now = new Date();
        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getUserId, current.getUserId())
                .set(SysUser::getNickName, nickName)
                .set(SysUser::getEmail, email)
                .set(SysUser::getPhoneNumber, phone)
                .set(SysUser::getSex, sex)
                .set(SysUser::getUpdateBy, current.getUserName())
                .set(SysUser::getUpdateTime, now));
        current.setNickName(nickName);
        StpUtil.getTokenSession().set(SecurityUtils.LOGIN_USER_KEY, current);
    }

    public void updatePwd(UpdatePwdBody body) {
        LoginUser current = requireLogin();
        if (body == null || !StringUtils.hasText(body.getOldPassword()) || !StringUtils.hasText(body.getNewPassword())) {
            throw new ServiceException("请填写当前密码和新密码");
        }
        if (body.getNewPassword().length() < 5) {
            throw new ServiceException("新密码至少 5 位");
        }
        SysUser user = sysUserMapper.selectById(current.getUserId());
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        if (!passwordEncoder.matches(body.getOldPassword(), user.getPassword())) {
            throw new ServiceException("当前密码不正确");
        }
        if (passwordEncoder.matches(body.getNewPassword(), user.getPassword())) {
            throw new ServiceException("新密码不能与当前密码相同");
        }
        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getUserId, current.getUserId())
                .set(SysUser::getPassword, passwordEncoder.encode(body.getNewPassword()))
                .set(SysUser::getUpdateBy, current.getUserName())
                .set(SysUser::getUpdateTime, new Date()));
        StpUtil.logout(current.getUserId());
    }

    public void logout() {
        if (!StpUtil.isLogin()) {
            return;
        }
        String username = SecurityUtils.getUsername();
        StpUtil.logout();
        logService.recordLogin(username, true, "退出成功");
    }

    private LoginUser requireLogin() {
        LoginUser current = SecurityUtils.getLoginUser();
        if (current == null || current.getUserId() == null) {
            throw new ServiceException("请先登录");
        }
        return current;
    }

    private static String blankToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
