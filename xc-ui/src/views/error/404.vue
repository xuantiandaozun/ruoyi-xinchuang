<template>
  <el-result icon="warning" title="页面不存在" sub-title="请从工作台重新进入">
    <template #extra>
      <el-button type="primary" icon="HomeFilled" @click="$router.push('/workbench')">返回工作台</el-button>
    </template>
  </el-result>
</template>
