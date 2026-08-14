package com.xc.admin.system.dept.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;

import com.xc.admin.system.dept.domain.SysDept;
import com.xc.admin.system.dept.mapper.SysDeptMapper;
import com.xc.admin.system.role.mapper.SysRoleDeptMapper;
import com.xc.admin.system.user.domain.SysUser;
import com.xc.admin.system.user.mapper.SysUserMapper;
import com.xc.framework.security.SecurityUtils;
import com.xc.framework.web.ServiceException;

@Service
public class DeptService {

    private final SysDeptMapper sysDeptMapper;
    private final SysUserMapper sysUserMapper;
    private final SysRoleDeptMapper sysRoleDeptMapper;

    public DeptService(SysDeptMapper sysDeptMapper, SysUserMapper sysUserMapper,
                       SysRoleDeptMapper sysRoleDeptMapper) {
        this.sysDeptMapper = sysDeptMapper;
        this.sysUserMapper = sysUserMapper;
        this.sysRoleDeptMapper = sysRoleDeptMapper;
    }

    public List<SysDept> listAll() {
        return sysDeptMapper.selectList(new LambdaQueryWrapper<SysDept>()
                .orderByAsc(SysDept::getParentId)
                .orderByAsc(SysDept::getOrderNum)
                .orderByAsc(SysDept::getDeptId));
    }

    public List<SysDept> tree(String deptName, String status) {
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<SysDept>()
                .like(StringUtils.hasText(deptName), SysDept::getDeptName, deptName)
                .eq(StringUtils.hasText(status), SysDept::getStatus, status)
                .orderByAsc(SysDept::getParentId)
                .orderByAsc(SysDept::getOrderNum)
                .orderByAsc(SysDept::getDeptId);
        return buildTree(sysDeptMapper.selectList(wrapper));
    }

    public List<SysDept> options() {
        return tree(null, "0");
    }

    public List<Long> idWithChildren(Long deptId) {
        List<Long> ids = new ArrayList<>();
        if (deptId == null) {
            return ids;
        }
        ids.add(deptId);
        for (SysDept dept : listAll()) {
            if (dept.getDeptId() != null && !dept.getDeptId().equals(deptId)
                    && containsDeptId(dept.getAncestors(), deptId)) {
                ids.add(dept.getDeptId());
            }
        }
        return ids;
    }

    public SysDept get(Long deptId) {
        SysDept dept = sysDeptMapper.selectById(deptId);
        if (dept == null) {
            throw new ServiceException("部门不存在");
        }
        return dept;
    }

    @Transactional(rollbackFor = Exception.class)
    public void add(SysDept dept) {
        validate(dept, null);
        Date now = new Date();
        String operator = SecurityUtils.getUsername();
        dept.setDeptId(null);
        fillDefaults(dept);
        dept.setAncestors(buildAncestors(dept.getParentId()));
        dept.setDelFlag("0");
        dept.setCreateBy(operator);
        dept.setCreateTime(now);
        dept.setUpdateBy(operator);
        dept.setUpdateTime(now);
        sysDeptMapper.insert(dept);
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(SysDept dept) {
        if (dept.getDeptId() == null) {
            throw new ServiceException("请选择要修改的部门");
        }
        SysDept existing = sysDeptMapper.selectById(dept.getDeptId());
        if (existing == null) {
            throw new ServiceException("部门不存在");
        }
        validate(dept, dept.getDeptId());
        Long newParentId = dept.getParentId() == null ? 0L : dept.getParentId();
        if (dept.getDeptId().equals(newParentId)) {
            throw new ServiceException("上级不能选择自己");
        }
        if (containsDeptId(buildAncestors(newParentId), dept.getDeptId())) {
            throw new ServiceException("上级不能选择自己的下级");
        }
        fillDefaults(dept);
        String oldAncestors = existing.getAncestors() == null ? "0" : existing.getAncestors();
        String newAncestors = buildAncestors(newParentId);
        Date now = new Date();
        sysDeptMapper.update(null, new LambdaUpdateWrapper<SysDept>()
                .eq(SysDept::getDeptId, dept.getDeptId())
                .set(SysDept::getParentId, newParentId)
                .set(SysDept::getAncestors, newAncestors)
                .set(SysDept::getDeptName, dept.getDeptName().trim())
                .set(SysDept::getOrderNum, dept.getOrderNum())
                .set(SysDept::getLeader, blankToEmpty(dept.getLeader()))
                .set(SysDept::getPhone, blankToEmpty(dept.getPhone()))
                .set(SysDept::getEmail, blankToEmpty(dept.getEmail()))
                .set(SysDept::getStatus, dept.getStatus())
                .set(SysDept::getUpdateBy, SecurityUtils.getUsername())
                .set(SysDept::getUpdateTime, now));
        if (!oldAncestors.equals(newAncestors)) {
            rewriteDescendantAncestors(dept.getDeptId(), oldAncestors, newAncestors);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void remove(Long deptId) {
        if (deptId == null) {
            throw new ServiceException("请选择要删除的部门");
        }
        if (sysDeptMapper.selectById(deptId) == null) {
            throw new ServiceException("部门不存在");
        }
        Long children = sysDeptMapper.selectCount(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getParentId, deptId));
        if (children != null && children > 0) {
            throw new ServiceException("请先删除下级部门");
        }
        Long users = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getDeptId, deptId));
        if (users != null && users > 0) {
            throw new ServiceException("该部门下还有用户，不能删除");
        }
        sysRoleDeptMapper.deleteByDeptId(deptId);
        sysDeptMapper.deleteById(deptId);
    }

