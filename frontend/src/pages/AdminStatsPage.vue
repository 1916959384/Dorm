<script setup>
import { onMounted, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { request } from '../api'
import { clearAuth } from '../auth'

const router = useRouter()
const stats = ref({ statusStats: {}, typeStats: {}, buildingStats: {}, userCount: 0 })

function logout() {
  clearAuth()
  router.push('/login')
}

onMounted(async () => {
  try {
    stats.value = await request('/admin/stats/overview')
  } catch (e) {
    logout()
  }
})
</script>

<template>
  <div class="bg-gray-100 min-h-screen flex">
    <aside class="w-64 bg-slate-800 text-white p-6 space-y-8">
      <div class="flex items-center gap-3"><span class="iconify text-3xl text-sky-400" data-icon="solar:settings-bold"></span><span class="text-xl font-bold tracking-tighter">管理员控制台</span></div>
      <nav class="space-y-1">
        <RouterLink class="flex items-center gap-3 px-4 py-3 text-slate-400 hover:bg-slate-700/50 rounded-xl" to="/admin/users"><span class="iconify" data-icon="solar:users-group-rounded-bold"></span><span>用户管理</span></RouterLink>
        <RouterLink class="flex items-center gap-3 px-4 py-3 bg-sky-600/20 text-sky-400 rounded-xl border border-sky-400/20" to="/admin/stats"><span class="iconify" data-icon="solar:chart-square-bold"></span><span>统计报表</span></RouterLink>
      </nav>
      <button class="text-slate-400 hover:text-white" @click="logout">退出登录</button>
    </aside>
    <main class="flex-1 p-10">
      <h1 class="text-2xl font-bold text-slate-800 mb-6">统计报表</h1>
      <div class="grid grid-cols-4 gap-4">
        <div class="bg-white rounded-2xl p-6 border"><p class="text-sm text-slate-500">用户总数</p><p class="text-3xl font-bold text-slate-800">{{ stats.userCount }}</p></div>
        <div class="bg-white rounded-2xl p-6 border col-span-3"><p class="text-sm text-slate-500 mb-2">状态分布</p><pre class="text-xs">{{ stats.statusStats }}</pre></div>
        <div class="bg-white rounded-2xl p-6 border col-span-2"><p class="text-sm text-slate-500 mb-2">类型分布</p><pre class="text-xs">{{ stats.typeStats }}</pre></div>
        <div class="bg-white rounded-2xl p-6 border col-span-2"><p class="text-sm text-slate-500 mb-2">楼栋分布</p><pre class="text-xs">{{ stats.buildingStats }}</pre></div>
      </div>
      <RouterLink class="inline-flex mt-6 px-4 py-2 bg-sky-600 text-white rounded-xl" to="/big-screen">进入可视化大屏</RouterLink>
    </main>
  </div>
</template>
