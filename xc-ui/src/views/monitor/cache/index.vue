<template>
  <el-card class="page-card" shadow="never" v-loading="loading">
    <div class="page-toolbar">
      <p class="hint">查看当前缓存是否接通、占用和命中情况。</p>
      <div class="page-toolbar__actions">
        <el-button icon="Refresh" @click="load">刷新</el-button>
      </div>
    </div>
    <el-alert
      v-if="info && !info.enabled"
      :title="info.message || '当前未使用外部缓存。'"
      type="info"
      :closable="false"
      show-icon
    />
    <el-descriptions v-else-if="info" :column="2" border>
      <el-descriptions-item label="状态">{{ info.status || "—" }}</el-descriptions-item>
      <el-descriptions-item label="地址">{{ info.address || "—" }}</el-descriptions-item>
      <el-descriptions-item label="已用内存">{{ info.usedMemory || "—" }}</el-descriptions-item>
      <el-descriptions-item label="连接数">{{ info.connections || "—" }}</el-descriptions-item>
      <el-descriptions-item label="命中次数">{{ info.hits || "—" }}</el-descriptions-item>
      <el-descriptions-item label="未命中">{{ info.misses || "—" }}</el-descriptions-item>
      <el-descriptions-item label="命中率" :span="2">{{ info.hitRate || "—" }}</el-descriptions-item>
    </el-descriptions>
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { getCacheInfo, type CacheInfo } from "@/api/monitor/cache";

const loading = ref(false);
const info = ref<CacheInfo>();

async function load() {
  loading.value = true;
  try {
    const res = await getCacheInfo();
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
</style>
