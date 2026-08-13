<template>
  <PendingTablePage
    title="字典"
    search-label="字典名称"
    :columns="['字典名称', '字典类型', '状态']"
    note="维护下拉选项等相对固定的业务取值。"
  />
</template>

<script setup lang="ts">
import PendingTablePage from "@/components/PendingTablePage.vue";
</script>
