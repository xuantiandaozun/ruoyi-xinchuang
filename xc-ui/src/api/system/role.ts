import request from "@/api/request";
import type { AjaxResult, PageData, PageQuery } from "@/api/types";
import type { SysMenu } from "@/api/system/menu";

export interface SysRole {
  roleId?: number;
  roleName?: string;
  roleKey?: string;
  roleSort?: number;
  status?: string;
  remark?: string;
  menuIds?: number[];
  createTime?: string;
}

export interface RoleQuery extends PageQuery {
  roleName?: string;
  status?: string;
}

export function listRoles(params: RoleQuery) {
  return request.get("/system/role/list", { params }) as Promise<AjaxResult<PageData<SysRole>>>;
}

export function listRoleMenuTree() {
  return request.get("/system/role/menuTree") as Promise<AjaxResult<SysMenu[]>>;
}

export function getRole(roleId: number) {
  return request.get(`/system/role/${roleId}`) as Promise<AjaxResult<SysRole>>;
}

export function addRole(data: SysRole) {
  return request.post("/system/role", data) as Promise<AjaxResult>;
}

export function updateRole(data: SysRole) {
  return request.put("/system/role", data) as Promise<AjaxResult>;
}

export function removeRole(roleIds: number[]) {
  return request.delete(`/system/role/${roleIds.join(",")}`) as Promise<AjaxResult>;
}

export function changeRoleStatus(roleId: number, status: string) {
  return request.put("/system/role/changeStatus", { roleId, status }) as Promise<AjaxResult>;
}
