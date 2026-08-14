import request from "@/api/request";
import type { AjaxResult, PageData, PageQuery } from "@/api/types";
import type { SysDept } from "@/api/system/dept";

export interface SysUser {
  userId?: number;
  deptId?: number | null;
  userName?: string;
  nickName?: string;
  email?: string;
  phoneNumber?: string;
  sex?: string;
  password?: string;
  status?: string;
  remark?: string;
  deptName?: string;
  roleIds?: number[];
  roleNames?: string;
  createTime?: string;
}

export interface UserQuery extends PageQuery {
  userName?: string;
  status?: string;
  deptId?: number;
}

export interface RoleOption {
  roleId: number;
  roleName: string;
  status?: string;
}

export function listUsers(params: UserQuery) {
  return request.get("/system/user/list", { params }) as Promise<AjaxResult<PageData<SysUser>>>;
}

export function getUser(userId: number) {
  return request.get(`/system/user/${userId}`) as Promise<AjaxResult<SysUser>>;
}

export function addUser(data: SysUser) {
  return request.post("/system/user", data) as Promise<AjaxResult>;
}

export function updateUser(data: SysUser) {
  return request.put("/system/user", data) as Promise<AjaxResult>;
}

export function removeUser(userIds: number[]) {
  return request.delete(`/system/user/${userIds.join(",")}`) as Promise<AjaxResult>;
}

export function resetUserPwd(userId: number, password: string) {
  return request.put("/system/user/resetPwd", { userId, password }) as Promise<AjaxResult>;
}

export function changeUserStatus(userId: number, status: string) {
  return request.put("/system/user/changeStatus", { userId, status }) as Promise<AjaxResult>;
}

export function listDeptOptions() {
  return request.get("/system/user/deptOptions") as Promise<AjaxResult<SysDept[]>>;
}

export function listRoleOptions() {
  return request.get("/system/user/roleOptions") as Promise<AjaxResult<RoleOption[]>>;
}

export function getInitPassword() {
  return request.get("/system/user/initPassword") as Promise<AjaxResult<string>>;
}
