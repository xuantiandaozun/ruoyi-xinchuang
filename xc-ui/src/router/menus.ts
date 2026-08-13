export interface MenuItem {
  path: string;
  title: string;
  icon?: string;
  children?: MenuItem[];
}

/** 操作员侧栏。后续改为后端菜单，标题保持业务语言。 */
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
      { path: "/system/log", title: "日志" },
      { path: "/system/job", title: "定时任务" }
    ]
  }
];
