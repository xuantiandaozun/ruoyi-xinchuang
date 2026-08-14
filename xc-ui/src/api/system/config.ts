import request from "@/api/request";
import type { AjaxResult, PageData, PageQuery } from "@/api/types";

export interface SysConfig {
  configId?: number;
  configName?: string;
  configKey?: string;
  configValue?: string;
  configType?: string;
  remark?: string;
  secret?: boolean;
  createTime?: string;
}

export interface ConfigQuery extends PageQuery {
  configName?: string;
  configKey?: string;
  configType?: string;
}

export function listConfigs(params: ConfigQuery) {
  return request.get("/system/config/list", { params }) as Promise<AjaxResult<PageData<SysConfig>>>;
}

export function getConfig(configId: number) {
  return request.get(`/system/config/${configId}`) as Promise<AjaxResult<SysConfig>>;
}

export function getConfigValue(configKey: string) {
  return request.get("/system/config/value", { params: { configKey } }) as Promise<AjaxResult<string>>;
}

export function addConfig(data: SysConfig) {
  return request.post("/system/config", data) as Promise<AjaxResult>;
}

export function updateConfig(data: SysConfig) {
  return request.put("/system/config", data) as Promise<AjaxResult>;
}

export function removeConfig(configIds: number[]) {
  return request.delete(`/system/config/${configIds.join(",")}`) as Promise<AjaxResult>;
}
