package com.xc.admin.system.menu.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;

import com.xc.admin.system.menu.domain.SysMenu;
import com.xc.admin.system.menu.mapper.SysMenuMapper;
import com.xc.admin.system.role.mapper.SysRoleMenuMapper;
import com.xc.admin.system.role.service.RoleService;
import com.xc.framework.security.LoginUser;
import com.xc.framework.security.SecurityUtils;
import com.xc.framework.web.ServiceException;

@Service
public class MenuService {

    private final SysMenuMapper sysMenuMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final RoleService roleService;

    public MenuService(SysMenuMapper sysMenuMapper, SysRoleMenuMapper sysRoleMenuMapper, RoleService roleService) {
        this.sysMenuMapper = sysMenuMapper;
        this.sysRoleMenuMapper = sysRoleMenuMapper;
        this.roleService = roleService;
    }

    public List<SysMenu> routers() {
        LoginUser current = SecurityUtils.getLoginUser();
        if (current == null || current.getUserId() == null) {
            throw new ServiceException("请先登录");
        }
        List<SysMenu> menus;
        if (SecurityUtils.isCurrentAdmin()) {
            menus = sysMenuMapper.selectAllRouterMenus();
        } else {
            menus = sysMenuMapper.selectRouterMenusByUserId(current.getUserId());
        }
        return buildTree(menus);
    }

    public List<SysMenu> tree(String menuName, String status) {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<SysMenu>()
                .like(StringUtils.hasText(menuName), SysMenu::getMenuName, menuName)
                .eq(StringUtils.hasText(status), SysMenu::getStatus, status)
                .orderByAsc(SysMenu::getParentId)
                .orderByAsc(SysMenu::getOrderNum)
                .orderByAsc(SysMenu::getMenuId);
        List<SysMenu> menus = sysMenuMapper.selectList(wrapper);
        return buildTree(retainAccessible(menus));
    }

