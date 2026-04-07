<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { request } from '../api'
import { clearAuth } from '../auth'

const router = useRouter()
const users = ref([])
const keyword = ref('')
const form = reactive({ username: '', role: 'STUDENT', phone: '', password: '123456' })

function logout() {
  clearAuth()
  router.push('/login')
}

const filteredUsers = computed(() => users.value.filter((u) => !keyword.value || u.username.includes(keyword.value) || String(u.id).includes(keyword.value)))

async function loadUsers() {
  users.value = await request('/admin/users')
}

async function createUser() {
  await request('/admin/users', 'POST', form)
  await loadUsers()
}

async function editUser(u) {
  const phone = window.prompt('请输入新手机号', u.phone || '')
  if (phone === null) {
    return
  }
  await request(`/admin/users/${u.id}`, 'PUT', { username: u.username, role: u.role, phone, accountStatus: u.accountStatus || 'ACTIVE' })
  await loadUsers()
}

async function deleteUser(u) {
  if (!window.confirm(`确认删除 ${u.username} ?`)) {
    return
  }
  await request(`/admin/users/${u.id}`, 'DELETE')
  await loadUsers()
}

onMounted(async () => {
  try {
    await loadUsers()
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
        <RouterLink class="flex items-center gap-3 px-4 py-3 bg-sky-600/20 text-sky-400 rounded-xl border border-sky-400/20" to="/admin/users"><span class="iconify" data-icon="solar:users-group-rounded-bold"></span><span>用户管理</span></RouterLink>
        <RouterLink class="flex items-center gap-3 px-4 py-3 text-slate-400 hover:bg-slate-700/50 rounded-xl" to="/admin/dorms"><span class="iconify" data-icon="solar:bed-bold"></span><span>宿舍管理</span></RouterLink>
        <RouterLink class="flex items-center gap-3 px-4 py-3 text-slate-400 hover:bg-slate-700/50 rounded-xl" to="/admin/repairs"><span class="iconify" data-icon="solar:pen-2-bold"></span><span>报修管理</span></RouterLink>
        <RouterLink class="flex items-center gap-3 px-4 py-3 text-slate-400 hover:bg-slate-700/50 rounded-xl" to="/admin/repairmen"><span class="iconify" data-icon="solar:user-id-bold"></span><span>维修人员管理</span></RouterLink>
        <RouterLink class="flex items-center gap-3 px-4 py-3 text-slate-400 hover:bg-slate-700/50 rounded-xl" to="/admin/stats"><span class="iconify" data-icon="solar:chart-square-bold"></span><span>统计报表</span></RouterLink>
        <RouterLink class="flex items-center gap-3 px-4 py-3 text-slate-400 hover:bg-slate-700/50 rounded-xl" to="/admin/settings"><span class="iconify" data-icon="solar:settings-bold"></span><span>系统设置</span></RouterLink>
      </nav>
      <button class="text-slate-400 hover:text-white" @click="logout">退出登录</button>
    </aside>
    <main class="flex-1 p-10">
      <div class="flex justify-between items-center mb-10">
        <h1 class="text-2xl font-bold text-slate-800">用户管理</h1>
        <button class="bg-sky-600 text-white px-6 py-2 rounded-xl" @click="createUser">新增用户</button>
      </div>
      <div class="bg-white rounded-3xl p-8 border border-slate-200 shadow-sm">
        <div class="grid grid-cols-4 gap-4 mb-6">
          <input v-model="form.username" class="border rounded-xl px-4 py-2" placeholder="用户名" />
          <select v-model="form.role" class="border rounded-xl px-4 py-2"><option value="STUDENT">学生</option><option value="DORM_MANAGER">宿管</option><option value="REPAIRMAN">维修员</option><option value="ADMIN">管理员</option></select>
          <input v-model="form.phone" class="border rounded-xl px-4 py-2" placeholder="电话" />
          <input v-model="form.password" class="border rounded-xl px-4 py-2" placeholder="密码" />
        </div>
        <input v-model="keyword" class="w-full border bg-slate-50 border-slate-200 rounded-xl px-4 py-2 mb-6" placeholder="输入姓名、ID或手机号搜索..." />
        <div class="overflow-hidden rounded-2xl border border-slate-100">
          <table class="w-full">
            <thead class="bg-slate-50 text-slate-500 text-xs font-bold uppercase tracking-wider"><tr><th class="px-6 py-4 text-left">ID</th><th class="px-6 py-4 text-left">用户名</th><th class="px-6 py-4 text-left">角色</th><th class="px-6 py-4 text-left">电话</th><th class="px-6 py-4 text-left">操作</th></tr></thead>
            <tbody class="divide-y divide-slate-100 text-sm">
              <tr v-for="u in filteredUsers" :key="u.id">
                <td class="px-6 py-4">{{ u.id }}</td>
                <td class="px-6 py-4">{{ u.username }}</td>
                <td class="px-6 py-4">{{ u.role }}</td>
                <td class="px-6 py-4">{{ u.phone || '--' }}</td>
                <td class="px-6 py-4"><button class="text-sky-600 mr-4" @click="editUser(u)">编辑</button><button class="text-red-600" @click="deleteUser(u)">删除</button></td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </main>
  </div>
</template>
