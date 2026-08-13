<template>
  <PendingTablePage
    title="角色"
    search-label="角色名称"
    :columns="['角色名称', '权限字符', '状态']"
    note="为角色分配菜单和数据范围。"
  />
</template>

<script setup lang="ts">
import PendingTablePage from "@/components/PendingTablePage.vue";
</script>
