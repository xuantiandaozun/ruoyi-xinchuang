import request from "@/api/request";
import type { AjaxResult, PageData, PageQuery } from "@/api/types";

export interface CacheInfo {
  enabled?: boolean;
  status?: string;
  address?: string;
  usedMemory?: string;
  connections?: string;
  hits?: string;
  misses?: string;
  hitRate?: string;
  message?: string;
}

export interface CacheKey {
  cacheKey: string;
  remainingText?: string;
}

export interface CacheValue {
  cacheKey?: string;
  remainingText?: string;
  cacheValue?: string;
}

export interface CacheKeyQuery extends PageQuery {
  cacheKey?: string;
}

export function getCacheInfo() {
  return request.get("/monitor/cache") as Promise<AjaxResult<CacheInfo>>;
}

export function listCacheKeys(params: CacheKeyQuery) {
  return request.get("/monitor/cache/keys", { params }) as Promise<AjaxResult<PageData<CacheKey>>>;
}

export function getCacheValue(cacheKey: string) {
  return request.get("/monitor/cache/value", { params: { cacheKey } }) as Promise<AjaxResult<CacheValue>>;
}

export function removeCacheKey(cacheKey: string) {
  return request.delete("/monitor/cache/key", { params: { cacheKey } }) as Promise<AjaxResult>;
}

export function clearOwnedCache() {
  return request.delete("/monitor/cache/prefix") as Promise<AjaxResult>;
}
