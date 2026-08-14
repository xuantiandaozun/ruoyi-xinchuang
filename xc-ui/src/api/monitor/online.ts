import request from "@/api/request";
import type { AjaxResult, PageData, PageQuery } from "@/api/types";

export interface OnlineUser {
  tokenId: string;
  userName?: string;
  nickName?: string;
  loginIp?: string;
  client?: string;
  loginTime?: string;
  remainingText?: string;
  current?: boolean;
}

export interface OnlineUserQuery extends PageQuery {
  userName?: string;
}

export function listOnlineUsers(params: OnlineUserQuery) {
  return request.get("/monitor/online/list", { params }) as Promise<AjaxResult<PageData<OnlineUser>>>;
}

export function forceLogout(tokenId: string) {
  return request.delete(`/monitor/online/${encodeURIComponent(tokenId)}`) as Promise<AjaxResult>;
}
