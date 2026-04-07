<script setup>
import { onMounted, reactive, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { request } from '../api'
import { clearAuth } from '../auth'
import { actionText, dormTextById, statusText } from '../presentation'

const router = useRouter()
const orders = ref([])
const logs = ref([])
const dormMap = reactive({})

function logout() {
  clearAuth()
  router.push('/login')
}

onMounted(async () => {
  try {
    orders.value = await request('/repairman/order/list')
    logs.value = await request('/repairman/order/flow')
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
  <div class="bg-[#0f172a] min-h-screen text-slate-200 flex">
    <aside class="w-64 bg-[#020617] border-r border-slate-800 p-6">
      <h2 class="text-xl font-bold mb-6 text-sky-400">维修人员端</h2>
      <nav class="space-y-2">
        <RouterLink class="block px-4 py-3 rounded hover:bg-slate-800" to="/repairman/pending">待接单</RouterLink>
        <RouterLink class="block px-4 py-3 rounded hover:bg-slate-800" to="/repairman/processing">维修中</RouterLink>
        <RouterLink class="block px-4 py-3 rounded hover:bg-slate-800" to="/repairman/completed">已完成</RouterLink>
        <RouterLink class="block px-4 py-3 rounded bg-sky-600 text-white" to="/repairman/tasks">我的任务</RouterLink>
      </nav>
      <button class="mt-8 text-slate-400 hover:text-white" @click="logout">退出登录</button>
    </aside>
    <main class="flex-1 p-8">
      <h3 class="text-2xl font-bold mb-6">我的任务</h3>
      <div class="grid grid-cols-2 gap-6">
        <div class="bg-slate-900/50 rounded-2xl border border-slate-800 p-4">
          <h4 class="font-bold mb-3">全部工单</h4>
          <ul class="space-y-2 text-sm">
            <li v-for="item in orders" :key="item.id" class="flex justify-between"><span>#{{ item.id }} {{ dormTextById(item.dormId, dormMap) }} {{ item.repairType }}</span><span>{{ statusText(item.status) }}</span></li>
          </ul>
        </div>
        <div class="bg-slate-900/50 rounded-2xl border border-slate-800 p-4">
          <h4 class="font-bold mb-3">操作日志</h4>
          <ul class="space-y-2 text-sm">
            <li v-for="log in logs" :key="log.id">[{{ actionText(log.action) }}] 工单#{{ log.requestId }} {{ log.remark || '' }}</li>
          </ul>
        </div>
      </div>
    </main>
  </div>
</template>
