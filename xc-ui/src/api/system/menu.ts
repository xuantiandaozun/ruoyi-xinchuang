import request from "@/api/request";
import type { AjaxResult } from "@/api/types";

export interface SysMenu {
  menuId?: number;
  menuName?: string;
  parentId?: number;
  orderNum?: number;
  routePath?: string;
  component?: string;
  menuType?: string;
  visible?: string;
  status?: string;
  perms?: string;
  icon?: string;
  remark?: string;
  children?: SysMenu[];
}

export function listMenus(params?: { menuName?: string; status?: string }) {
  return request.get("/system/menu/list", { params }) as Promise<AjaxResult<SysMenu[]>>;
}

export function listRouters() {
  return request.get("/system/menu/routers") as Promise<AjaxResult<SysMenu[]>>;
}

export function getMenu(menuId: number) {
  return request.get(`/system/menu/${menuId}`) as Promise<AjaxResult<SysMenu>>;
}

export function addMenu(data: SysMenu) {
  return request.post("/system/menu", data) as Promise<AjaxResult>;
}

export function updateMenu(data: SysMenu) {
  return request.put("/system/menu", data) as Promise<AjaxResult>;
}

export function removeMenu(menuId: number) {
  return request.delete(`/system/menu/${menuId}`) as Promise<AjaxResult>;
}
