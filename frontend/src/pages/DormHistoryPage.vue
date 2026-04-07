<script setup>
import { onMounted, reactive, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { request } from '../api'
import { clearAuth } from '../auth'
import { dormTextById, statusText } from '../presentation'

const router = useRouter()
const list = ref([])
const dormMap = reactive({})

function logout() {
  clearAuth()
  router.push('/login')
}

onMounted(async () => {
  try {
    list.value = await request('/dorm-manager/repair/history')
    const dorms = await request('/common/dormitory/list')
    dorms.forEach((d) => {
      dormMap[d.id] = d
    })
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
        <RouterLink class="flex items-center gap-3 px-4 py-3 bg-sky-600 rounded-xl text-white" to="/dorm/history"><span class="iconify" data-icon="solar:history-bold"></span>维修记录</RouterLink>
        <RouterLink class="flex items-center gap-3 px-4 py-3 rounded-xl text-slate-300 hover:bg-slate-800" to="/dorm/stats"><span class="iconify" data-icon="solar:chart-2-bold"></span>统计分析</RouterLink>
      </nav>
      <div class="p-6 border-t border-slate-800 text-center"><button class="text-slate-500 hover:text-white text-sm" @click="logout">注销系统</button></div>
    </aside>
    <main class="flex-1 p-8">
      <h2 class="text-xl font-bold text-slate-800 mb-6">维修记录</h2>
      <div class="bg-white rounded-2xl border border-slate-200 overflow-hidden shadow-sm">
        <table class="w-full">
          <thead>
            <tr class="text-left text-slate-400 text-xs border-b">
              <th class="px-6 py-4">报修ID</th>
              <th class="px-6 py-4">宿舍</th>
              <th class="px-6 py-4">类型</th>
              <th class="px-6 py-4">状态</th>
              <th class="px-6 py-4">结果</th>
              <th class="px-6 py-4">更新时间</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in list" :key="item.id" class="border-b hover:bg-slate-50">
              <td class="px-6 py-6 font-mono">{{ item.id }}</td>
              <td class="px-6 py-6">{{ dormTextById(item.dormId, dormMap) }}</td>
              <td class="px-6 py-6">{{ item.repairType }}</td>
              <td class="px-6 py-6">{{ statusText(item.status) }}</td>
              <td class="px-6 py-6">{{ item.resultNote || item.rejectReason || '--' }}</td>
              <td class="px-6 py-6">{{ item.updateTime || '--' }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </main>
  </div>
</template>
