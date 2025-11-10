<template>
  <div class="bg-white rounded-lg shadow p-6">
    <h2 class="text-2xl font-bold mb-6">首页概览</h2>
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
      <div class="bg-blue-50 p-5 rounded-lg border border-blue-100">
        <div class="text-blue-600 font-bold text-3xl">1,234</div>
        <div class="text-gray-500 mt-2">总用户数</div>
      </div>
      <div class="bg-green-50 p-5 rounded-lg border border-green-100">
        <div class="text-green-600 font-bold text-3xl">567</div>
        <div class="text-gray-500 mt-2">今日访问</div>
      </div>
      <div class="bg-purple-50 p-5 rounded-lg border border-purple-100">
        <div class="text-purple-600 font-bold text-3xl">89</div>
        <div class="text-gray-500 mt-2">新增内容</div>
      </div>
      <div class="bg-orange-50 p-5 rounded-lg border border-orange-100">
        <div class="text-orange-600 font-bold text-3xl">99%</div>
        <div class="text-gray-500 mt-2">系统健康</div>
      </div>
    </div>
    <div class="mt-8">
      <h3 class="text-lg font-semibold mb-4">最近活动</h3>
      <div class="space-y-3">
        <div class="p-3 border border-gray-200 rounded-lg">
          <div class="flex justify-between">
            <div class="font-medium">用户登录</div>
            <div class="text-gray-500 text-sm">10分钟前</div>
          </div>
          <div class="text-gray-600 mt-1">用户 dallby 成功登录系统</div>
        </div>
        <div class="p-3 border border-gray-200 rounded-lg">
          <div class="flex justify-between">
            <div class="font-medium">内容更新</div>
            <div class="text-gray-500 text-sm">30分钟前</div>
          </div>
          <div class="text-gray-600 mt-1">管理员更新了系统公告</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'DashboardView'
}
</script>