    public List<SysMenu> assignableTree() {
        if (SecurityUtils.isCurrentAdmin()) {
            return buildTree(sysMenuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                    .orderByAsc(SysMenu::getParentId)
                    .orderByAsc(SysMenu::getOrderNum)
                    .orderByAsc(SysMenu::getMenuId)));
        }
        Long userId = currentUserId();
        return buildTree(sysMenuMapper.selectMenusByUserId(userId));
    }

    public SysMenu get(Long menuId) {
        SysMenu menu = sysMenuMapper.selectById(menuId);
        if (menu == null || !canAccessMenu(menuId)) {
            throw new ServiceException("菜单不存在");
        }
        return menu;
    }

    @Transactional(rollbackFor = Exception.class)
    public void add(SysMenu menu) {
        validate(menu);
        assertParentAllowed(menu.getParentId());
        Date now = new Date();
        String operator = SecurityUtils.getUsername();
        menu.setMenuId(null);
        fillDefaults(menu);
        menu.setCreateBy(operator);
        menu.setCreateTime(now);
        menu.setUpdateBy(operator);
        menu.setUpdateTime(now);
        sysMenuMapper.insert(menu);
        roleService.grantNewMenuToAdmin(menu.getMenuId());
        if (!SecurityUtils.isCurrentAdmin()) {
            roleService.grantMenuToCurrentUserRoles(menu.getMenuId());
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(SysMenu menu) {
        if (menu.getMenuId() == null) {
            throw new ServiceException("请选择要修改的菜单");
        }
        if (sysMenuMapper.selectById(menu.getMenuId()) == null || !canAccessMenu(menu.getMenuId())) {
            throw new ServiceException("菜单不存在");
        }
        validate(menu);
        assertParentAllowed(menu.getParentId());
        if (menu.getParentId() != null && menu.getParentId().equals(menu.getMenuId())) {
            throw new ServiceException("上级不能选择自己");
        }
        fillDefaults(menu);
        sysMenuMapper.update(null, new LambdaUpdateWrapper<SysMenu>()
                .eq(SysMenu::getMenuId, menu.getMenuId())
                .set(SysMenu::getMenuName, menu.getMenuName().trim())
                .set(SysMenu::getParentId, menu.getParentId() == null ? 0L : menu.getParentId())
                .set(SysMenu::getOrderNum, menu.getOrderNum())
                .set(SysMenu::getRoutePath, menu.getRoutePath())
                .set(SysMenu::getComponent, menu.getComponent())
                .set(SysMenu::getMenuType, menu.getMenuType())
                .set(SysMenu::getVisible, menu.getVisible())
                .set(SysMenu::getStatus, menu.getStatus())
                .set(SysMenu::getPerms, menu.getPerms())
                .set(SysMenu::getIcon, menu.getIcon())
                .set(SysMenu::getRemark, menu.getRemark() == null ? "" : menu.getRemark())
                .set(SysMenu::getUpdateBy, SecurityUtils.getUsername())
                .set(SysMenu::getUpdateTime, new Date()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void remove(Long menuId) {
        if (menuId == null) {
            throw new ServiceException("请选择要删除的菜单");
        }
        if (sysMenuMapper.selectById(menuId) == null || !canAccessMenu(menuId)) {
            throw new ServiceException("菜单不存在");
        }
        Long children = sysMenuMapper.selectCount(new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getParentId, menuId));
        if (children != null && children > 0) {
            throw new ServiceException("请先删除下级菜单");
        }
        sysRoleMenuMapper.deleteByMenuId(menuId);
        sysMenuMapper.deleteById(menuId);
    }

    public static List<SysMenu> buildTree(List<SysMenu> menus) {
        List<SysMenu> roots = new ArrayList<>();
        if (menus == null || menus.isEmpty()) {
            return roots;
        }
        Map<Long, SysMenu> index = new LinkedHashMap<>();
        for (SysMenu menu : menus) {
            menu.setChildren(new ArrayList<>());
            index.put(menu.getMenuId(), menu);
        }
        for (SysMenu menu : menus) {
            Long parentId = menu.getParentId() == null ? 0L : menu.getParentId();
            SysMenu parent = index.get(parentId);
            if (parent != null) {
                parent.getChildren().add(menu);
            } else {
                roots.add(menu);
            }
        }
        sortTree(roots);
        return roots;
    }

    private static void sortTree(List<SysMenu> nodes) {
        nodes.sort(Comparator.comparing((SysMenu m) -> m.getOrderNum() == null ? 0 : m.getOrderNum())
                .thenComparing(m -> m.getMenuId() == null ? 0L : m.getMenuId()));
        for (SysMenu node : nodes) {
            if (node.getChildren() == null || node.getChildren().isEmpty()) {
                node.setChildren(null);
            } else {
                sortTree(node.getChildren());
            }
        }
    }

    private void validate(SysMenu menu) {
        if (menu == null || !StringUtils.hasText(menu.getMenuName())) {
            throw new ServiceException("请填写菜单名称");
        }
        if (!StringUtils.hasText(menu.getMenuType())
                || !"MCF".contains(menu.getMenuType())
                || menu.getMenuType().length() != 1) {
            throw new ServiceException("请选择菜单类型");
        }
        if (menu.getMenuName().trim().length() > 64) {
            throw new ServiceException("菜单名称最多 64 字");
        }
    }

    private void fillDefaults(SysMenu menu) {
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }
        if (menu.getOrderNum() == null) {
            menu.setOrderNum(0);
        }
        if (!StringUtils.hasText(menu.getVisible())) {
            menu.setVisible("0");
        }
        if (!StringUtils.hasText(menu.getStatus())) {
            menu.setStatus("0");
        }
        if (menu.getRoutePath() == null) {
            menu.setRoutePath("");
        }
        if (menu.getComponent() == null) {
            menu.setComponent("");
        }
        if (menu.getPerms() == null) {
            menu.setPerms("");
        }
        if (!isTopLevel(menu) || "F".equals(menu.getMenuType())) {
            menu.setIcon("");
        } else if (menu.getIcon() == null) {
            menu.setIcon("");
        }
    }

    private static boolean isTopLevel(SysMenu menu) {
        return menu.getParentId() == null || menu.getParentId() == 0L;
    }

    private List<SysMenu> retainAccessible(List<SysMenu> menus) {
        if (SecurityUtils.isCurrentAdmin() || menus == null || menus.isEmpty()) {
            return menus;
        }
        Set<Long> allowed = allowedMenuIds();
        List<SysMenu> result = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (menu.getMenuId() != null && allowed.contains(menu.getMenuId())) {
                result.add(menu);
            }
        }
        return result;
    }

    private void assertParentAllowed(Long parentId) {
        if (parentId == null || parentId == 0L) {
            if (!SecurityUtils.isCurrentAdmin()) {
                throw new ServiceException("请选择已授权的上级菜单");
            }
            return;
        }
        if (!canAccessMenu(parentId)) {
            throw new ServiceException("请选择已授权的上级菜单");
        }
    }

    private boolean canAccessMenu(Long menuId) {
        if (SecurityUtils.isCurrentAdmin()) {
            return true;
        }
        return menuId != null && allowedMenuIds().contains(menuId);
    }

    private Set<Long> allowedMenuIds() {
        Long userId = currentUserId();
        List<Long> ids = sysMenuMapper.selectMenuIdsByUserId(userId);
        return ids == null ? new HashSet<>() : new HashSet<>(ids);
    }

    private Long currentUserId() {
        LoginUser current = SecurityUtils.getLoginUser();
        if (current == null || current.getUserId() == null) {
            throw new ServiceException("请先登录");
        }
        return current.getUserId();
    }
}
