import request from "@/api/request";
import type { AjaxResult, LoginBody } from "@/api/types";

export function login(data: LoginBody) {
  return request.post<AjaxResult<{ token: string }>>("/login", data);
}

export function getProfile() {
  return request.get<AjaxResult<{ userName: string; nickName: string }>>("/system/user/profile");
}

export function logout() {
  return request.post<AjaxResult>("/logout");
}
