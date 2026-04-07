<script setup>
import { onMounted, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { request } from '../api'
import { clearAuth } from '../auth'

const router = useRouter()
const stats = ref({ statusStats: {}, typeStats: {}, buildingStats: {} })

function logout() {
  clearAuth()
  router.push('/login')
}

onMounted(async () => {
  try {
    stats.value = await request('/dorm-manager/stats')
  } catch (e) {
    logout()
  }
})
</script>

<template>
  <div class="bg-[#f8fafc] flex min-h-screen">
    <aside class="w-64 bg-slate-900 text-white flex flex-col">
      <div class="p-6 border-b border-slate-800 flex items-center gap-2"><span class="iconify text-2xl text-sky-400" data-icon="solar:shield-user-bold"></span><span class="font-bold">宿管工作站</span></div>
      <nav class="flex-1 p-4 space-y-1">
        <div class="text-xs text-slate-500 px-4 py-2 uppercase font-bold tracking-widest">报修管理</div>
        <RouterLink class="flex items-center gap-3 px-4 py-3 rounded-xl text-slate-300 hover:bg-slate-800" to="/dorm/audit"><span class="iconify" data-icon="solar:check-square-bold"></span>审核报修</RouterLink>
        <RouterLink class="flex items-center gap-3 px-4 py-3 rounded-xl text-slate-300 hover:bg-slate-800" to="/dorm/dispatch"><span class="iconify" data-icon="solar:user-speak-bold"></span>派工管理</RouterLink>
        <RouterLink class="flex items-center gap-3 px-4 py-3 rounded-xl text-slate-300 hover:bg-slate-800" to="/dorm/history"><span class="iconify" data-icon="solar:history-bold"></span>维修记录</RouterLink>
        <RouterLink class="flex items-center gap-3 px-4 py-3 bg-sky-600 rounded-xl text-white" to="/dorm/stats"><span class="iconify" data-icon="solar:chart-2-bold"></span>统计分析</RouterLink>
      </nav>
      <div class="p-6 border-t border-slate-800 text-center"><button class="text-slate-500 hover:text-white text-sm" @click="logout">注销系统</button></div>
    </aside>
    <main class="flex-1 p-8">
      <h2 class="text-xl font-bold text-slate-800 mb-6">统计分析</h2>
      <div class="grid grid-cols-3 gap-6 mb-6">
        <div class="bg-white rounded-2xl p-6 border"><p class="text-slate-500 text-sm mb-2">状态统计</p><pre class="text-xs text-slate-700">{{ stats.statusStats }}</pre></div>
        <div class="bg-white rounded-2xl p-6 border"><p class="text-slate-500 text-sm mb-2">类型统计</p><pre class="text-xs text-slate-700">{{ stats.typeStats }}</pre></div>
        <div class="bg-white rounded-2xl p-6 border"><p class="text-slate-500 text-sm mb-2">楼栋统计</p><pre class="text-xs text-slate-700">{{ stats.buildingStats }}</pre></div>
      </div>
      <RouterLink class="inline-flex items-center gap-2 px-4 py-2 bg-sky-600 text-white rounded-xl" to="/big-screen">查看大屏</RouterLink>
    </main>
  </div>
</template>
