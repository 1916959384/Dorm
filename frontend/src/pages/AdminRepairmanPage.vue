<script setup>
import { onMounted, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { request } from '../api'
import { clearAuth } from '../auth'

const router = useRouter()
const list = ref([])

function logout() {
  clearAuth()
  router.push('/login')
}

onMounted(async () => {
  try {
    list.value = await request('/admin/repairman/list')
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
        <RouterLink class="flex items-center gap-3 px-4 py-3 bg-sky-600/20 text-sky-400 rounded-xl border border-sky-400/20" to="/admin/repairmen"><span class="iconify" data-icon="solar:user-id-bold"></span><span>维修人员管理</span></RouterLink>
      </nav>
      <button class="text-slate-400 hover:text-white" @click="logout">退出登录</button>
    </aside>
    <main class="flex-1 p-10">
      <h1 class="text-2xl font-bold text-slate-800 mb-6">维修人员管理</h1>
      <div class="bg-white rounded-3xl p-8 border">
        <table class="w-full">
          <thead class="bg-slate-50 text-slate-500 text-xs"><tr><th class="px-6 py-4 text-left">ID</th><th class="px-6 py-4 text-left">姓名</th><th class="px-6 py-4 text-left">电话</th><th class="px-6 py-4 text-left">状态</th></tr></thead>
          <tbody>
            <tr v-for="u in list" :key="u.id" class="border-b">
              <td class="px-6 py-4">{{ u.id }}</td>
              <td class="px-6 py-4">{{ u.username }}</td>
              <td class="px-6 py-4">{{ u.phone || '--' }}</td>
              <td class="px-6 py-4">{{ u.accountStatus || 'ACTIVE' }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </main>
  </div>
</template>
