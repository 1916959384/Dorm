<script setup>
import { onMounted, reactive, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { request } from '../api'
import { clearAuth } from '../auth'
import { dormTextById, statusText } from '../presentation'

const router = useRouter()
const list = ref([])
const formMap = reactive({})
const dormMap = reactive({})

function logout() {
  clearAuth()
  router.push('/login')
}

async function loadData() {
  list.value = await request('/repairman/order/processing')
  const dorms = await request('/common/dormitory/list')
  Object.keys(dormMap).forEach((k) => delete dormMap[k])
  dorms.forEach((d) => {
    dormMap[d.id] = d
  })
  list.value.forEach((item) => {
    if (!formMap[item.id]) {
      formMap[item.id] = { resultNote: '已完成维修', imageUrl: '' }
    }
  })
}

async function complete(item) {
  const form = formMap[item.id]
  try {
    await request('/repairman/order/complete', 'POST', { requestId: item.id, resultNote: form.resultNote, imageUrl: form.imageUrl })
    window.alert('提交成功，工单已完工')
    await loadData()
  } catch (e) {
    window.alert(e.message || '提交失败')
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
        <RouterLink class="block px-4 py-3 rounded hover:bg-slate-800" to="/repairman/pending">待接单</RouterLink>
        <RouterLink class="block px-4 py-3 rounded bg-sky-600 text-white" to="/repairman/processing">维修中</RouterLink>
        <RouterLink class="block px-4 py-3 rounded hover:bg-slate-800" to="/repairman/completed">已完成</RouterLink>
        <RouterLink class="block px-4 py-3 rounded hover:bg-slate-800" to="/repairman/tasks">我的任务</RouterLink>
      </nav>
      <button class="mt-8 text-slate-400 hover:text-white" @click="logout">退出登录</button>
    </aside>
    <main class="flex-1 p-8">
      <h3 class="text-2xl font-bold mb-6">维修处理</h3>
      <div class="space-y-4">
        <div v-for="item in list" :key="item.id" class="bg-slate-900/50 rounded-2xl border border-slate-800 p-6">
          <div class="font-bold mb-2">工单{{ item.id }} - {{ dormTextById(item.dormId, dormMap) }} - {{ item.repairType }}（{{ statusText(item.status) }}）</div>
          <div class="text-sm text-slate-400 mb-4">{{ item.description }}</div>
          <div class="grid grid-cols-2 gap-4">
            <input v-model="formMap[item.id].resultNote" class="bg-slate-800 border border-slate-700 rounded px-3 py-2" placeholder="维修结果" />
            <input v-model="formMap[item.id].imageUrl" class="bg-slate-800 border border-slate-700 rounded px-3 py-2" placeholder="维修图片URL" />
          </div>
          <button class="mt-4 bg-green-600 px-4 py-2 rounded" @click="complete(item)">提交</button>
        </div>
      </div>
    </main>
  </div>
</template>
