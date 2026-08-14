<template>
  <el-card class="page-card" shadow="never" v-loading="loading">
    <div class="page-toolbar">
      <p class="hint">本机与当前服务的占用情况。</p>
      <div class="page-toolbar__actions">
        <el-button icon="Refresh" @click="load">刷新</el-button>
      </div>
    </div>
    <el-descriptions v-if="info" :column="2" border>
      <el-descriptions-item label="系统">{{ info.osName || "—" }}</el-descriptions-item>
      <el-descriptions-item label="运行环境">{{ info.runEnv || "—" }}</el-descriptions-item>
      <el-descriptions-item label="启动时间">{{ info.startTime || "—" }}</el-descriptions-item>
      <el-descriptions-item label="已运行">{{ info.runDuration || "—" }}</el-descriptions-item>
      <el-descriptions-item label="处理器">{{ cpuText }}</el-descriptions-item>
      <el-descriptions-item label="本进程占用">{{ info.processCpu || "—" }}</el-descriptions-item>
      <el-descriptions-item label="本进程内存">{{ processMemory }}</el-descriptions-item>
      <el-descriptions-item label="本机内存">{{ machineMemory }}</el-descriptions-item>
    </el-descriptions>
    <h3 class="section-title">磁盘</h3>
    <el-table :data="info?.disks || []" border empty-text="没有可读取的磁盘。">
      <el-table-column prop="name" label="位置" min-width="160" />
      <el-table-column prop="total" label="总量" width="120" />
      <el-table-column prop="used" label="已用" width="120" />
      <el-table-column prop="free" label="可用" width="120" />
      <el-table-column prop="percent" label="占用" width="100" />
    </el-table>
  </el-card>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { getServerInfo, type ServerInfo } from "@/api/monitor/server";

const loading = ref(false);
const info = ref<ServerInfo>();

const cpuText = computed(() => {
  if (!info.value) {
    return "—";
  }
  const cores = info.value.cpuCores ? `${info.value.cpuCores} 核` : "";
  const load = info.value.systemLoad && info.value.systemLoad !== "—" ? `负载 ${info.value.systemLoad}` : "";
  return [cores, load].filter(Boolean).join("，") || "—";
});

const processMemory = computed(() => {
  if (!info.value) {
    return "—";
  }
  const used = info.value.processMemoryUsed || "—";
  const max = info.value.processMemoryMax || "—";
  const percent = info.value.processMemoryPercent ? `（${info.value.processMemoryPercent}）` : "";
  return `${used} / ${max}${percent}`;
});

const machineMemory = computed(() => {
  if (!info.value) {
    return "—";
  }
  const used = info.value.machineMemoryUsed || "—";
  const total = info.value.machineMemoryTotal || "—";
  const percent = info.value.machineMemoryPercent && info.value.machineMemoryPercent !== "—"
    ? `（${info.value.machineMemoryPercent}）`
    : "";
  return `${used} / ${total}${percent}`;
});

async function load() {
  loading.value = true;
  try {
    const res = await getServerInfo();
    info.value = res.data;
  } finally {
    loading.value = false;
  }
}

onMounted(load);
</script>

<style scoped>
.hint {
  margin: 0;
  color: var(--xc-muted);
}

.section-title {
  margin: 20px 0 12px;
  font-size: 15px;
  font-weight: 600;
}
</style>
