import { defineStore } from "pinia";
import { getProfile, login as loginApi, logout as logoutApi } from "@/api/auth";
import { getToken, removeToken, setToken } from "@/utils/auth";
import type { AjaxResult, LoginBody } from "@/api/types";

const mockEnabled = import.meta.env.VITE_APP_MOCK_LOGIN === "true";

export const useUserStore = defineStore("user", {
  state: () => ({
    token: getToken(),
    userName: "",
    nickName: ""
  }),
  actions: {
    async login(form: LoginBody) {
      if (mockEnabled) {
        if (form.username === "admin" && form.password === "admin123") {
          this.token = "dev-mock-token";
          this.userName = "admin";
          this.nickName = "管理员";
          setToken(this.token);
          return;
        }
        throw new Error("账号或密码不正确");
      }
      const res = (await loginApi(form)) as unknown as AjaxResult<{ token?: string }>;
      const token = res.data?.token;
      if (!token) {
        throw new Error(res.msg || "登录结果无效");
      }
      this.token = token;
      setToken(token);
      try {
        const profile = (await getProfile()) as unknown as AjaxResult<{
          userName?: string;
          nickName?: string;
        }>;
        this.userName = profile.data?.userName || form.username;
        this.nickName = profile.data?.nickName || form.username;
      } catch {
        this.userName = form.username;
        this.nickName = form.username;
      }
    },
    async logout() {
      try {
        if (!mockEnabled && this.token) {
          await logoutApi();
        }
      } catch {
        /* 本地清会话即可 */
      }
      this.token = "";
      this.userName = "";
      this.nickName = "";
      removeToken();
    }
  }
});
