package com.xc.admin.system.role.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.xc.admin.system.menu.mapper.SysMenuMapper;
import com.xc.admin.system.role.domain.RoleQuery;
import com.xc.admin.system.role.domain.SysRole;
import com.xc.admin.system.role.mapper.SysRoleMapper;
import com.xc.admin.system.role.mapper.SysRoleMenuMapper;
import com.xc.admin.system.user.mapper.SysUserRoleMapper;
import com.xc.framework.security.SecurityUtils;
import com.xc.framework.web.PageData;
import com.xc.framework.web.ServiceException;

@Service
public class RoleService {

    private final SysRoleMapper sysRoleMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysMenuMapper sysMenuMapper;

    public RoleService(SysRoleMapper sysRoleMapper, SysRoleMenuMapper sysRoleMenuMapper,
                       SysUserRoleMapper sysUserRoleMapper, SysMenuMapper sysMenuMapper) {
        this.sysRoleMapper = sysRoleMapper;
        this.sysRoleMenuMapper = sysRoleMenuMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysMenuMapper = sysMenuMapper;
    }

    public PageData<SysRole> page(RoleQuery query) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<SysRole>()
                .like(StringUtils.hasText(query.getRoleName()), SysRole::getRoleName, query.getRoleName())
                .like(StringUtils.hasText(query.getRoleKey()), SysRole::getRoleKey, query.getRoleKey())
                .eq(StringUtils.hasText(query.getStatus()), SysRole::getStatus, query.getStatus())
                .orderByAsc(SysRole::getRoleSort)
                .orderByAsc(SysRole::getRoleId);
        if (!SecurityUtils.isCurrentAdmin()) {
            wrapper.ne(SysRole::getRoleId, 1L);
        }
        Page<SysRole> page = sysRoleMapper.selectPage(query.toPage(), wrapper);
        return PageData.of(page);
    }

    public SysRole get(Long roleId) {
        SysRole role = sysRoleMapper.selectById(roleId);
        if (role == null || isHiddenAdminRole(role)) {
            throw new ServiceException("角色不存在");
        }
        List<Long> menuIds = sysRoleMenuMapper.selectMenuIdsByRoleId(roleId);
        if (!SecurityUtils.isCurrentAdmin()) {
            Set<Long> allowed = allowedMenuIds();
            List<Long> visible = new ArrayList<>();
            if (menuIds != null) {
                for (Long menuId : menuIds) {
                    if (menuId != null && allowed.contains(menuId)) {
                        visible.add(menuId);
                    }
                }
            }
            menuIds = visible;
        }
        role.setMenuIds(menuIds);
        return role;
    }

    @Transactional(rollbackFor = Exception.class)
    public void add(SysRole role) {
        validate(role);
        if (sysRoleMapper.countByRoleKey(role.getRoleKey().trim(), null) > 0) {
            throw new ServiceException("权限字符已被使用");
        }
        Date now = new Date();
        String operator = SecurityUtils.getUsername();
        role.setRoleId(null);
        role.setRoleName(role.getRoleName().trim());
        role.setRoleKey(role.getRoleKey().trim());
        if (role.getRoleSort() == null) {
            role.setRoleSort(0);
        }
        if (!StringUtils.hasText(role.getStatus())) {
            role.setStatus("0");
        }
        role.setDataScope("1");
        role.setDelFlag("0");
        role.setCreateBy(operator);
        role.setCreateTime(now);
        role.setUpdateBy(operator);
        role.setUpdateTime(now);
        sysRoleMapper.insert(role);
        replaceMenus(role.getRoleId(), scopedMenuIds(null, role.getMenuIds()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(SysRole role) {
        if (role.getRoleId() == null) {
            throw new ServiceException("请选择要修改的角色");
        }
        SysRole existing = sysRoleMapper.selectById(role.getRoleId());
        if (existing == null || isHiddenAdminRole(existing)) {
            throw new ServiceException("角色不存在");
        }
        validate(role);
        if (existing.isAdmin() && !"admin".equals(role.getRoleKey().trim())) {
            throw new ServiceException("不能修改系统管理员的权限字符");
        }
        if (sysRoleMapper.countByRoleKey(role.getRoleKey().trim(), role.getRoleId()) > 0) {
            throw new ServiceException("权限字符已被使用");
        }
        if (existing.isAdmin() && "1".equals(role.getStatus())) {
            throw new ServiceException("不能停用系统管理员角色");
        }
        Date now = new Date();
        sysRoleMapper.update(null, new LambdaUpdateWrapper<SysRole>()
                .eq(SysRole::getRoleId, role.getRoleId())
                .set(SysRole::getRoleName, role.getRoleName().trim())
                .set(SysRole::getRoleKey, role.getRoleKey().trim())
                .set(SysRole::getRoleSort, role.getRoleSort() == null ? 0 : role.getRoleSort())
                .set(SysRole::getStatus, StringUtils.hasText(role.getStatus()) ? role.getStatus() : "0")
                .set(SysRole::getRemark, role.getRemark() == null ? "" : role.getRemark().trim())
                .set(SysRole::getUpdateBy, SecurityUtils.getUsername())
                .set(SysRole::getUpdateTime, now));
        if (!existing.isAdmin()) {
            replaceMenus(role.getRoleId(), scopedMenuIds(role.getRoleId(), role.getMenuIds()));
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void remove(Long[] roleIds) {
        if (roleIds == null || roleIds.length == 0) {
            throw new ServiceException("请选择要删除的角色");
        }
        for (Long roleId : roleIds) {
            SysRole role = sysRoleMapper.selectById(roleId);
            if (role == null || isHiddenAdminRole(role)) {
                throw new ServiceException("角色不存在");
            }
            if (role.isAdmin()) {
                throw new ServiceException("不能删除系统管理员角色");
            }
            List<Long> bound = sysUserRoleMapper.selectUserIdsByRoleId(roleId);
            if (bound != null && !bound.isEmpty()) {
                throw new ServiceException("角色「" + role.getRoleName() + "」仍有用户在使用，请先调整用户后再删除");
            }
            sysRoleMenuMapper.deleteByRoleId(roleId);
            sysRoleMapper.deleteById(roleId);
        }
    }

    public void changeStatus(Long roleId, String status) {
        if (roleId == null || !"0".equals(status) && !"1".equals(status)) {
            throw new ServiceException("请选择角色和目标状态");
        }
        SysRole role = sysRoleMapper.selectById(roleId);
        if (role == null || isHiddenAdminRole(role)) {
            throw new ServiceException("角色不存在");
        }
        if (role.isAdmin() && "1".equals(status)) {
            throw new ServiceException("不能停用系统管理员角色");
        }
        sysRoleMapper.update(null, new LambdaUpdateWrapper<SysRole>()
                .eq(SysRole::getRoleId, roleId)
                .set(SysRole::getStatus, status)
                .set(SysRole::getUpdateBy, SecurityUtils.getUsername())
                .set(SysRole::getUpdateTime, new Date()));
    }

    public void grantNewMenuToAdmin(Long menuId) {
        grantMenu(1L, menuId);
    }

    public void grantMenuToCurrentUserRoles(Long menuId) {
        Long userId = SecurityUtils.getLoginUser() == null ? null : SecurityUtils.getLoginUser().getUserId();
        if (userId == null) {
            return;
        }
        List<Long> roleIds = sysUserRoleMapper.selectRoleIdsByUserId(userId);
        if (roleIds == null) {
            return;
        }
        for (Long roleId : roleIds) {
            grantMenu(roleId, menuId);
        }
    }

    private void grantMenu(Long roleId, Long menuId) {
        if (roleId == null || menuId == null) {
            return;
        }
        List<Long> existing = sysRoleMenuMapper.selectMenuIdsByRoleId(roleId);
        if (existing != null && existing.contains(menuId)) {
            return;
        }
        sysRoleMenuMapper.insert(roleId, menuId);
    }

    private void validate(SysRole role) {
        if (role == null || !StringUtils.hasText(role.getRoleName()) || !StringUtils.hasText(role.getRoleKey())) {
            throw new ServiceException("请填写角色名称和权限字符");
        }
        if (role.getRoleName().trim().length() > 64) {
            throw new ServiceException("角色名称最多 64 字");
        }
        String key = role.getRoleKey().trim();
        if (key.contains(" ") || key.length() > 64) {
            throw new ServiceException("权限字符不能含空格，最多 64 位");
        }
    }

    private void replaceMenus(Long roleId, List<Long> menuIds) {
        sysRoleMenuMapper.deleteByRoleId(roleId);
        if (menuIds == null) {
            return;
        }
        for (Long menuId : menuIds) {
            if (menuId != null) {
                sysRoleMenuMapper.insert(roleId, menuId);
            }
        }
    }

    private List<Long> scopedMenuIds(Long roleId, List<Long> submitted) {
        assertMenusAssignable(submitted);
        if (SecurityUtils.isCurrentAdmin() || roleId == null) {
            return submitted;
        }
        Set<Long> allowed = allowedMenuIds();
        Set<Long> merged = new LinkedHashSet<>();
        List<Long> existing = sysRoleMenuMapper.selectMenuIdsByRoleId(roleId);
        if (existing != null) {
            for (Long menuId : existing) {
                if (menuId != null && !allowed.contains(menuId)) {
                    merged.add(menuId);
                }
            }
        }
        if (submitted != null) {
            for (Long menuId : submitted) {
                if (menuId != null && allowed.contains(menuId)) {
                    merged.add(menuId);
                }
            }
        }
        return new ArrayList<>(merged);
    }

    private void assertMenusAssignable(List<Long> menuIds) {
        if (SecurityUtils.isCurrentAdmin() || menuIds == null) {
            return;
        }
        Set<Long> allowed = allowedMenuIds();
        for (Long menuId : menuIds) {
            if (menuId != null && !allowed.contains(menuId)) {
                throw new ServiceException("只能勾选已授权的菜单");
            }
        }
    }

    private Set<Long> allowedMenuIds() {
        Long userId = SecurityUtils.getLoginUser() == null ? null : SecurityUtils.getLoginUser().getUserId();
        if (userId == null) {
            return new HashSet<>();
        }
        List<Long> ids = sysMenuMapper.selectMenuIdsByUserId(userId);
        return ids == null ? new HashSet<>() : new HashSet<>(ids);
    }

    private boolean isHiddenAdminRole(SysRole role) {
        return !SecurityUtils.isCurrentAdmin() && role != null && role.isAdmin();
    }
}
