<template>
  <router-view />
</template>

<script setup lang="ts">
import { settings } from "@/settings";

document.title = settings.title;
</script>
