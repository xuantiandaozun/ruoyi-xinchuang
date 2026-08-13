import type { SysMenu } from "@/api/system/menu";

export interface MenuItem {
  path: string;
  title: string;
  icon?: string;
  children?: MenuItem[];
}

/** 无后台 mock 时的侧栏。接通后由当前用户菜单覆盖。 */
export const sideMenus: MenuItem[] = [
  {
    path: "/workbench",
    title: "工作台"
  },
  {
    path: "/system",
    title: "系统管理",
    children: [
      { path: "/system/user", title: "用户" },
      { path: "/system/role", title: "角色" },
      { path: "/system/menu", title: "菜单" },
      { path: "/system/dict", title: "字典" },
      { path: "/system/log", title: "日志" }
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
    if (node.menuType === "M") {
      const children = toSideMenus(node.children || [], path);
      if (!children.length) {
        continue;
      }
      items.push({ path, title: node.menuName || path, children });
      continue;
    }
    if (!knownPaths.has(path)) {
      continue;
    }
    items.push({ path, title: node.menuName || path });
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
