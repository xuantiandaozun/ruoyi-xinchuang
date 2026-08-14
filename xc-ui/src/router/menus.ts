import type { SysMenu } from "@/api/system/menu";

export interface MenuItem {
  path: string;
  title: string;
  icon?: string;
  children?: MenuItem[];
}

/** 无后台 mock 时的侧栏。接通后由当前用户菜单覆盖。侧栏只给一级菜单配图标。 */
const pathIcons: Record<string, string> = {
  "/workbench": "Odometer",
  "/system": "Setting",
  "/monitor": "Monitor"
};

export const sideMenus: MenuItem[] = [
  {
    path: "/workbench",
    title: "工作台",
    icon: "Odometer"
  },
  {
    path: "/system",
    title: "系统管理",
    icon: "Setting",
    children: [
      { path: "/system/user", title: "用户管理" },
      { path: "/system/dept", title: "部门管理" },
      { path: "/system/role", title: "角色管理" },
      { path: "/system/menu", title: "菜单管理" },
      { path: "/system/dict", title: "字典管理" },
      { path: "/system/config", title: "参数设置" },
      { path: "/system/log", title: "日志管理" }
    ]
  },
  {
    path: "/monitor",
    title: "系统监控",
    icon: "Monitor",
    children: [
      { path: "/monitor/online", title: "在线用户" },
      { path: "/monitor/server", title: "服务监控" },
      { path: "/monitor/cache", title: "缓存监控" },
      { path: "/monitor/cacheList", title: "缓存列表" }
    ]
  }
];

const knownPaths = new Set(sideMenus.flatMap((item) => {
  if (item.children?.length) {
    return item.children.map((child) => child.path);
  }
  return [item.path];
}));

export function toSideMenus(nodes: SysMenu[], parentPath = ""): MenuItem[] {
  const items: MenuItem[] = [];
  for (const node of nodes) {
    if (node.menuType === "F" || node.visible === "1") {
      continue;
    }
    const path = absPath(parentPath, node.routePath);
    const topLevel = !parentPath;
    if (node.menuType === "M") {
      const children = toSideMenus(node.children || [], path);
      if (!children.length) {
        continue;
      }
      items.push({
        path,
        title: node.menuName || path,
        icon: topLevel ? node.icon || pathIcons[path] : undefined,
        children
      });
      continue;
    }
    if (!knownPaths.has(path)) {
      continue;
    }
    items.push({
      path,
      title: node.menuName || path,
      icon: topLevel ? node.icon || pathIcons[path] : undefined
    });
  }
  return items;
}

function absPath(parent: string, routePath?: string): string {
  if (!routePath) {
    return parent || "/";
  }
  if (routePath.startsWith("/")) {
    return routePath;
  }
  if (!parent) {
    return "/" + routePath;
  }
  return parent.replace(/\/$/, "") + "/" + routePath;
}