    public static List<SysDept> buildTree(List<SysDept> depts) {
        Map<Long, SysDept> index = new LinkedHashMap<>();
        for (SysDept dept : depts) {
            dept.setChildren(new ArrayList<>());
            index.put(dept.getDeptId(), dept);
        }
        List<SysDept> roots = new ArrayList<>();
        for (SysDept dept : depts) {
            Long parentId = dept.getParentId() == null ? 0L : dept.getParentId();
            SysDept parent = index.get(parentId);
            if (parent != null) {
                parent.getChildren().add(dept);
            } else {
                roots.add(dept);
            }
        }
        sortTree(roots);
        return roots;
    }

    private static void sortTree(List<SysDept> nodes) {
        nodes.sort(Comparator.comparing((SysDept d) -> d.getOrderNum() == null ? 0 : d.getOrderNum())
                .thenComparing(d -> d.getDeptId() == null ? 0L : d.getDeptId()));
        for (SysDept node : nodes) {
            if (node.getChildren() == null || node.getChildren().isEmpty()) {
                node.setChildren(null);
            } else {
                sortTree(node.getChildren());
            }
        }
    }

    private void validate(SysDept dept, Long excludeId) {
        if (dept == null || !StringUtils.hasText(dept.getDeptName())) {
            throw new ServiceException("请填写部门名称");
        }
        String name = dept.getDeptName().trim();
        if (name.length() > 64) {
            throw new ServiceException("部门名称最多 64 字");
        }
        Long parentId = dept.getParentId() == null ? 0L : dept.getParentId();
        if (parentId != 0L && sysDeptMapper.selectById(parentId) == null) {
            throw new ServiceException("上级部门不存在");
        }
        Long sameName = sysDeptMapper.selectCount(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getParentId, parentId)
                .eq(SysDept::getDeptName, name)
                .ne(excludeId != null, SysDept::getDeptId, excludeId));
        if (sameName != null && sameName > 0) {
            throw new ServiceException("同一上级下部门名称不能重复");
        }
        if (StringUtils.hasText(dept.getPhone()) && dept.getPhone().trim().length() > 16) {
            throw new ServiceException("联系电话最多 16 位");
        }
        if (StringUtils.hasText(dept.getEmail())) {
            String email = dept.getEmail().trim();
            if (email.length() > 64 || !email.contains("@")) {
                throw new ServiceException("请填写正确的邮箱");
            }
        }
        if (StringUtils.hasText(dept.getLeader()) && dept.getLeader().trim().length() > 64) {
            throw new ServiceException("负责人最多 64 字");
        }
    }

    private void fillDefaults(SysDept dept) {
        if (dept.getParentId() == null) {
            dept.setParentId(0L);
        }
        if (dept.getOrderNum() == null) {
            dept.setOrderNum(0);
        }
        if (!StringUtils.hasText(dept.getStatus())) {
            dept.setStatus("0");
        } else if (!"0".equals(dept.getStatus()) && !"1".equals(dept.getStatus())) {
            throw new ServiceException("状态不正确");
        }
        dept.setLeader(blankToEmpty(dept.getLeader()));
        dept.setPhone(blankToEmpty(dept.getPhone()));
        dept.setEmail(blankToEmpty(dept.getEmail()));
    }

    private String buildAncestors(Long parentId) {
        if (parentId == null || parentId == 0L) {
            return "0";
        }
        SysDept parent = sysDeptMapper.selectById(parentId);
        if (parent == null) {
            throw new ServiceException("上级部门不存在");
        }
        String parentAncestors = StringUtils.hasText(parent.getAncestors()) ? parent.getAncestors() : "0";
        return parentAncestors + "," + parent.getDeptId();
    }

    private void rewriteDescendantAncestors(Long deptId, String oldAncestors, String newAncestors) {
        for (SysDept child : listAll()) {
            if (child.getDeptId() == null || child.getDeptId().equals(deptId)) {
                continue;
            }
            String current = child.getAncestors() == null ? "" : child.getAncestors();
            if (!current.equals(oldAncestors) && !current.startsWith(oldAncestors + ",")) {
                continue;
            }
            if (!containsDeptId(current, deptId)) {
                continue;
            }
            String updated = newAncestors + current.substring(oldAncestors.length());
            sysDeptMapper.update(null, new LambdaUpdateWrapper<SysDept>()
                    .eq(SysDept::getDeptId, child.getDeptId())
                    .set(SysDept::getAncestors, updated)
                    .set(SysDept::getUpdateBy, SecurityUtils.getUsername())
                    .set(SysDept::getUpdateTime, new Date()));
        }
    }

    static boolean containsDeptId(String ancestors, Long deptId) {
        if (!StringUtils.hasText(ancestors) || deptId == null) {
            return false;
        }
        String needle = String.valueOf(deptId);
        for (String part : ancestors.split(",")) {
            if (needle.equals(part.trim())) {
                return true;
            }
        }
        return false;
    }

    private static String blankToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
