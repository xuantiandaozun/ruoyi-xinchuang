import request from "@/api/request";
import type { AjaxResult, PageData, PageQuery } from "@/api/types";

export interface SysOperLog {
  operId?: number;
  title?: string;
  businessType?: number;
  requestMethod?: string;
  operName?: string;
  operUrl?: string;
  operIp?: string;
  status?: number;
  errorMsg?: string;
  operTime?: string;
  costTime?: number;
}

export interface SysLoginLog {
  infoId?: number;
  userName?: string;
  ipaddr?: string;
  status?: string;
  msg?: string;
  loginTime?: string;
}

export interface OperLogQuery extends PageQuery {
  operName?: string;
  title?: string;
  status?: string;
}

export interface LoginLogQuery extends PageQuery {
  userName?: string;
  status?: string;
}

export function listOperLogs(params: OperLogQuery) {
  return request.get("/system/log/oper/list", { params }) as Promise<AjaxResult<PageData<SysOperLog>>>;
}

export function removeOperLogs(operIds: number[]) {
  return request.delete(`/system/log/oper/${operIds.join(",")}`) as Promise<AjaxResult>;
}

export function cleanOperLogs() {
  return request.delete("/system/log/oper/clean") as Promise<AjaxResult>;
}

export function listLoginLogs(params: LoginLogQuery) {
  return request.get("/system/log/login/list", { params }) as Promise<AjaxResult<PageData<SysLoginLog>>>;
}

export function removeLoginLogs(infoIds: number[]) {
  return request.delete(`/system/log/login/${infoIds.join(",")}`) as Promise<AjaxResult>;
}

export function cleanLoginLogs() {
  return request.delete("/system/log/login/clean") as Promise<AjaxResult>;
}
