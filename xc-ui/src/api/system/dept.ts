import request from "@/api/request";
import type { AjaxResult } from "@/api/types";

export interface SysDept {
  deptId?: number;
  parentId?: number;
  deptName?: string;
  orderNum?: number;
  leader?: string;
  phone?: string;
  email?: string;
  status?: string;
  createTime?: string;
  children?: SysDept[];
}

export function listDepts(params?: { deptName?: string; status?: string }) {
  return request.get("/system/dept/list", { params }) as Promise<AjaxResult<SysDept[]>>;
}

export function getDept(deptId: number) {
  return request.get(`/system/dept/${deptId}`) as Promise<AjaxResult<SysDept>>;
}

export function addDept(data: SysDept) {
  return request.post("/system/dept", data) as Promise<AjaxResult>;
}

export function updateDept(data: SysDept) {
  return request.put("/system/dept", data) as Promise<AjaxResult>;
}

export function removeDept(deptId: number) {
  return request.delete(`/system/dept/${deptId}`) as Promise<AjaxResult>;
}
