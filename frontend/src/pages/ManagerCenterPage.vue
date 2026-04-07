<script setup>
import { computed, onMounted, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { request } from '../api'
import { clearAuth } from '../auth'

const router = useRouter()
const users = ref([])
const keyword = ref('')
const roleFilter = ref('全部角色')

const filteredUsers = computed(() => {
  const roleMap = { 学生: 'STUDENT', 宿管: 'DORM_MANAGER', 维修工人: 'REPAIRMAN' }
  return users.value.filter((u) => {
    const okKeyword =
      !keyword.value ||
      (u.username || '').includes(keyword.value) ||
      String(u.id).includes(keyword.value) ||
      (u.phone || '').includes(keyword.value)
    const okRole = roleFilter.value === '全部角色' || roleMap[roleFilter.value] === u.role
    return okKeyword && okRole
  })
})

function logout() {
  clearAuth()
  router.push('/login')
}

function roleText(role) {
  if (role === 'STUDENT') {
    return '学生'
  }
  if (role === 'DORM_MANAGER') {
    return '宿管'
  }
  if (role === 'REPAIRMAN') {
    return '维修员'
  }
  return '管理员'
}

function roleClass(role) {
  if (role === 'STUDENT') {
    return 'bg-blue-50 text-blue-600'
  }
  if (role === 'REPAIRMAN') {
    return 'bg-orange-50 text-orange-600'
  }
  if (role === 'DORM_MANAGER') {
    return 'bg-emerald-50 text-emerald-600'
  }
  return 'bg-purple-50 text-purple-600'
}

onMounted(async () => {
  try {
    users.value = await request('/admin/users')
  } catch (e) {
    if (String(e.message || '').includes('403')) {
      logout()
    }
  }
})
</script>

<template>
  <div class="bg-gray-100 min-h-screen flex">
    <aside class="w-64 bg-slate-800 text-white p-6 space-y-8">
      <div class="flex items-center gap-3">
        <span class="iconify text-3xl text-sky-400" data-icon="solar:settings-bold"></span>
        <span class="text-xl font-bold tracking-tighter">超管控制台</span>
      </div>
      <nav class="space-y-1">
        <a class="flex items-center gap-3 px-4 py-3 bg-sky-600/20 text-sky-400 rounded-xl border border-sky-400/20" href="#">
          <span class="iconify" data-icon="solar:users-group-rounded-bold"></span>
          <span>用户权限管理</span>
        </a>
        <a class="flex items-center gap-3 px-4 py-3 text-slate-400 hover:bg-slate-700/50 rounded-xl" href="#">
          <span class="iconify" data-icon="solar:bed-bold"></span>
          <span>宿舍楼宇分配</span>
        </a>
        <a class="flex items-center gap-3 px-4 py-3 text-slate-400 hover:bg-slate-700/50 rounded-xl" href="#">
          <span class="iconify" data-icon="solar:pen-2-bold"></span>
          <span>报修单据中心</span>
        </a>
        <RouterLink class="flex items-center gap-3 px-4 py-3 text-slate-400 hover:bg-slate-700/50 rounded-xl" to="/big-screen">
          <span class="iconify" data-icon="solar:monitor-camera-bold"></span>
          <span>大数据可视化</span>
        </RouterLink>
      </nav>
      <button class="w-full text-left text-slate-400 hover:text-white px-4 py-2" @click="logout">退出登录</button>
    </aside>
    <main class="flex-1 p-10">
      <div class="flex justify-between items-center mb-10">
        <h1 class="text-2xl font-bold text-slate-800 outline-none">全校师生及维修人员管理</h1>
        <button class="bg-sky-600 text-white px-6 py-2 rounded-xl flex items-center gap-2 hover:bg-sky-700 transition-colors shadow-lg shadow-sky-100">
          <span class="iconify text-xl" data-icon="solar:user-plus-bold"></span>
          新增用户
        </button>
      </div>
      <div class="bg-white rounded-3xl p-8 border border-slate-200 shadow-sm">
        <div class="flex gap-4 mb-8">
          <input v-model="keyword" class="flex-1 border bg-slate-50 border-slate-200 rounded-xl px-4 py-2 focus:outline-none focus:ring-2 ring-sky-100 transition-all" placeholder="输入姓名、学号或手机号搜索..." type="text" />
          <select v-model="roleFilter" class="border border-slate-200 rounded-xl px-4 py-2 bg-slate-50">
            <option>全部角色</option>
            <option>学生</option>
            <option>宿管</option>
            <option>维修工人</option>
          </select>
        </div>
        <div class="overflow-hidden rounded-2xl border border-slate-100">
          <table class="w-full">
            <thead class="bg-slate-50 text-slate-500 text-xs font-bold uppercase tracking-wider">
              <tr>
                <th class="px-6 py-4 text-left">UID</th>
                <th class="px-6 py-4 text-left">姓名/账号</th>
                <th class="px-6 py-4 text-left">所属角色</th>
                <th class="px-6 py-4 text-left">联系电话</th>
                <th class="px-6 py-4 text-left">最后登录时间</th>
                <th class="px-6 py-4 text-left">账户状态</th>
                <th class="px-6 py-4 text-center">操作</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-slate-100 text-sm">
              <tr v-for="u in filteredUsers" :key="u.id">
                <td class="px-6 py-4 font-mono">{{ u.id }}</td>
                <td class="px-6 py-4">
                  <div class="font-bold text-slate-800">{{ u.username }}</div>
                  <div class="text-[10px] text-slate-400 italic">ID: {{ u.id }}</div>
                </td>
                <td class="px-6 py-4"><span :class="`${roleClass(u.role)} px-3 py-1 rounded-full text-xs font-bold`">{{ roleText(u.role) }}</span></td>
                <td class="px-6 py-4">{{ u.phone || '--' }}</td>
                <td class="px-6 py-4 text-slate-400">{{ u.createTime || '--' }}</td>
                <td class="px-6 py-4"><span class="w-2 h-2 rounded-full bg-green-500 inline-block mr-2"></span>正常活跃</td>
                <td class="px-6 py-4 text-center">
                  <button class="text-sky-600 font-bold hover:underline">维护</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </main>
  </div>
</template>
