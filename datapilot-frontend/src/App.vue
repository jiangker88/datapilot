<template>
  <router-view />
</template>

<script setup lang="ts">
// App.vue — 根组件，仅渲染路由视图
</script>

<style>
/* 全局全屏初始化 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html,
body,
#app {
  width: 100%;
  height: 100%;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', Arial, sans-serif;
}
</style>