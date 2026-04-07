<script setup>
import { reactive } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { clearAuth } from '../auth'

const router = useRouter()
const form = reactive({
  systemName: '宿舍报修管理系统',
  emergencyPhone: '0351-XXXXXXX',
  autoDispatch: false
})

function logout() {
  clearAuth()
  router.push('/login')
}

function save() {
  window.alert('系统设置已保存')
}
</script>

<template>
  <div class="bg-gray-100 min-h-screen flex">
    <aside class="w-64 bg-slate-800 text-white p-6 space-y-8">
      <div class="flex items-center gap-3"><span class="iconify text-3xl text-sky-400" data-icon="solar:settings-bold"></span><span class="text-xl font-bold tracking-tighter">管理员控制台</span></div>
      <nav class="space-y-1">
        <RouterLink class="flex items-center gap-3 px-4 py-3 text-slate-400 hover:bg-slate-700/50 rounded-xl" to="/admin/users"><span class="iconify" data-icon="solar:users-group-rounded-bold"></span><span>用户管理</span></RouterLink>
        <RouterLink class="flex items-center gap-3 px-4 py-3 bg-sky-600/20 text-sky-400 rounded-xl border border-sky-400/20" to="/admin/settings"><span class="iconify" data-icon="solar:settings-bold"></span><span>系统设置</span></RouterLink>
      </nav>
      <button class="text-slate-400 hover:text-white" @click="logout">退出登录</button>
    </aside>
    <main class="flex-1 p-10">
      <h1 class="text-2xl font-bold text-slate-800 mb-6">系统设置</h1>
      <div class="bg-white rounded-3xl p-8 border max-w-2xl space-y-4">
        <label class="block">
          <span class="text-sm text-slate-500">系统名称</span>
          <input v-model="form.systemName" class="mt-1 w-full border rounded-xl px-4 py-2" />
        </label>
        <label class="block">
          <span class="text-sm text-slate-500">紧急联系电话</span>
          <input v-model="form.emergencyPhone" class="mt-1 w-full border rounded-xl px-4 py-2" />
        </label>
        <label class="flex items-center gap-3">
          <input v-model="form.autoDispatch" type="checkbox" />
          <span class="text-sm text-slate-700">启用自动派工</span>
        </label>
        <button class="bg-sky-600 text-white px-6 py-2 rounded-xl" @click="save">保存设置</button>
      </div>
    </main>
  </div>
</template>
