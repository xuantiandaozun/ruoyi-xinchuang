package com.xc.admin.system.user.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import cn.dev33.satoken.stp.StpInterface;

import com.xc.admin.system.menu.mapper.SysMenuMapper;
import com.xc.admin.system.role.mapper.SysRoleMapper;
import com.xc.framework.security.SecurityUtils;

@Component
public class StpInterfaceImpl implements StpInterface {

    private final SysRoleMapper sysRoleMapper;
    private final SysMenuMapper sysMenuMapper;

    public StpInterfaceImpl(SysRoleMapper sysRoleMapper, SysMenuMapper sysMenuMapper) {
        this.sysRoleMapper = sysRoleMapper;
        this.sysMenuMapper = sysMenuMapper;
    }

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        Long userId = parseUserId(loginId);
        List<String> roleKeys = sysRoleMapper.selectRoleKeysByUserId(userId);
        if (SecurityUtils.isAdmin(userId) || containsAdmin(roleKeys)) {
            List<String> all = new ArrayList<>();
            all.add("*:*:*");
            return all;
        }
        List<String> perms = sysMenuMapper.selectPermsByUserId(userId);
        List<String> result = new ArrayList<>();
        if (perms == null) {
            return result;
        }
        for (String perm : perms) {
            if (StringUtils.hasText(perm)) {
                result.add(perm.trim());
            }
        }
        return result;
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        Long userId = parseUserId(loginId);
        List<String> roleKeys = sysRoleMapper.selectRoleKeysByUserId(userId);
        List<String> result = new ArrayList<>();
        if (roleKeys == null) {
            return result;
        }
        for (String key : roleKeys) {
            if (StringUtils.hasText(key)) {
                result.add(key.trim());
            }
        }
        return result;
    }

    private static Long parseUserId(Object loginId) {
        return Long.parseLong(String.valueOf(loginId));
    }

    private static boolean containsAdmin(List<String> roleKeys) {
        if (roleKeys == null) {
            return false;
        }
        for (String key : roleKeys) {
            if ("admin".equals(key)) {
                return true;
            }
        }
        return false;
    }
}
