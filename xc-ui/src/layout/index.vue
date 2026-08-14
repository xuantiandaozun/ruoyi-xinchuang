<template>
  <div class="layout" :class="{ collapsed: appStore.sidebarCollapsed }">
    <aside class="layout-sidebar">
      <div class="brand">
        <BrandMark :size="28" />
        <span class="brand-title">{{ settings.title }}</span>
      </div>
      <el-menu
        :default-active="active"
        :collapse="menuCollapse"
        background-color="transparent"
        text-color="#9aafc2"
        active-text-color="#ffffff"
        router
      >
        <template v-for="item in menus" :key="item.path">
          <el-sub-menu v-if="item.children?.length" :index="item.path">
            <template #title>
              <AppIcon :name="item.icon" fallback="Menu" :size="18" />
              <span>{{ item.title }}</span>
            </template>
            <el-menu-item v-for="child in item.children" :key="child.path" :index="child.path">
              <span>{{ child.title }}</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="item.path">
            <AppIcon :name="item.icon" fallback="Odometer" :size="18" />
            <span>{{ item.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </aside>
    <div class="layout-main">
      <header class="layout-navbar">
        <el-tooltip :content="appStore.sidebarCollapsed ? '展开菜单' : '收起菜单'" placement="bottom">
          <el-button text :icon="appStore.sidebarCollapsed ? 'Expand' : 'Fold'" @click="appStore.toggleSidebar" />
        </el-tooltip>
        <span class="crumb">{{ currentTitle }}</span>
        <div class="spacer" />
        <el-dropdown trigger="click" @command="onUserCommand">
          <span class="user-entry">
            <AppIcon name="Avatar" :size="18" />
            <span class="user">{{ userStore.nickName || userStore.userName || "管理员" }}</span>
            <AppIcon name="ArrowDown" :size="12" />
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </header>
      <main class="layout-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { settings } from "@/settings";
import { useAppStore } from "@/stores/app";
import { useUserStore } from "@/stores/user";
import AppIcon from "@/components/AppIcon.vue";
import BrandMark from "@/components/BrandMark.vue";

const route = useRoute();
const router = useRouter();
const appStore = useAppStore();
const userStore = useUserStore();
const menus = computed(() => userStore.menus);
const menuCollapse = ref(appStore.sidebarCollapsed);
let expandTimer: ReturnType<typeof setTimeout> | undefined;

watch(
  () => appStore.sidebarCollapsed,
  (collapsed) => {
    if (expandTimer !== undefined) {
      clearTimeout(expandTimer);
      expandTimer = undefined;
    }
    if (collapsed) {
      menuCollapse.value = true;
      return;
    }
    expandTimer = setTimeout(() => {
      if (!appStore.sidebarCollapsed) {
        menuCollapse.value = false;
      }
    }, 180);
  }
);

onBeforeUnmount(() => {
  if (expandTimer !== undefined) {
    clearTimeout(expandTimer);
  }
});

const active = computed(() => route.path);
const currentTitle = computed(() => (route.meta.title as string) || settings.title);

function onUserCommand(command: string) {
  if (command === "profile") {
    router.push("/profile");
    return;
  }
  if (command === "logout") {
    userStore.logout().then(() => {
      router.push("/login");
    });
  }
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
  overflow-x: hidden;
  overflow-y: auto;
  flex-shrink: 0;
  transition: width $motion-layout $motion-ease;
}

.collapsed .layout-sidebar {
  width: 64px;
}

.brand {
  height: $navbar-height;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #fff;
  font-size: 16px;
  letter-spacing: 1px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  overflow: hidden;
}

.brand-title {
  overflow: hidden;
  white-space: nowrap;
  opacity: 1;
  max-width: 140px;
  transition: opacity $motion-base $motion-ease, max-width $motion-layout $motion-ease;
}

.collapsed .brand-title {
  opacity: 0;
  max-width: 0;
}

.layout-sidebar :deep(.el-menu) {
  border-right: none;
  background: transparent;
  width: 100%;
  transition: width $motion-layout $motion-ease;
}

.layout-sidebar :deep(.el-menu-item),
.layout-sidebar :deep(.el-sub-menu__title) {
  height: 44px;
  line-height: 44px;
  transition: background-color $motion-fast $motion-ease;
}

.layout-sidebar :deep(.el-menu-item.is-active) {
  background: $ink-soft !important;
}

.layout-sidebar :deep(.el-menu-item.is-active)::before {
  content: "";
  position: absolute;
  left: 0;
  top: 10px;
  bottom: 10px;
  width: 3px;
  background: $primary;
}

.layout-sidebar :deep(.el-menu-item) {
  position: relative;
}

.layout-sidebar :deep(.el-icon) {
  width: 18px;
  margin-right: 8px;
  font-size: 18px;
  color: inherit;
  transition: margin-right $motion-layout $motion-ease;
}

.collapsed .layout-sidebar :deep(.el-menu--collapse .el-icon) {
  margin-right: 0;
}

.layout-main {
  flex: 1;
  min-width: 0;
  min-height: 0;
  display: flex;
  flex-direction: column;
}

.layout-navbar {
  height: $navbar-height;
  background: #fff;
  display: flex;
  align-items: center;
  padding: 0 16px;
  border-bottom: 1px solid $line;
  color: $muted;
}

.crumb {
  margin-left: 4px;
  font-weight: 600;
  color: $text;
}

.spacer {
  flex: 1;
}

.user-entry {
  display: inline-flex;
  align-items: center;
  cursor: pointer;
  color: $muted;
  outline: none;
  transition: color $motion-fast $motion-ease;
}

.user-entry:hover {
  color: $text;
}

.layout-navbar :deep(.el-dropdown) {
  display: flex;
  align-items: center;
}

.user {
  margin: 0 6px 0 6px;
  color: $muted;
}

.layout-content {
  flex: 1;
  min-height: 0;
  overflow: hidden;
  padding: 16px;
  display: flex;
  flex-direction: column;
}

.layout-content > * {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

.layout-content > .el-result {
  flex: 0 0 auto;
  height: auto;
  margin: auto;
  overflow: visible;
}
</style>
