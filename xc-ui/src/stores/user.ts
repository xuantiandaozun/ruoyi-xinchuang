import { defineStore } from "pinia";
import { getProfile, login as loginApi, logout as logoutApi } from "@/api/auth";
import { listRouters } from "@/api/system/menu";
import { getToken, removeToken, setToken } from "@/utils/auth";
import { sideMenus, toSideMenus, type MenuItem } from "@/router/menus";
import type { LoginBody } from "@/api/types";

const mockEnabled = import.meta.env.VITE_APP_MOCK_LOGIN === "true";

export const useUserStore = defineStore("user", {
  state: () => ({
    token: getToken(),
    userId: undefined as number | undefined,
    userName: "",
    nickName: "",
    roles: [] as string[],
    permissions: [] as string[],
    menus: [] as MenuItem[],
    sessionLoaded: false
  }),
  getters: {
    isAdmin: (state) => state.userId === 1 || state.roles.includes("admin")
  },
  actions: {
    async login(form: LoginBody) {
      if (mockEnabled) {
        if (form.username === "admin" && form.password === "admin123") {
          this.token = "dev-mock-token";
          this.userId = 1;
          this.userName = "admin";
          this.nickName = "管理员";
          this.roles = ["admin"];
          this.permissions = ["*:*:*"];
          this.menus = sideMenus;
          this.sessionLoaded = true;
          setToken(this.token);
          return;
        }
        throw new Error("账号或密码不正确");
      }
      const res = await loginApi(form);
      const token = res.data?.token;
      if (!token) {
        throw new Error(res.msg || "登录结果无效");
      }
      this.token = token;
      setToken(token);
      await this.loadSession();
    },
    async loadSession() {
      if (mockEnabled) {
        this.userId = this.userId || 1;
        this.userName = this.userName || "admin";
        this.nickName = this.nickName || "管理员";
        this.permissions = this.permissions.length ? this.permissions : ["*:*:*"];
        this.menus = this.menus.length ? this.menus : sideMenus;
        this.sessionLoaded = true;
        return;
      }
      const profile = await getProfile();
      this.userId = profile.data?.userId;
      this.userName = profile.data?.userName || "";
      this.nickName = profile.data?.nickName || this.userName;
      this.roles = profile.data?.roles || [];
      this.permissions = profile.data?.permissions || [];
      const routers = await listRouters();
      this.menus = toSideMenus(routers.data || []);
      this.sessionLoaded = true;
    },
    async logout(remote = true) {
      try {
        if (remote && !mockEnabled && this.token) {
          await logoutApi();
        }
      } catch {
        /* 本地清会话即可 */
      }
      this.token = "";
      this.userId = undefined;
      this.userName = "";
      this.nickName = "";
      this.roles = [];
      this.permissions = [];
      this.menus = [];
      this.sessionLoaded = false;
      removeToken();
    }
  }
});
