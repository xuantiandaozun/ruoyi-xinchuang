<template>
  <PendingTablePage
    title="定时任务"
    search-label="任务名称"
    :columns="['任务名称', '状态', '上次执行']"
    note="查看和启停定时任务，不在此展示 Quartz 表名。"
  />
</template>

<script setup lang="ts">
import PendingTablePage from "@/components/PendingTablePage.vue";
</script>
