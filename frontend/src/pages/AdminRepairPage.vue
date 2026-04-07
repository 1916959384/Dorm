<script setup>
import { onMounted, reactive, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { request } from '../api'
import { clearAuth } from '../auth'
import { actionText, dormTextById, statusText } from '../presentation'

const router = useRouter()
const repairs = ref([])
const flows = ref([])
const dormMap = reactive({})

function logout() {
  clearAuth()
  router.push('/login')
}

onMounted(async () => {
  try {
    repairs.value = await request('/admin/repair/list')
    flows.value = await request('/admin/repair/flow')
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
  <div class="bg-gray-100 min-h-screen flex">
    <aside class="w-64 bg-slate-800 text-white p-6 space-y-8">
      <div class="flex items-center gap-3"><span class="iconify text-3xl text-sky-400" data-icon="solar:settings-bold"></span><span class="text-xl font-bold tracking-tighter">管理员控制台</span></div>
      <nav class="space-y-1">
        <RouterLink class="flex items-center gap-3 px-4 py-3 text-slate-400 hover:bg-slate-700/50 rounded-xl" to="/admin/users"><span class="iconify" data-icon="solar:users-group-rounded-bold"></span><span>用户管理</span></RouterLink>
        <RouterLink class="flex items-center gap-3 px-4 py-3 text-slate-400 hover:bg-slate-700/50 rounded-xl" to="/admin/dorms"><span class="iconify" data-icon="solar:bed-bold"></span><span>宿舍管理</span></RouterLink>
        <RouterLink class="flex items-center gap-3 px-4 py-3 bg-sky-600/20 text-sky-400 rounded-xl border border-sky-400/20" to="/admin/repairs"><span class="iconify" data-icon="solar:pen-2-bold"></span><span>报修管理</span></RouterLink>
      </nav>
      <button class="text-slate-400 hover:text-white" @click="logout">退出登录</button>
    </aside>
    <main class="flex-1 p-10">
      <h1 class="text-2xl font-bold text-slate-800 mb-6">报修单据中心</h1>
      <div class="grid grid-cols-2 gap-6">
        <div class="bg-white rounded-3xl p-6 border">
          <h3 class="font-bold mb-3">报修列表</h3>
          <table class="w-full text-sm">
            <thead><tr class="text-slate-500"><th class="text-left py-2">ID</th><th class="text-left py-2">宿舍</th><th class="text-left py-2">类型</th><th class="text-left py-2">状态</th></tr></thead>
            <tbody>
              <tr v-for="r in repairs" :key="r.id" class="border-t"><td class="py-2">{{ r.id }}</td><td>{{ dormTextById(r.dormId, dormMap) }}</td><td>{{ r.repairType }}</td><td>{{ statusText(r.status) }}</td></tr>
            </tbody>
          </table>
        </div>
        <div class="bg-white rounded-3xl p-6 border">
          <h3 class="font-bold mb-3">流程日志</h3>
          <ul class="text-sm space-y-2 max-h-[500px] overflow-auto">
            <li v-for="f in flows" :key="f.id" class="border-b pb-2">[{{ actionText(f.action) }}] 工单#{{ f.requestId }} {{ f.remark || '' }}</li>
          </ul>
        </div>
      </div>
    </main>
  </div>
</template>
