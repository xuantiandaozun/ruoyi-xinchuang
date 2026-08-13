<template>
  <PendingTablePage
    title="日志"
    search-label="操作人员"
    :columns="['操作人员', '操作', '状态', '时间']"
    note="查看谁做了哪些管理操作。"
  />
</template>

<script setup lang="ts">
import PendingTablePage from "@/components/PendingTablePage.vue";
</script>
