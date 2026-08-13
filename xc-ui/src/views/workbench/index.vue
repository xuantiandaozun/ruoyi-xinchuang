<template>
  <el-card class="page-card" shadow="never">
    <template #header>工作台</template>
    <p>从这里进入日常管理工作：维护用户、分配角色、调整菜单。</p>
    <el-row :gutter="16">
      <el-col v-for="item in cards" :key="item.path" :span="8">
        <el-card shadow="hover" class="entry" @click="go(item.path)">
          <strong>{{ item.title }}</strong>
          <p>{{ item.desc }}</p>
        </el-card>
      </el-col>
    </el-row>
  </el-card>
</template>

<script setup lang="ts">
import { useRouter } from "vue-router";

const router = useRouter();
const cards = [
  { path: "/system/user", title: "用户", desc: "查看和配置可登录的人员" },
  { path: "/system/role", title: "角色", desc: "分配菜单和数据范围" },
  { path: "/system/menu", title: "菜单", desc: "调整侧栏与按钮权限" }
];

function go(path: string) {
  router.push(path);
}
</script>

<style scoped>
.entry {
  margin-top: 12px;
  cursor: pointer;
}

.entry p {
  margin: 8px 0 0;
  color: #5c6370;
  font-size: 13px;
}
</style>
