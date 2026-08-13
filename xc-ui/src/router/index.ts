import { createRouter, createWebHistory, type RouteRecordRaw } from "vue-router";
import { getToken } from "@/utils/auth";
import { useUserStore } from "@/stores/user";
import { settings } from "@/settings";

const Layout = () => import("@/layout/index.vue");

export const routes: RouteRecordRaw[] = [
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/login/index.vue"),
    meta: { title: "登录", public: true }
  },
  {
    path: "/",
    component: Layout,
    redirect: "/workbench",
    children: [
      {
        path: "workbench",
        name: "Workbench",
        component: () => import("@/views/workbench/index.vue"),
        meta: { title: "工作台" }
      },
      {
        path: "system/user",
        name: "SystemUser",
        component: () => import("@/views/system/user/index.vue"),
        meta: { title: "用户" }
      },
      {
        path: "system/role",
        name: "SystemRole",
        component: () => import("@/views/system/role/index.vue"),
        meta: { title: "角色" }
      },
      {
        path: "system/menu",
        name: "SystemMenu",
        component: () => import("@/views/system/menu/index.vue"),
        meta: { title: "菜单" }
      },
      {
        path: "system/dict",
        name: "SystemDict",
        component: () => import("@/views/system/dict/index.vue"),
        meta: { title: "字典" }
      },
      {
        path: "system/log",
        name: "SystemLog",
        component: () => import("@/views/system/log/index.vue"),
        meta: { title: "日志" }
      }
    ]
  },
  {
    path: "/:pathMatch(.*)*",
    name: "NotFound",
    component: () => import("@/views/error/404.vue"),
    meta: { title: "页面不存在", public: true }
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach(async (to) => {
  const title = (to.meta.title as string) || settings.title;
  document.title = title;
  if (to.meta.public) {
    return true;
  }
  if (!getToken()) {
    return { path: "/login", query: { redirect: to.fullPath } };
  }
  const userStore = useUserStore();
    if (!userStore.sessionLoaded) {
    try {
      await userStore.loadSession();
    } catch {
      await userStore.logout();
      return { path: "/login", query: { redirect: to.fullPath } };
    }
  }
  return true;
});

export default router;
