import request from "@/api/request";
import type { AjaxResult, PageData, PageQuery } from "@/api/types";

export interface SysDictType {
  dictId?: number;
  dictName?: string;
  dictType?: string;
  status?: string;
  remark?: string;
  createTime?: string;
}

export interface SysDictData {
  dictCode?: number;
  dictSort?: number;
  dictLabel?: string;
  dictValue?: string;
  dictType?: string;
  listClass?: string;
  isDefault?: string;
  status?: string;
  remark?: string;
}

export interface DictTypeQuery extends PageQuery {
  dictName?: string;
  dictType?: string;
  status?: string;
}

export interface DictDataQuery extends PageQuery {
  dictType?: string;
  dictLabel?: string;
  status?: string;
}

export function listDictTypes(params: DictTypeQuery) {
  return request.get("/system/dict/type/list", { params }) as Promise<AjaxResult<PageData<SysDictType>>>;
}

export function addDictType(data: SysDictType) {
  return request.post("/system/dict/type", data) as Promise<AjaxResult>;
}

export function updateDictType(data: SysDictType) {
  return request.put("/system/dict/type", data) as Promise<AjaxResult>;
}

export function removeDictType(dictIds: number[]) {
  return request.delete(`/system/dict/type/${dictIds.join(",")}`) as Promise<AjaxResult>;
}

export function listDictData(params: DictDataQuery) {
  return request.get("/system/dict/data/list", { params }) as Promise<AjaxResult<PageData<SysDictData>>>;
}

export function listDictByType(dictType: string) {
  return request.get(`/system/dict/data/type/${dictType}`) as Promise<AjaxResult<SysDictData[]>>;
}

export function addDictData(data: SysDictData) {
  return request.post("/system/dict/data", data) as Promise<AjaxResult>;
}

export function updateDictData(data: SysDictData) {
  return request.put("/system/dict/data", data) as Promise<AjaxResult>;
}

export function removeDictData(dictCodes: number[]) {
  return request.delete(`/system/dict/data/${dictCodes.join(",")}`) as Promise<AjaxResult>;
}
