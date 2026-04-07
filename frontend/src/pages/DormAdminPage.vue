<script setup>
import { computed, onMounted, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { request } from '../api'
import { clearAuth } from '../auth'

const router = useRouter()
const repairs = ref([])
const repairmen = ref([])

const pendingReviews = computed(() => repairs.value.filter((x) => x.status === 'PENDING_REVIEW'))
const dispatchList = computed(() => repairs.value.filter((x) => x.status === 'PENDING_REPAIR' || x.status === 'IN_PROGRESS'))

function logout() {
  clearAuth()
  router.push('/login')
}

async function loadAll() {
  repairs.value = await request('/dorm-manager/repair/list')
  repairmen.value = await request('/dorm-manager/repairman/list')
}

async function audit(requestId, approved) {
  try {
    await request('/dorm-manager/repair/audit', 'POST', { requestId, approved })
    await loadAll()
  } catch (e) {
    window.alert(e.message || '审核失败')
  }
}

async function assign(item) {
  try {
    if (!repairmen.value[0]) {
      window.alert('暂无维修员账号')
      return
    }
    await request('/dorm-manager/repair/assign', 'POST', {
      requestId: item.id,
      repairmanId: repairmen.value[0].id
    })
    await loadAll()
  } catch (e) {
    window.alert(e.message || '派工失败')
  }
}

onMounted(async () => {
  try {
    await loadAll()
  } catch (e) {
    if (String(e.message || '').includes('403')) {
      logout()
    }
  }
})
</script>

<template>
  <div class="bg-[#f8fafc] flex min-h-screen">
    <aside class="w-64 bg-slate-900 text-white flex flex-col">
      <div class="p-6 border-b border-slate-800 flex items-center gap-2">
        <span class="iconify text-2xl text-sky-400" data-icon="solar:shield-user-bold"></span>
        <span class="font-bold">宿管工作站</span>
      </div>
      <nav class="flex-1 p-4 space-y-1">
        <div class="text-xs text-slate-500 px-4 py-2 uppercase font-bold tracking-widest">业务处理</div>
        <a class="flex items-center gap-3 px-4 py-3 bg-sky-600 rounded-xl text-white" href="#">
          <span class="iconify" data-icon="solar:check-square-bold"></span>
          审核报修
        </a>
        <a class="flex items-center gap-3 px-4 py-3 rounded-xl text-slate-400 hover:bg-slate-800 hover:text-white transition-all" href="#">
          <span class="iconify" data-icon="solar:user-speak-bold"></span>
          派工管理
        </a>
        <a class="flex items-center gap-3 px-4 py-3 rounded-xl text-slate-400 hover:bg-slate-800 hover:text-white transition-all" href="#">
          <span class="iconify" data-icon="solar:history-bold"></span>
          维修记录
        </a>
        <div class="text-xs text-slate-500 px-4 py-2 mt-6 uppercase font-bold tracking-widest">辅助工具</div>
        <RouterLink class="flex items-center gap-3 px-4 py-3 rounded-xl text-slate-400 hover:bg-slate-800 hover:text-white transition-all" to="/big-screen">
          <span class="iconify" data-icon="solar:chart-2-bold"></span>
          统计分析大屏
        </RouterLink>
      </nav>
      <div class="p-6 border-t border-slate-800 text-center">
        <button class="text-slate-500 hover:text-white text-sm flex items-center justify-center gap-2 w-full" @click="logout">
          <span class="iconify" data-icon="solar:exit-bold"></span>
          注销系统
        </button>
      </div>
    </aside>
    <main class="flex-1 flex flex-col">
      <header class="bg-white border-b h-16 flex items-center justify-between px-8 shadow-sm">
        <h2 class="text-lg font-bold text-slate-800">待审核报修单</h2>
        <div class="flex items-center gap-4">
          <span class="text-sm text-slate-500">当前区域：1号宿舍楼群</span>
          <div class="w-8 h-8 rounded-full bg-slate-100 flex items-center justify-center border border-slate-200">
            <span class="iconify text-slate-600" data-icon="solar:user-bold"></span>
          </div>
        </div>
      </header>
      <div class="p-8">
        <div class="bg-white rounded-2xl border border-slate-200 overflow-hidden shadow-sm">
          <div class="p-4 border-b bg-slate-50 flex gap-2">
            <button class="px-4 py-1.5 bg-white border border-slate-300 rounded-lg text-xs font-bold shadow-sm">全部列表</button>
            <button class="px-4 py-1.5 bg-sky-50 text-sky-600 border border-sky-100 rounded-lg text-xs font-bold">待我审核 ({{ pendingReviews.length }})</button>
          </div>
          <table class="w-full">
            <thead>
              <tr class="text-left text-slate-400 text-xs border-b">
                <th class="px-6 py-4">报修单号</th>
                <th class="px-6 py-4">申报人</th>
                <th class="px-6 py-4">宿舍楼</th>
                <th class="px-6 py-4">故障描述</th>
                <th class="px-6 py-4">紧急程度</th>
                <th class="px-6 py-4">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in pendingReviews" :key="item.id" class="border-b transition-colors hover:bg-slate-50">
                <td class="px-6 py-6 font-mono font-medium">{{ item.id }}</td>
                <td class="px-6 py-6">
                  <div class="text-sm font-bold">学生{{ item.studentId }}</div>
                  <div class="text-[10px] text-slate-400">{{ item.phone }}</div>
                </td>
                <td class="px-6 py-6 text-sm">宿舍 {{ item.dormId }}</td>
                <td class="px-6 py-6">
                  <span class="bg-blue-100 text-blue-700 px-2 py-0.5 rounded text-[10px] font-bold mr-2">{{ item.repairType }}</span>
                  <span class="text-sm text-slate-600">{{ item.description }}</span>
                </td>
                <td class="px-6 py-6">
                  <span class="flex items-center gap-1 text-orange-500">
                    <span class="iconify" data-icon="solar:fire-bold"></span>
                    <span class="text-xs font-bold">一般</span>
                  </span>
                </td>
                <td class="px-6 py-6">
                  <div class="flex gap-2 text-xs">
                    <button class="bg-emerald-500 hover:bg-emerald-600 text-white px-3 py-1.5 rounded-lg flex items-center gap-1 shadow-md shadow-emerald-100" @click="audit(item.id, true)">
                      <span class="iconify" data-icon="solar:check-read-bold"></span>
                      通过
                    </button>
                    <button class="bg-red-500 hover:bg-red-600 text-white px-3 py-1.5 rounded-lg flex items-center gap-1 shadow-md shadow-red-100" @click="audit(item.id, false)">
                      <span class="iconify" data-icon="solar:close-circle-bold"></span>
                      驳回
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div class="mt-10">
          <h3 class="text-lg font-bold text-slate-800 mb-4">进行中派工状态</h3>
          <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
            <div v-for="item in dispatchList" :key="`dispatch-${item.id}`" class="bg-white p-6 rounded-2xl border-l-4 border-l-sky-500 shadow-sm">
              <div class="flex justify-between items-start mb-4">
                <span class="px-2 py-0.5 bg-sky-100 text-sky-600 rounded text-[10px] font-bold">{{ item.repairType }}</span>
                <span class="text-xs text-slate-400 font-mono">{{ item.id }}</span>
              </div>
              <h4 class="font-bold text-slate-800 mb-1">{{ item.description }}</h4>
              <p class="text-xs text-slate-500 mb-4">地点：宿舍 {{ item.dormId }}</p>
              <div class="flex items-center justify-between border-t border-slate-100 pt-4">
                <div class="flex items-center gap-2">
                  <div class="w-8 h-8 rounded-full bg-slate-100 flex items-center justify-center text-xs font-bold text-slate-600">维</div>
                  <span class="text-xs font-bold">{{ repairmen[0]?.username || '未分配' }}</span>
                </div>
                <button v-if="item.status === 'PENDING_REPAIR'" class="text-xs text-sky-600 font-bold italic" @click="assign(item)">立即派工</button>
                <span v-else class="text-xs text-sky-600 font-bold italic">处理中...</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>
