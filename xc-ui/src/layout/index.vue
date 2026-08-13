<template>
  <div class="layout" :class="{ collapsed: appStore.sidebarCollapsed }">
    <aside class="layout-sidebar">
      <div class="brand">{{ settings.title }}</div>
      <el-menu
        :default-active="active"
        :collapse="appStore.sidebarCollapsed"
        background-color="#1c2430"
        text-color="#c5ccd6"
        active-text-color="#ffffff"
        router
      >
        <template v-for="item in sideMenus" :key="item.path">
          <el-sub-menu v-if="item.children?.length" :index="item.path">
            <template #title>{{ item.title }}</template>
            <el-menu-item v-for="child in item.children" :key="child.path" :index="child.path">
              {{ child.title }}
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="item.path">{{ item.title }}</el-menu-item>
        </template>
      </el-menu>
    </aside>
    <div class="layout-main">
      <header class="layout-navbar">
        <el-button text @click="appStore.toggleSidebar">
          {{ appStore.sidebarCollapsed ? "展开菜单" : "收起菜单" }}
        </el-button>
        <span class="crumb">{{ currentTitle }}</span>
        <div class="spacer" />
        <span class="user">{{ userStore.nickName || userStore.userName || "管理员" }}</span>
        <el-button text @click="onLogout">退出</el-button>
      </header>
      <main class="layout-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { settings } from "@/settings";
import { sideMenus } from "@/router/menus";
import { useAppStore } from "@/stores/app";
import { useUserStore } from "@/stores/user";

const route = useRoute();
const router = useRouter();
const appStore = useAppStore();
const userStore = useUserStore();

const active = computed(() => route.path);
const currentTitle = computed(() => (route.meta.title as string) || settings.title);

function onLogout() {
  userStore.logout().then(() => {
    router.push("/login");
  });
}
</script>

<style scoped lang="scss">
@use "@/assets/styles/variables.scss" as *;

.layout {
  display: flex;
  height: 100%;
}

.layout-sidebar {
  width: $sidebar-width;
  background: $bg-sidebar;
  overflow: auto;
  flex-shrink: 0;
}

.collapsed .layout-sidebar {
  width: 64px;
}

.brand {
  height: $navbar-height;
  line-height: $navbar-height;
  text-align: center;
  color: #fff;
  font-size: 16px;
  letter-spacing: 1px;
  border-bottom: 1px solid #2a3340;
}

.layout-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.layout-navbar {
  height: $navbar-height;
  background: #fff;
  display: flex;
  align-items: center;
  padding: 0 12px;
  box-shadow: 0 1px 0 #e7e9ee;
}

.crumb {
  margin-left: 8px;
  font-weight: 600;
}

.spacer {
  flex: 1;
}

.user {
  margin-right: 8px;
  color: #5c6370;
}

.layout-content {
  flex: 1;
  overflow: auto;
  padding: 16px;
}
</style>
