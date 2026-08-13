<template>
  <el-card class="page-card" shadow="never">
    <template #header>
      <div class="head">
        <span>{{ title }}</span>
        <el-button type="primary" disabled>新增</el-button>
      </div>
    </template>
    <el-form :inline="true" class="page-toolbar" @submit.prevent>
      <el-form-item :label="searchLabel">
        <el-input :model-value="keyword" disabled :placeholder="'按' + searchLabel + '查找'" />
      </el-form-item>
      <el-form-item>
        <el-button disabled>查询</el-button>
        <el-button disabled>重置</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="[]" border empty-text="接口尚未接通，列表将在后台用户权限完成后显示">
      <el-table-column v-for="col in columns" :key="col" :label="col" min-width="120" />
      <el-table-column label="操作" width="160" fixed="right" />
    </el-table>
    <p class="note">{{ note }}</p>
  </el-card>
</template>

<script setup lang="ts">
defineProps<{
  title: string;
  searchLabel: string;
  columns: string[];
  note: string;
  keyword?: string;
}>();
</script>

<style scoped>
.head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.note {
  margin: 16px 0 0;
  color: #8a93a0;
  font-size: 13px;
}
</style>
