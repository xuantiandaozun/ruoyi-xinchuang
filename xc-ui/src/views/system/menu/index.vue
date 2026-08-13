<template>
  <PendingTablePage
    title="菜单"
    search-label="菜单名称"
    :columns="['菜单名称', '类型', '排序', '可见']"
    note="调整侧栏入口和按钮权限，不要把技术模块名直接暴露给操作员。"
  />
</template>

<script setup lang="ts">
import PendingTablePage from "@/components/PendingTablePage.vue";
</script>
