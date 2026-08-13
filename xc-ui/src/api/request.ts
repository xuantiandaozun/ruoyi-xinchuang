import axios from "axios";
import { ElMessage } from "element-plus";
import { getToken, removeToken } from "@/utils/auth";
import type { AjaxResult } from "@/api/types";

const request = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API,
  timeout: 20000
});

request.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers = config.headers || {};
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

request.interceptors.response.use(
  (response) => {
    const body = response.data as AjaxResult;
    if (body && typeof body.code === "number" && body.code !== 200) {
      ElMessage.error(body.msg || "操作失败");
      if (body.code === 401) {
        removeToken();
      }
      return Promise.reject(body);
    }
    return body as unknown as typeof response;
  },
  (error) => {
    const status = error?.response?.status;
    if (status === 401) {
      removeToken();
      ElMessage.error("登录已失效，请重新登录");
    } else if (!error.response) {
      ElMessage.error("无法连接服务，请确认后台已启动");
    } else {
      ElMessage.error("请求失败，请稍后重试");
    }
    return Promise.reject(error);
  }
);

export default request;
