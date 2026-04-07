<script setup>
import { onMounted, reactive, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { request } from '../api'
import { clearAuth } from '../auth'
import { dormTextById } from '../presentation'

const router = useRouter()
const list = ref([])
const dormMap = reactive({})

function logout() {
  clearAuth()
  router.push('/login')
}

async function loadData() {
  list.value = await request('/repairman/order/pending')
  const dorms = await request('/common/dormitory/list')
  Object.keys(dormMap).forEach((k) => delete dormMap[k])
  dorms.forEach((d) => {
    dormMap[d.id] = d
  })
}

async function take(id) {
  try {
    await request('/repairman/order/take', 'POST', { requestId: id })
    window.alert('接单成功')
    await loadData()
  } catch (e) {
    window.alert(e.message || '接单失败')
  }
}

onMounted(async () => {
  try {
    await loadData()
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
        <RouterLink class="block px-4 py-3 rounded bg-sky-600 text-white" to="/repairman/pending">待接单</RouterLink>
        <RouterLink class="block px-4 py-3 rounded hover:bg-slate-800" to="/repairman/processing">维修中</RouterLink>
        <RouterLink class="block px-4 py-3 rounded hover:bg-slate-800" to="/repairman/completed">已完成</RouterLink>
        <RouterLink class="block px-4 py-3 rounded hover:bg-slate-800" to="/repairman/tasks">我的任务</RouterLink>
      </nav>
      <button class="mt-8 text-slate-400 hover:text-white" @click="logout">退出登录</button>
    </aside>
    <main class="flex-1 p-8">
      <h3 class="text-2xl font-bold mb-6">待接单</h3>
      <div class="bg-slate-900/50 rounded-2xl border border-slate-800 overflow-hidden">
        <table class="w-full">
          <thead><tr class="text-left text-xs text-slate-400 border-b border-slate-800"><th class="px-6 py-4">工单ID</th><th class="px-6 py-4">宿舍</th><th class="px-6 py-4">类型</th><th class="px-6 py-4">问题</th><th class="px-6 py-4">操作</th></tr></thead>
          <tbody>
            <tr v-for="item in list" :key="item.id" class="border-b border-slate-800">
              <td class="px-6 py-5">{{ item.id }}</td>
              <td class="px-6 py-5">{{ dormTextById(item.dormId, dormMap) }}</td>
              <td class="px-6 py-5">{{ item.repairType }}</td>
              <td class="px-6 py-5">{{ item.description }}</td>
              <td class="px-6 py-5"><button class="bg-sky-600 px-3 py-1 rounded" @click="take(item.id)">接单</button></td>
            </tr>
          </tbody>
        </table>
      </div>
    </main>
  </div>
</template>
