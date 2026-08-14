<template>
  <el-card class="page-card" shadow="never">
    <h2 class="welcome-title">从这里开始日常管理</h2>
    <p class="intro">维护用户和部门、分配角色、调整菜单与参数，也可查看在线会话与服务占用。点下方卡片进入对应工作。</p>
    <el-row :gutter="16">
      <el-col v-for="item in cards" :key="item.path" :span="8">
        <el-card shadow="hover" class="entry" @click="go(item.path)">
          <div class="entry-icon">
            <AppIcon :name="item.icon" :size="22" />
          </div>
          <div>
            <strong>{{ item.title }}</strong>
            <p>{{ item.desc }}</p>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </el-card>
</template>

<script setup lang="ts">
import { useRouter } from "vue-router";
import AppIcon from "@/components/AppIcon.vue";

const router = useRouter();
const cards = [
  { path: "/system/user", title: "用户", desc: "查看和配置可登录的人员", icon: "User" },
  { path: "/system/dept", title: "部门", desc: "维护组织层级，用户归入部门", icon: "OfficeBuilding" },
  { path: "/system/role", title: "角色", desc: "分配菜单权限", icon: "UserFilled" },
  { path: "/system/menu", title: "菜单", desc: "调整侧栏与按钮", icon: "Grid" },
  { path: "/system/dict", title: "字典", desc: "维护下拉等固定取值", icon: "Collection" },
  { path: "/system/config", title: "参数", desc: "现场约定值，改值不必发版", icon: "SetUp" },
  { path: "/system/log", title: "日志", desc: "查看操作和登录记录", icon: "Document" },
  { path: "/monitor/online", title: "监控", desc: "查看在线会话、服务与缓存", icon: "Monitor" }
];

function go(path: string) {
  router.push(path);
}
</script>

<style scoped>
.welcome-title {
  margin: 0 0 8px;
  font-size: 18px;
  font-weight: 600;
}

.intro {
  margin: 0 0 8px;
  color: #5a6878;
}

.entry {
  margin-top: 12px;
  cursor: pointer;
  border: 1px solid #e2e8ef;
  transition: border-color var(--xc-motion-fast) var(--xc-motion-ease),
    transform var(--xc-motion-fast) var(--xc-motion-ease),
    box-shadow var(--xc-motion-fast) var(--xc-motion-ease);
}

.entry:hover {
  border-color: #b8cddc;
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(12, 26, 43, 0.06);
}

.entry :deep(.el-card__body) {
  display: flex;
  align-items: flex-start;
}

.entry-icon {
  width: 40px;
  height: 40px;
  margin-right: 12px;
  border-radius: 8px;
  background: #e8eef4;
  color: #1e5f8a;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.entry p {
  margin: 6px 0 0;
  color: #5a6878;
  font-size: 13px;
}
</style>
