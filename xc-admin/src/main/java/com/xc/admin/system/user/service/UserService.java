package com.xc.admin.system.user.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.xc.admin.system.config.service.ConfigService;
import com.xc.admin.system.dept.domain.SysDept;
import com.xc.admin.system.dept.service.DeptService;
import com.xc.admin.system.role.domain.SysRole;
import com.xc.admin.system.role.mapper.SysRoleMapper;
import com.xc.admin.system.user.domain.ChangeStatusBody;
import com.xc.admin.system.user.domain.ResetPwdBody;
import com.xc.admin.system.user.domain.SysUser;
import com.xc.admin.system.user.domain.UserQuery;
import com.xc.admin.system.user.mapper.SysUserMapper;
import com.xc.admin.system.user.mapper.SysUserRoleMapper;
import com.xc.framework.security.SecurityUtils;
import com.xc.framework.web.PageData;
import com.xc.framework.web.ServiceException;

@Service
public class UserService {

    public static final String INIT_PASSWORD_KEY = "sys.user.initPassword";

    private final SysUserMapper sysUserMapper;
    private final DeptService deptService;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMapper sysRoleMapper;
    private final ConfigService configService;
    private final PasswordEncoder passwordEncoder;

    public UserService(SysUserMapper sysUserMapper, DeptService deptService,
                       SysUserRoleMapper sysUserRoleMapper, SysRoleMapper sysRoleMapper,
                       ConfigService configService, PasswordEncoder passwordEncoder) {
        this.sysUserMapper = sysUserMapper;
        this.deptService = deptService;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.configService = configService;
        this.passwordEncoder = passwordEncoder;
    }

