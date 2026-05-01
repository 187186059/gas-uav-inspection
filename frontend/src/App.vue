<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script setup>
import { onMounted } from 'vue'

onMounted(() => {
  // 应用启动时的初始化逻辑
})
</script>

<style>
#app {
  width: 100%;
  height: 100%;
}
</style>