<template>
  <span class="brand-mark" :style="{ width: size + 'px', height: size + 'px' }">
    <img v-show="ok" class="img" src="/logo.png" alt="" @load="ok = true" @error="ok = false" />
    <svg v-show="!ok" class="fallback" viewBox="0 0 32 32" aria-hidden="true">
      <rect width="32" height="32" rx="7" fill="#1e5f8a" />
      <path
        d="M8 20.5 L16 11 L24 20.5"
        fill="none"
        stroke="#e8eef4"
        stroke-width="2"
        stroke-linejoin="round"
        stroke-linecap="round"
      />
      <rect x="13.5" y="18" width="5" height="6" rx="0.5" fill="#e8eef4" />
    </svg>
  </span>
</template>

<script setup lang="ts">
import { ref } from "vue";

withDefaults(defineProps<{ size?: number }>(), { size: 28 });

const ok = ref(false);
</script>

<style scoped>
.brand-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
  border-radius: 6px;
}

.img,
.fallback {
  width: 100%;
  height: 100%;
  display: block;
}

.img {
  object-fit: contain;
}
</style>
