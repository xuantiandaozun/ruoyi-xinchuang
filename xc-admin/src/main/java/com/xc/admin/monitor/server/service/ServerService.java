package com.xc.admin.monitor.server.service;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.RuntimeMXBean;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;

import com.xc.admin.monitor.server.domain.DiskInfo;
import com.xc.admin.monitor.server.domain.ServerInfo;

@Service
public class ServerService {

    public ServerInfo current() {
        ServerInfo info = new ServerInfo();
        OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();
        RuntimeMXBean runtime = ManagementFactory.getRuntimeMXBean();
        MemoryMXBean memory = ManagementFactory.getMemoryMXBean();

        info.setOsName(os.getName() + " " + os.getArch());
        info.setRunEnv("Java " + System.getProperty("java.version", ""));
        info.setStartTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(runtime.getStartTime())));
        info.setRunDuration(durationText(runtime.getUptime()));
        info.setCpuCores(os.getAvailableProcessors());
        info.setSystemLoad(loadText(os.getSystemLoadAverage()));
        fillSunOs(os, info);

        MemoryUsage heap = memory.getHeapMemoryUsage();
        long used = heap.getUsed();
        long max = heap.getMax() > 0 ? heap.getMax() : heap.getCommitted();
        info.setProcessMemoryUsed(bytesText(used));
        info.setProcessMemoryMax(bytesText(max));
        info.setProcessMemoryPercent(percentText(used, max));
        info.setDisks(disks());
        return info;
    }

    private void fillSunOs(OperatingSystemMXBean os, ServerInfo info) {
        if (!(os instanceof com.sun.management.OperatingSystemMXBean)) {
            info.setProcessCpu("—");
            info.setMachineMemoryUsed("—");
            info.setMachineMemoryTotal("—");
            info.setMachineMemoryPercent("—");
            return;
        }
        com.sun.management.OperatingSystemMXBean sunOs = (com.sun.management.OperatingSystemMXBean) os;
        double cpu = sunOs.getProcessCpuLoad();
        info.setProcessCpu(cpu < 0 ? "—" : percentText(cpu));
        if ("—".equals(info.getSystemLoad())) {
            double systemCpu = sunOs.getSystemCpuLoad();
            info.setSystemLoad(systemCpu < 0 ? "—" : percentText(systemCpu));
        }
        long total = sunOs.getTotalPhysicalMemorySize();
        long free = sunOs.getFreePhysicalMemorySize();
        long used = total > free ? total - free : 0;
        if (total <= 0) {
            info.setMachineMemoryUsed("—");
            info.setMachineMemoryTotal("—");
            info.setMachineMemoryPercent("—");
            return;
        }
        info.setMachineMemoryUsed(bytesText(used));
        info.setMachineMemoryTotal(bytesText(total));
        info.setMachineMemoryPercent(percentText(used, total));
    }

    private List<DiskInfo> disks() {
        List<DiskInfo> rows = new ArrayList<>();
        File[] roots = File.listRoots();
        if (roots == null) {
            return rows;
        }
        for (File root : roots) {
            long total = root.getTotalSpace();
            if (total <= 0) {
                continue;
            }
            long free = root.getUsableSpace();
            long used = total > free ? total - free : 0;
            DiskInfo disk = new DiskInfo();
            String name = root.getAbsolutePath();
            disk.setName(name == null || name.isBlank() ? "磁盘" : name);
            disk.setTotal(bytesText(total));
            disk.setUsed(bytesText(used));
            disk.setFree(bytesText(free));
            disk.setPercent(percentText(used, total));
            rows.add(disk);
        }
        return rows;
    }

    private static String durationText(long millis) {
        long seconds = TimeUnit.MILLISECONDS.toSeconds(millis);
        long days = seconds / 86400;
        long hours = (seconds % 86400) / 3600;
        long minutes = (seconds % 3600) / 60;
        if (days > 0) {
            return days + "天" + hours + "小时";
        }
        if (hours > 0) {
            return hours + "小时" + minutes + "分钟";
        }
        if (minutes > 0) {
            return minutes + "分钟";
        }
        return seconds + "秒";
    }

    private static String loadText(double load) {
        if (load < 0) {
            return "—";
        }
        return String.format("%.2f", load);
    }

    private static String percentText(double ratio) {
        return String.format("%.1f%%", ratio * 100);
    }

    private static String percentText(long used, long total) {
        if (total <= 0) {
            return "—";
        }
        return String.format("%.1f%%", used * 100.0 / total);
    }

    private static String bytesText(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        double kb = bytes / 1024.0;
        if (kb < 1024) {
            return String.format("%.1f KB", kb);
        }
        double mb = kb / 1024.0;
        if (mb < 1024) {
            return String.format("%.1f MB", mb);
        }
        return String.format("%.2f GB", mb / 1024.0);
    }
}
