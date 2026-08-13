<template>
  <el-popover v-model:visible="visible" placement="bottom-start" :width="380" trigger="click">
    <template #reference>
      <el-input :model-value="modelValue" readonly placeholder="选择图标" clearable @clear="clear">
        <template #prefix>
          <AppIcon :name="modelValue" />
        </template>
      </el-input>
    </template>
    <el-input v-model="keyword" placeholder="搜索图标名称" clearable />
    <div class="icon-grid">
      <button type="button" class="icon-cell" title="不使用图标" @click="pick('')">无</button>
      <button
        v-for="name in visibleNames"
        :key="name"
        type="button"
        class="icon-cell"
        :class="{ active: resolveIconName(modelValue) === name }"
        :title="name"
        @click="pick(name)"
      >
        <AppIcon :name="name" :size="18" />
      </button>
    </div>
  </el-popover>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { allIconNames, commonIconNames, resolveIconName } from "@/utils/icons";
import AppIcon from "@/components/AppIcon.vue";

defineProps<{ modelValue?: string }>();
const emit = defineEmits<{ "update:modelValue": [value: string] }>();

const visible = ref(false);
const keyword = ref("");

const visibleNames = computed(() => {
  const q = keyword.value.trim().toLowerCase();
  if (!q) {
    return commonIconNames;
  }
  return allIconNames.filter((name) => name.toLowerCase().includes(q)).slice(0, 80);
});

function pick(name: string) {
  emit("update:modelValue", name);
  visible.value = false;
}

function clear() {
  emit("update:modelValue", "");
}
</script>

<style scoped>
.icon-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 6px;
  max-height: 220px;
  overflow: auto;
  margin-top: 8px;
}

.icon-cell {
  height: 36px;
  border: 1px solid #e7e9ee;
  border-radius: 4px;
  background: #fff;
  color: #3d4450;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  transition: border-color var(--xc-motion-fast) var(--xc-motion-ease),
    color var(--xc-motion-fast) var(--xc-motion-ease),
    background-color var(--xc-motion-fast) var(--xc-motion-ease);
}

.icon-cell:hover,
.icon-cell.active {
  border-color: var(--el-color-primary);
  color: var(--el-color-primary);
  background: var(--el-color-primary-light-9);
}
</style>
