<script setup>
import { ref, onMounted, computed } from 'vue'
import AppCard from '@/components/AppCard.vue'
import { getApps } from '@/data/getApps'

const list = ref([])
const loading = ref(false)
const error = ref('')
const sortBy = ref('default') // 排序方式

// 排序选项
const sortOptions = [
  { label: '默认排序', value: 'default' },
  { label: '按名称', value: 'name' },
  { label: '按下载量', value: 'downloads' },
  { label: '按评分', value: 'rating' },
  { label: '按评论数', value: 'reviews' }
]

// 计算排序后的列表
const sortedList = computed(() => {
  if (!list.value.length) return []
  
  const sorted = [...list.value]
  
  switch (sortBy.value) {
    case 'name':
      // 按名称升序排列（A-Z）
      return sorted.sort((a, b) => (a.name || '').localeCompare(b.name || ''))
    case 'downloads':
      // 按下载量降序排列（多的在前）
      return sorted.sort((a, b) => (b.downloads || 0) - (a.downloads || 0))
    case 'rating':
      // 按评分降序排列（高的在前）
      return sorted.sort((a, b) => (b.rating || 0) - (a.rating || 0))
    case 'reviews':
      // 按评论数降序排列（多的在前）
      return sorted.sort((a, b) => (b.reviews || 0) - (a.reviews || 0))
    default:
      // 默认排序（可能是原始顺序或按ID）
      return sorted
  }
})

onMounted(async () => {
  loading.value = true
  try {
    list.value = await getApps()
  } catch (e) {
    error.value = e?.message || '加载失败'
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <section class="min-h-dvh bg-slate-50 text-slate-800 antialiased">
    <div class="mx-auto max-w-screen-xl px-4 py-6 space-y-5">
      <header class="space-y-1">
        <h2 class="text-lg font-medium text-slate-900">智能体应用列表</h2>
        <p class="text-sm text-slate-500">轻量卡片栅格，移动优先，自适应多端。</p>
      </header>

      <!-- 排序控件 -->
      <div class="flex justify-end">
        <el-select 
          v-model="sortBy" 
          placeholder="选择排序方式"
          style="width: 150px"
          size="small"
        >
          <el-option
            v-for="option in sortOptions"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
      </div>

      <!-- 加载态 -->
      <el-skeleton v-if="loading" animated :count="6">
        <template #template>
          <div class="grid gap-5 grid-cols-1 sm:grid-cols-2 lg:grid-cols-3">
            <div class="rounded-2xl border border-slate-200 bg-white p-5">
              <el-skeleton-item variant="image" style="width:56px;height:56px;border-radius:12px" />
              <el-skeleton-item variant="h1" style="width:60%;margin-top:12px" />
              <el-skeleton-item variant="text" />
              <el-skeleton-item variant="text" style="width:80%" />
            </div>
          </div>
        </template>
      </el-skeleton>

      <!-- 错误态 -->
      <el-alert v-else-if="error" type="error" :title="error" show-icon />

      <!-- 空态 -->
      <el-empty v-else-if="!list.length" description="暂无应用" />

      <!-- 数据态 -->
      <div v-else class="grid gap-5 grid-cols-1 sm:grid-cols-2 lg:grid-cols-3">
        <AppCard v-for="item in sortedList" :key="item.id" :item="item" />
      </div>
    </div>
  </section>
</template>