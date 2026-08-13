<template>
  <el-icon v-if="comp" :size="size">
    <component :is="comp" />
  </el-icon>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { resolveIcon } from "@/utils/icons";

const props = withDefaults(
  defineProps<{
    name?: string;
    fallback?: string;
    size?: number;
  }>(),
  { fallback: "", size: 16 }
);

const comp = computed(() => resolveIcon(props.name, props.fallback));
</script>
