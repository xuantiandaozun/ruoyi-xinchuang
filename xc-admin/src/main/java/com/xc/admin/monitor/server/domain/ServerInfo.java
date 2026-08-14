package com.xc.admin.monitor.server.domain;

import java.util.ArrayList;
import java.util.List;

public class ServerInfo {

    private String osName;
    private String runEnv;
    private String startTime;
    private String runDuration;
    private int cpuCores;
    private String systemLoad;
    private String processCpu;
    private String processMemoryUsed;
    private String processMemoryMax;
    private String processMemoryPercent;
    private String machineMemoryUsed;
    private String machineMemoryTotal;
    private String machineMemoryPercent;
    private List<DiskInfo> disks = new ArrayList<>();

    public String getOsName() {
        return osName;
    }

    public void setOsName(String osName) {
        this.osName = osName;
    }

    public String getRunEnv() {
        return runEnv;
    }

    public void setRunEnv(String runEnv) {
        this.runEnv = runEnv;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getRunDuration() {
        return runDuration;
    }

    public void setRunDuration(String runDuration) {
        this.runDuration = runDuration;
    }

    public int getCpuCores() {
        return cpuCores;
    }

    public void setCpuCores(int cpuCores) {
        this.cpuCores = cpuCores;
    }

    public String getSystemLoad() {
        return systemLoad;
    }

    public void setSystemLoad(String systemLoad) {
        this.systemLoad = systemLoad;
    }

    public String getProcessCpu() {
        return processCpu;
    }

    public void setProcessCpu(String processCpu) {
        this.processCpu = processCpu;
    }

    public String getProcessMemoryUsed() {
        return processMemoryUsed;
    }

    public void setProcessMemoryUsed(String processMemoryUsed) {
        this.processMemoryUsed = processMemoryUsed;
    }

    public String getProcessMemoryMax() {
        return processMemoryMax;
    }

    public void setProcessMemoryMax(String processMemoryMax) {
        this.processMemoryMax = processMemoryMax;
    }

    public String getProcessMemoryPercent() {
        return processMemoryPercent;
    }

    public void setProcessMemoryPercent(String processMemoryPercent) {
        this.processMemoryPercent = processMemoryPercent;
    }

    public String getMachineMemoryUsed() {
        return machineMemoryUsed;
    }

    public void setMachineMemoryUsed(String machineMemoryUsed) {
        this.machineMemoryUsed = machineMemoryUsed;
    }

    public String getMachineMemoryTotal() {
        return machineMemoryTotal;
    }

    public void setMachineMemoryTotal(String machineMemoryTotal) {
        this.machineMemoryTotal = machineMemoryTotal;
    }

    public String getMachineMemoryPercent() {
        return machineMemoryPercent;
    }

    public void setMachineMemoryPercent(String machineMemoryPercent) {
        this.machineMemoryPercent = machineMemoryPercent;
    }

    public List<DiskInfo> getDisks() {
        return disks;
    }

    public void setDisks(List<DiskInfo> disks) {
        this.disks = disks == null ? new ArrayList<>() : disks;
    }
}
