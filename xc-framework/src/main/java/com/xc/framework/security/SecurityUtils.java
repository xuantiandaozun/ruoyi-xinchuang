package com.xc.framework.security;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;

import java.util.LinkedHashSet;

public final class SecurityUtils {

    public static final String LOGIN_USER_KEY = "loginUser";

    private SecurityUtils() {
    }

    public static LoginUser getLoginUser() {
        if (!StpUtil.isLogin()) {
            return null;
        }
        SaSession session = StpUtil.getTokenSession();
        Object stored = session.get(LOGIN_USER_KEY);
        if (!(stored instanceof LoginUser)) {
            return null;
        }
        LoginUser user = (LoginUser) stored;
        user.setToken(StpUtil.getTokenValue());
        user.setRoles(new LinkedHashSet<>(StpUtil.getRoleList()));
        user.setPermissions(new LinkedHashSet<>(StpUtil.getPermissionList()));
        return user;
    }

    public static String getUsername() {
        LoginUser user = getLoginUser();
        return user == null || user.getUserName() == null ? "" : user.getUserName();
    }

    public static boolean isAdmin(Long userId) {
        return userId != null && userId == 1L;
    }

    public static boolean isCurrentAdmin() {
        LoginUser user = getLoginUser();
        if (user == null) {
            return false;
        }
        if (isAdmin(user.getUserId())) {
            return true;
        }
        return user.getRoles() != null && user.getRoles().contains("admin");
    }
}
