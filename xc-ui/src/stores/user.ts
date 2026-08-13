import { defineStore } from "pinia";
import { login as loginApi } from "@/api/auth";
import { getToken, removeToken, setToken } from "@/utils/auth";
import type { LoginBody } from "@/api/types";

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
      const res = await loginApi(form);
      const token = (res as unknown as { data?: { token?: string } }).data?.token;
      if (!token) {
        throw new Error("登录结果无效");
      }
      this.token = token;
      this.userName = form.username;
      this.nickName = form.username;
      setToken(token);
    },
    logout() {
      this.token = "";
      this.userName = "";
      this.nickName = "";
      removeToken();
    }
  }
});
