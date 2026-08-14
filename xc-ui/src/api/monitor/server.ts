import request from "@/api/request";
import type { AjaxResult } from "@/api/types";

export interface DiskInfo {
  name?: string;
  total?: string;
  used?: string;
  free?: string;
  percent?: string;
}

export interface ServerInfo {
  osName?: string;
  runEnv?: string;
  startTime?: string;
  runDuration?: string;
  cpuCores?: number;
  systemLoad?: string;
  processCpu?: string;
  processMemoryUsed?: string;
  processMemoryMax?: string;
  processMemoryPercent?: string;
  machineMemoryUsed?: string;
  machineMemoryTotal?: string;
  machineMemoryPercent?: string;
  disks?: DiskInfo[];
}

export function getServerInfo() {
  return request.get("/monitor/server") as Promise<AjaxResult<ServerInfo>>;
}
