<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { request } from '../api'
import { routeByRole, saveAuth } from '../auth'

const router = useRouter()
const form = reactive({
  username: '',
  password: '',
  role: 'student'
})

const roleMap = {
  student: 'STUDENT',
  admin: 'DORM_MANAGER',
  worker: 'REPAIRMAN',
  manager: 'ADMIN'
}

async function login() {
  try {
    const data = await request('/auth/login', 'POST', {
      username: form.username,
      password: form.password
    })
    const expectedRole = roleMap[form.role]
    if (expectedRole !== data.role) {
      window.alert('当前登录身份与账号角色不匹配')
      return
    }
    saveAuth(data)
    router.push(routeByRole(data.role))
  } catch (e) {
    window.alert(e.message || '登录失败')
  }
}
</script>

<template>
  <div class="bg-animate min-h-screen flex items-center justify-center font-sans">
    <div class="glass p-10 rounded-3xl w-full max-w-md transition-all hover:scale-[1.01]">
      <div class="text-center mb-10">
        <div class="flex justify-center mb-4">
          <span class="iconify text-sky-400 text-6xl" data-icon="material-symbols:app-settings-alt-rounded"></span>
        </div>
        <h1 class="text-white text-2xl font-bold tracking-widest">山西工程科技职业大学</h1>
        <p class="text-sky-400/80 text-sm mt-2 uppercase tracking-tighter">Dormitory Repair Management System</p>
      </div>
      <form class="space-y-6" @submit.prevent="login">
        <div class="relative">
          <span class="iconify absolute left-3 top-3 text-sky-400/60 text-xl" data-icon="ph:user-bold"></span>
          <input
            v-model="form.username"
            class="w-full bg-slate-900/50 border border-slate-700 rounded-xl py-3 pl-10 pr-4 text-white focus:outline-none glow-input transition-all"
            placeholder="学号/工号"
            required
            type="text"
          />
        </div>
        <div class="relative">
          <span class="iconify absolute left-3 top-3 text-sky-400/60 text-xl" data-icon="ph:lock-key-bold"></span>
          <input
            v-model="form.password"
            class="w-full bg-slate-900/50 border border-slate-700 rounded-xl py-3 pl-10 pr-4 text-white focus:outline-none glow-input transition-all"
            placeholder="个人密码"
            required
            type="password"
          />
        </div>
        <div class="grid grid-cols-4 gap-2 mb-4">
          <label class="cursor-pointer group">
            <input v-model="form.role" class="hidden peer" name="role" type="radio" value="student" />
            <div class="text-xs text-center py-2 rounded-lg border border-slate-700 text-slate-400 peer-checked:bg-sky-500 peer-checked:text-white peer-checked:border-sky-400 transition-all group-hover:border-sky-500">学生</div>
          </label>
          <label class="cursor-pointer group">
            <input v-model="form.role" class="hidden peer" name="role" type="radio" value="admin" />
            <div class="text-xs text-center py-2 rounded-lg border border-slate-700 text-slate-400 peer-checked:bg-sky-500 peer-checked:text-white peer-checked:border-sky-400 transition-all group-hover:border-sky-500">宿管</div>
          </label>
          <label class="cursor-pointer group">
            <input v-model="form.role" class="hidden peer" name="role" type="radio" value="worker" />
            <div class="text-xs text-center py-2 rounded-lg border border-slate-700 text-slate-400 peer-checked:bg-sky-500 peer-checked:text-white peer-checked:border-sky-400 transition-all group-hover:border-sky-500">维修员</div>
          </label>
          <label class="cursor-pointer group">
            <input v-model="form.role" class="hidden peer" name="role" type="radio" value="manager" />
            <div class="text-xs text-center py-2 rounded-lg border border-slate-700 text-slate-400 peer-checked:bg-sky-500 peer-checked:text-white peer-checked:border-sky-400 transition-all group-hover:border-sky-500">管理员</div>
          </label>
        </div>
        <button class="w-full bg-gradient-to-r from-sky-600 to-blue-700 hover:from-sky-500 hover:to-blue-600 text-white font-bold py-3 px-6 rounded-xl shadow-lg shadow-sky-900/20 transform active:scale-95 transition-all" type="submit">
          立即登录
        </button>
      </form>
      <div class="mt-8 pt-6 border-t border-slate-800 text-center text-slate-500 text-xs">
        © 2026 山西工程科技职业大学 信息中心<br />当前日期: 2026年03月07日
      </div>
    </div>
  </div>
</template>

<style scoped>
@keyframes flow {
  0% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0% 50%;
  }
}

.bg-animate {
  background: linear-gradient(-45deg, #0f172a, #1e293b, #0ea5e9, #020617);
  background-size: 400% 400%;
  animation: flow 15s ease infinite;
}

.glass {
  background: rgba(15, 23, 42, 0.8);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(14, 165, 233, 0.3);
  box-shadow: 0 0 20px rgba(14, 165, 233, 0.2);
}

.glow-input:focus {
  box-shadow: 0 0 15px rgba(14, 165, 233, 0.5);
  border-color: #0ea5e9;
}
</style>
