<template>
  <div class="hello-container">
    <p class="greeting-text">{{ greeting }}</p>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/api'

// 后端标准响应体的 TypeScript 类型定义
interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

interface HelloData {
  message: string
}

const greeting = ref('正在加载...')

onMounted(async () => {
  try {
    const response = await request.get<ApiResponse<HelloData>>('/api/hello')
    const msg = response.data.data.message
    greeting.value = msg
    ElMessage.success(msg)
  } catch {
    greeting.value = '请求失败，请确保后端服务已启动'
    ElMessage.error('无法连接到后端服务')
  }
})
</script>

<style scoped>
.hello-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  width: 100vw;
}

.greeting-text {
  font-size: 2rem;
  font-weight: bold;
  color: #409eff;
}
</style>