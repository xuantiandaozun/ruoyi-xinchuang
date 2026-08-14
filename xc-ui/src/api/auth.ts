import request from "@/api/request";
import type { AjaxResult, LoginBody } from "@/api/types";

export interface ProfileInfo {
  userId?: number;
  userName: string;
  nickName: string;
  email?: string;
  phoneNumber?: string;
  sex?: string;
  deptName?: string;
  roleNames?: string;
  createTime?: string;
  loginDate?: string;
  loginIp?: string;
  roles?: string[];
  permissions?: string[];
}

export interface ProfileBody {
  nickName: string;
  email?: string;
  phoneNumber?: string;
  sex?: string;
}

export interface UpdatePwdBody {
  oldPassword: string;
  newPassword: string;
}

export function login(data: LoginBody) {
  return request.post("/login", data) as Promise<AjaxResult<{ token: string }>>;
}

export function getProfile() {
  return request.get("/system/user/profile") as Promise<AjaxResult<ProfileInfo>>;
}

export function updateProfile(data: ProfileBody) {
  return request.put("/system/user/profile", data) as Promise<AjaxResult>;
}

export function updatePwd(data: UpdatePwdBody) {
  return request.put("/system/user/profile/updatePwd", data) as Promise<AjaxResult>;
}

export function logout() {
  return request.post("/logout") as Promise<AjaxResult>;
}