    public PageData<SysUser> page(UserQuery query) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .like(StringUtils.hasText(query.getUserName()), SysUser::getUserName, query.getUserName())
                .like(StringUtils.hasText(query.getNickName()), SysUser::getNickName, query.getNickName())
                .eq(StringUtils.hasText(query.getStatus()), SysUser::getStatus, query.getStatus())
                .orderByAsc(SysUser::getUserId);
        if (query.getDeptId() != null) {
            List<Long> deptIds = deptService.idWithChildren(query.getDeptId());
            if (!deptIds.isEmpty()) {
                wrapper.in(SysUser::getDeptId, deptIds);
            }
        }
        excludeHiddenAdminUsers(wrapper);
        Page<SysUser> page = sysUserMapper.selectPage(query.toPage(), wrapper);
        fillDeptAndRoles(page.getRecords());
        return PageData.of(page);
    }

    public SysUser get(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null || isHiddenAdminUser(userId)) {
            throw new ServiceException("用户不存在");
        }
        fillDeptAndRoles(Collections.singletonList(user));
        user.setRoleIds(sysUserRoleMapper.selectRoleIdsByUserId(userId));
        return user;
    }

    @Transactional(rollbackFor = Exception.class)
    public void add(SysUser user) {
        validate(user, true);
        assertDeptAssignable(user.getDeptId());
        assertRolesAssignable(user.getRoleIds());
        if (sysUserMapper.countByUserName(user.getUserName().trim(), null) > 0) {
            throw new ServiceException("账号已被使用");
        }
        Date now = new Date();
        String operator = SecurityUtils.getUsername();
        user.setUserId(null);
        user.setUserName(user.getUserName().trim());
        user.setPassword(passwordEncoder.encode(resolveNewPassword(user.getPassword())));
        if (!StringUtils.hasText(user.getStatus())) {
            user.setStatus("0");
        }
        if (!StringUtils.hasText(user.getSex())) {
            user.setSex("0");
        }
        user.setDelFlag("0");
        user.setCreateBy(operator);
        user.setCreateTime(now);
        user.setUpdateBy(operator);
        user.setUpdateTime(now);
        sysUserMapper.insert(user);
        replaceRoles(user.getUserId(), user.getRoleIds());
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(SysUser user) {
        if (user.getUserId() == null) {
            throw new ServiceException("请选择要修改的用户");
        }
        SysUser existing = sysUserMapper.selectById(user.getUserId());
        if (existing == null || isHiddenAdminUser(user.getUserId())) {
            throw new ServiceException("用户不存在");
        }
        validate(user, false);
        assertDeptAssignable(user.getDeptId());
        assertRolesAssignable(user.getRoleIds());
        if (sysUserMapper.countByUserName(user.getUserName().trim(), user.getUserId()) > 0) {
            throw new ServiceException("账号已被使用");
        }
        if (SecurityUtils.isAdmin(user.getUserId()) && "1".equals(user.getStatus())) {
            throw new ServiceException("不能停用系统管理员");
        }
        Date now = new Date();
        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getUserId, user.getUserId())
                .set(SysUser::getDeptId, user.getDeptId())
                .set(SysUser::getUserName, user.getUserName().trim())
                .set(SysUser::getNickName, user.getNickName().trim())
                .set(SysUser::getEmail, blankToEmpty(user.getEmail()))
                .set(SysUser::getPhoneNumber, blankToEmpty(user.getPhoneNumber()))
                .set(SysUser::getSex, StringUtils.hasText(user.getSex()) ? user.getSex() : "0")
                .set(SysUser::getStatus, StringUtils.hasText(user.getStatus()) ? user.getStatus() : "0")
                .set(SysUser::getRemark, blankToEmpty(user.getRemark()))
                .set(SysUser::getUpdateBy, SecurityUtils.getUsername())
                .set(SysUser::getUpdateTime, now));
        replaceRoles(user.getUserId(), user.getRoleIds());
    }

    @Transactional(rollbackFor = Exception.class)
    public void remove(Long[] userIds) {
        if (userIds == null || userIds.length == 0) {
            throw new ServiceException("请选择要删除的用户");
        }
        Long currentId = SecurityUtils.getLoginUser() == null ? null : SecurityUtils.getLoginUser().getUserId();
        for (Long userId : userIds) {
            if (SecurityUtils.isAdmin(userId)) {
                throw new ServiceException(SecurityUtils.isCurrentAdmin() ? "不能删除系统管理员" : "用户不存在");
            }
            if (isHiddenAdminUser(userId)) {
                throw new ServiceException("用户不存在");
            }
            if (Objects.equals(currentId, userId)) {
                throw new ServiceException("不能删除当前登录账号");
            }
            sysUserRoleMapper.deleteByUserId(userId);
            sysUserMapper.deleteById(userId);
        }
    }

    public void resetPwd(ResetPwdBody body) {
        if (body == null || body.getUserId() == null) {
            throw new ServiceException("请选择要重置密码的用户");
        }
        if (!StringUtils.hasText(body.getPassword()) || body.getPassword().length() < 5) {
            throw new ServiceException("新密码至少 5 位");
        }
        SysUser existing = sysUserMapper.selectById(body.getUserId());
        if (existing == null || isHiddenAdminUser(body.getUserId())) {
            throw new ServiceException("用户不存在");
        }
        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getUserId, body.getUserId())
                .set(SysUser::getPassword, passwordEncoder.encode(body.getPassword()))
                .set(SysUser::getUpdateBy, SecurityUtils.getUsername())
                .set(SysUser::getUpdateTime, new Date()));
    }

    public void changeStatus(ChangeStatusBody body) {
        if (body == null || body.getUserId() == null || !StringUtils.hasText(body.getStatus())) {
            throw new ServiceException("请选择账号和目标状态");
        }
        if (!"0".equals(body.getStatus()) && !"1".equals(body.getStatus())) {
            throw new ServiceException("状态不正确");
        }
        if (sysUserMapper.selectById(body.getUserId()) == null || isHiddenAdminUser(body.getUserId())) {
            throw new ServiceException("用户不存在");
        }
        if (SecurityUtils.isAdmin(body.getUserId()) && "1".equals(body.getStatus())) {
            throw new ServiceException("不能停用系统管理员");
        }
        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getUserId, body.getUserId())
                .set(SysUser::getStatus, body.getStatus())
                .set(SysUser::getUpdateBy, SecurityUtils.getUsername())
                .set(SysUser::getUpdateTime, new Date()));
    }

    public List<SysDept> deptOptions() {
        return deptService.options();
    }

    public List<SysRole> roleOptions() {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getStatus, "0")
                .orderByAsc(SysRole::getRoleSort)
                .orderByAsc(SysRole::getRoleId);
        if (!SecurityUtils.isCurrentAdmin()) {
            wrapper.ne(SysRole::getRoleId, 1L);
        }
        return sysRoleMapper.selectList(wrapper);
    }

    public void recordLogin(Long userId, String ip) {
        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getUserId, userId)
                .set(SysUser::getLoginIp, ip)
                .set(SysUser::getLoginDate, new Date()));
    }

    private void validate(SysUser user, boolean creating) {
        if (user == null || !StringUtils.hasText(user.getUserName()) || !StringUtils.hasText(user.getNickName())) {
            throw new ServiceException("请填写账号和名称");
        }
        String userName = user.getUserName().trim();
        if (userName.length() < 2 || userName.length() > 64 || userName.contains(" ")) {
            throw new ServiceException("账号为 2～64 位，不能含空格");
        }
        if (user.getNickName().trim().isEmpty() || user.getNickName().length() > 64) {
            throw new ServiceException("名称不能为空，最多 64 字");
        }
        if (creating && StringUtils.hasText(user.getPassword()) && user.getPassword().length() < 5) {
            throw new ServiceException("密码至少 5 位");
        }
    }

    public String initPassword() {
        String value = configService.getValue(INIT_PASSWORD_KEY);
        return value == null ? "" : value;
    }

    private String resolveNewPassword(String password) {
        if (StringUtils.hasText(password)) {
            return password;
        }
        String initial = initPassword();
        if (!StringUtils.hasText(initial) || initial.length() < 5) {
            throw new ServiceException("请填写密码，或在参数设置中配置至少 5 位的账号初始密码");
        }
        return initial;
    }

    private void replaceRoles(Long userId, List<Long> roleIds) {
        sysUserRoleMapper.deleteByUserId(userId);
        if (roleIds == null) {
            return;
        }
        for (Long roleId : roleIds) {
            if (roleId != null) {
                sysUserRoleMapper.insert(userId, roleId);
            }
        }
    }

    private void fillDeptAndRoles(List<SysUser> users) {
        if (users == null || users.isEmpty()) {
            return;
        }
        List<SysDept> depts = deptService.listAll();
        Map<Long, String> deptNames = new HashMap<>();
        for (SysDept dept : depts) {
            deptNames.put(dept.getDeptId(), dept.getDeptName());
        }
        List<SysRole> roles = sysRoleMapper.selectList(null);
        Map<Long, String> roleNames = new HashMap<>();
        for (SysRole role : roles) {
            roleNames.put(role.getRoleId(), role.getRoleName());
        }
        for (SysUser user : users) {
            user.setDeptName(deptNames.get(user.getDeptId()));
            List<Long> roleIds = sysUserRoleMapper.selectRoleIdsByUserId(user.getUserId());
            user.setRoleIds(roleIds);
            List<String> names = new ArrayList<>();
            for (Long roleId : roleIds == null ? Collections.<Long>emptyList() : roleIds) {
                String name = roleNames.get(roleId);
                if (name != null) {
                    names.add(name);
                }
            }
            user.setRoleNames(names.stream().collect(Collectors.joining("、")));
        }
    }

    private void assertDeptAssignable(Long deptId) {
        if (deptId == null) {
            return;
        }
        SysDept dept = deptService.get(deptId);
        if ("1".equals(dept.getStatus())) {
            throw new ServiceException("不能选择已停用的部门");
        }
    }

    private void assertRolesAssignable(List<Long> roleIds) {
        if (roleIds == null || SecurityUtils.isCurrentAdmin()) {
            return;
        }
        for (Long roleId : roleIds) {
            if (roleId != null && roleId == 1L) {
                throw new ServiceException("不能分配系统管理员角色");
            }
        }
    }

    private void excludeHiddenAdminUsers(LambdaQueryWrapper<SysUser> wrapper) {
        if (SecurityUtils.isCurrentAdmin()) {
            return;
        }
        wrapper.ne(SysUser::getUserId, 1L);
        List<Long> adminUsers = sysUserRoleMapper.selectUserIdsByRoleId(1L);
        if (adminUsers != null && !adminUsers.isEmpty()) {
            wrapper.notIn(SysUser::getUserId, adminUsers);
        }
    }

    private boolean isHiddenAdminUser(Long userId) {
        if (SecurityUtils.isCurrentAdmin()) {
            return false;
        }
        if (SecurityUtils.isAdmin(userId)) {
            return true;
        }
        List<Long> roleIds = sysUserRoleMapper.selectRoleIdsByUserId(userId);
        return roleIds != null && roleIds.contains(1L);
    }

    private static String blankToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
