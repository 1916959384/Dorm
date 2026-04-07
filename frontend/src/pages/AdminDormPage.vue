<script setup>
import { onMounted, reactive, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { request } from '../api'
import { clearAuth } from '../auth'

const router = useRouter()
const dorms = ref([])
const managers = ref([])
const form = reactive({ building: '1号楼', room: '', capacity: 4, managerId: null })

function logout() {
  clearAuth()
  router.push('/login')
}

async function loadData() {
  dorms.value = await request('/admin/dormitory/list')
  const users = await request('/admin/users')
  managers.value = users.filter((x) => x.role === 'DORM_MANAGER')
  if (!form.managerId && managers.value[0]) {
    form.managerId = managers.value[0].id
  }
}

async function createDorm() {
  await request('/admin/dormitory', 'POST', form)
  await loadData()
}

async function assign(d) {
  await request('/admin/dormitory/assign-manager', 'POST', { dormitoryId: d.id, managerId: d.managerId })
  await loadData()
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
  <div class="bg-gray-100 min-h-screen flex">
    <aside class="w-64 bg-slate-800 text-white p-6 space-y-8">
      <div class="flex items-center gap-3"><span class="iconify text-3xl text-sky-400" data-icon="solar:settings-bold"></span><span class="text-xl font-bold tracking-tighter">管理员控制台</span></div>
      <nav class="space-y-1">
        <RouterLink class="flex items-center gap-3 px-4 py-3 text-slate-400 hover:bg-slate-700/50 rounded-xl" to="/admin/users"><span class="iconify" data-icon="solar:users-group-rounded-bold"></span><span>用户管理</span></RouterLink>
        <RouterLink class="flex items-center gap-3 px-4 py-3 bg-sky-600/20 text-sky-400 rounded-xl border border-sky-400/20" to="/admin/dorms"><span class="iconify" data-icon="solar:bed-bold"></span><span>宿舍管理</span></RouterLink>
        <RouterLink class="flex items-center gap-3 px-4 py-3 text-slate-400 hover:bg-slate-700/50 rounded-xl" to="/admin/repairs"><span class="iconify" data-icon="solar:pen-2-bold"></span><span>报修管理</span></RouterLink>
      </nav>
      <button class="text-slate-400 hover:text-white" @click="logout">退出登录</button>
    </aside>
    <main class="flex-1 p-10">
      <h1 class="text-2xl font-bold text-slate-800 mb-6">宿舍楼宇分配</h1>
      <div class="bg-white rounded-3xl p-8 border mb-6">
        <div class="grid grid-cols-4 gap-4">
          <input v-model="form.building" class="border rounded-xl px-4 py-2" placeholder="楼栋" />
          <input v-model="form.room" class="border rounded-xl px-4 py-2" placeholder="房间" />
          <input v-model.number="form.capacity" class="border rounded-xl px-4 py-2" placeholder="容量" />
          <select v-model="form.managerId" class="border rounded-xl px-4 py-2"><option v-for="u in managers" :key="u.id" :value="u.id">{{ u.username }}</option></select>
        </div>
        <button class="mt-4 bg-sky-600 text-white px-6 py-2 rounded-xl" @click="createDorm">新增宿舍</button>
      </div>
      <div class="bg-white rounded-3xl p-8 border">
        <table class="w-full">
          <thead class="bg-slate-50 text-slate-500 text-xs"><tr><th class="px-4 py-3 text-left">ID</th><th class="px-4 py-3 text-left">楼栋</th><th class="px-4 py-3 text-left">房间</th><th class="px-4 py-3 text-left">宿管</th><th class="px-4 py-3 text-left">操作</th></tr></thead>
          <tbody>
            <tr v-for="d in dorms" :key="d.id" class="border-b">
              <td class="px-4 py-3">{{ d.id }}</td>
              <td class="px-4 py-3">{{ d.building }}</td>
              <td class="px-4 py-3">{{ d.room }}</td>
              <td class="px-4 py-3">
                <select v-model="d.managerId" class="border rounded px-3 py-1"><option :value="null">未分配</option><option v-for="u in managers" :key="u.id" :value="u.id">{{ u.username }}</option></select>
              </td>
              <td class="px-4 py-3"><button class="text-sky-600" @click="assign(d)">保存分配</button></td>
            </tr>
          </tbody>
        </table>
      </div>
    </main>
  </div>
</template>
