<template>
  <PendingTablePage
    title="用户"
    search-label="账号"
    :columns="['账号', '名称', '部门', '状态']"
    note="在这里维护可登录人员，不展示数据库账号或驱动信息。"
  />
</template>

<script setup lang="ts">
import PendingTablePage from "@/components/PendingTablePage.vue";
</script>
