<script setup>
import { computed } from 'vue'
import { Download, ChatDotSquare, User } from '@element-plus/icons-vue'

// 修改prop名称为app，与父组件传递的保持一致
const props = defineProps({ app: { type: Object, required: true } })

// 定义事件，用于传递点击事件给父组件
const emit = defineEmits(['click'])

// 处理卡片点击事件
function handleCardClick() {
  emit('click')
}

// 计算属性
const isFree = computed(() => Number(props.app.price) === 0)
const priceLabel = computed(() => isFree.value ? '免费' : `¥${Number(props.app.price).toLocaleString()}`)

// 处理avatar中的额外空格
const avatarUrl = computed(() => {
  const url = props.app.avatar || ''
  // 移除可能存在的额外空格和反引号
  return url.replace(/[`\s]/g, '') || 'https://via.placeholder.com/80x80'
})
</script>

<template>
  <article
    class="group rounded-2xl border border-slate-200 bg-white p-5 shadow-[0_1px_0_rgba(0,0,0,0.02)]
           hover:shadow-md hover:-translate-y-0.5 transition-all duration-200 focus-within:shadow-md cursor-pointer"
    role="button" tabindex="0" :aria-label="app.name"
    @click="handleCardClick"
  >
    <div class="flex items-start gap-4">
      <img :src="avatarUrl" :alt="app.name" loading="lazy"
           class="size-14 rounded-xl object-cover ring-1 ring-slate-100" />

      <div class="min-w-0 flex-1">
        <div class="flex items-center justify-between gap-2">
          <h3 class="font-semibold truncate pr-2 text-slate-900">{{ app.name }}</h3>
          <span
            class="text-xs px-2 py-0.5 rounded-full ring-1"
            :class="isFree
              ? 'bg-emerald-50 text-emerald-700 ring-emerald-100'
              : 'bg-amber-50 text-amber-700 ring-amber-100'"
          >
            {{ priceLabel }}
          </span>
        </div>

        <p class="mt-1 text-sm text-slate-600 line-clamp-2">{{ app.description }}</p>

        <div class="mt-2 flex flex-wrap items-center gap-3">
          <el-rate :model-value="app.rating" disabled show-score score-template="{value}" class="!text-yellow-400" />
          <div class="text-xs text-slate-500 flex items-center gap-1" aria-label="下载量">
            <el-icon><Download /></el-icon>{{ app.downloads }}
          </div>
          <div class="text-xs text-slate-500 flex items-center gap-1" aria-label="评价数">
            <el-icon><ChatDotSquare /></el-icon>{{ app.reviews }}
          </div>
        </div>
        
        <!-- 添加作者信息显示 -->
        <div v-if="app.author" class="mt-2 flex items-center gap-1 text-xs text-slate-500">
          <el-icon><User /></el-icon>
          <span>作者: {{ app.author }}</span>
        </div>
        
        <!-- 添加发布时间显示 -->
        <div v-if="app.publishedAt" class="mt-1 text-xs text-slate-400">
          发布于: {{ new Date(app.publishedAt).toLocaleDateString() }}
        </div>

        <div v-if="app.tags && app.tags.length" class="mt-3 flex flex-wrap gap-2">
          <el-tag v-for="t in app.tags" :key="t" size="small" effect="plain" type="info" round>{{ t }}</el-tag>
        </div>
      </div>
    </div>
  </article>
</template>

<style scoped>
.line-clamp-2 { display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
</style>
