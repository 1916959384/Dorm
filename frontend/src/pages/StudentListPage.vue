<script setup>
import { computed, onMounted, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { request } from '../api'
import { clearAuth } from '../auth'

const router = useRouter()
const repairs = ref([])
const keyword = ref('')

const viewList = computed(() => {
  if (!keyword.value) {
    return repairs.value
  }
  return repairs.value.filter((x) => String(x.id).includes(keyword.value) || (x.description || '').includes(keyword.value))
})

function logout() {
  clearAuth()
  router.push('/login')
}

function statusClass(status) {
  if (status === 'PENDING_REVIEW' || status === 'PENDING_REPAIR') {
    return 'status-badge-yellow'
  }
  if (status === 'IN_PROGRESS') {
    return 'status-badge-blue'
  }
  return 'status-badge-green'
}

function stageText(status) {
  if (status === 'PENDING_REVIEW') {
    return '宿管待审批'
  }
  if (status === 'PENDING_REPAIR') {
    return '待派工'
  }
  if (status === 'IN_PROGRESS') {
    return '师傅处理中'
  }
  if (status === 'COMPLETED') {
    return '待评价'
  }
  return '流程结束'
}

function statusText(status) {
  if (status === 'PENDING_REVIEW') {
    return '待审核'
  }
  if (status === 'PENDING_REPAIR') {
    return '待派工'
  }
  if (status === 'IN_PROGRESS') {
    return '维修中'
  }
  if (status === 'COMPLETED') {
    return '已完成'
  }
  return '已评价'
}

async function reviewOne(item) {
  if (item.status !== 'COMPLETED') {
    return
  }
  const scoreText = window.prompt('请输入评分(1-5)', '5')
  if (!scoreText) {
    return
  }
  const score = Number(scoreText)
  const comment = window.prompt('请输入评价内容', '服务很好')
  try {
    await request('/student/repair/review', 'POST', {
      requestId: item.id,
      score,
      comment: comment || ''
    })
    repairs.value = await request('/student/repair/list')
    window.alert('评价成功')
  } catch (e) {
    window.alert(e.message || '评价失败')
  }
}

onMounted(async () => {
  try {
    repairs.value = await request('/student/repair/list')
  } catch (e) {
    if (String(e.message || '').includes('403')) {
      logout()
    }
  }
})
</script>

<template>
  <div class="bg-[#0f172a] text-slate-200 min-h-screen flex">
    <aside class="w-64 bg-[#020617] border-r border-slate-800 hidden md:flex flex-col">
      <div class="p-6">
        <div class="flex items-center gap-3 mb-8">
          <span class="iconify text-sky-400 text-3xl" data-icon="solar:buildings-bold-duotone"></span>
          <span class="font-bold text-lg text-white underline underline-offset-8 decoration-sky-500">我的记录</span>
        </div>
        <nav class="space-y-2">
          <RouterLink class="flex items-center gap-3 px-4 py-3 rounded-lg text-slate-400 hover:text-sky-400 hover:bg-slate-800/50 transition-all" to="/student/index">
            <span class="iconify text-xl" data-icon="solar:home-smile-angle-bold"></span>
            <span>首页概览</span>
          </RouterLink>
          <RouterLink class="flex items-center gap-3 px-4 py-3 rounded-lg text-slate-400 hover:text-sky-400 hover:bg-slate-800/50 transition-all" to="/student/repair">
            <span class="iconify text-xl" data-icon="solar:pen-new-square-bold"></span>
            <span>我要报修</span>
          </RouterLink>
          <RouterLink class="flex items-center gap-3 px-4 py-3 rounded-lg bg-sky-500/10 border-l-4 border-sky-500 text-sky-400" to="/student/list">
            <span class="iconify text-xl" data-icon="solar:clipboard-list-bold"></span>
            <span>我的报修</span>
          </RouterLink>
        </nav>
      </div>
    </aside>
    <main class="flex-1 p-8">
      <div class="max-w-6xl mx-auto">
        <div class="flex justify-between items-end mb-8">
          <div>
            <h1 class="text-3xl font-bold text-white mb-2">报修记录中心</h1>
            <p class="text-slate-500 italic">当前共有 {{ repairs.length }} 条记录，今日新增 {{ repairs.length > 0 ? 1 : 0 }} 条</p>
          </div>
          <div class="flex gap-4">
            <div class="relative">
              <input v-model="keyword" class="bg-slate-900 border border-slate-700 rounded-xl px-4 py-2 pl-10 text-sm focus:outline-none focus:border-sky-500 transition-colors" placeholder="搜索报修单号..." type="text" />
              <span class="iconify absolute left-3 top-2.5 text-slate-500" data-icon="solar:magnifer-bold"></span>
            </div>
          </div>
        </div>
        <div class="bg-slate-900/40 border border-slate-800 rounded-2xl overflow-hidden shadow-xl">
          <table class="w-full text-left">
            <thead>
              <tr class="bg-slate-800/50 text-slate-400 text-xs uppercase tracking-wider">
                <th class="px-6 py-4 font-semibold">报修编号</th>
                <th class="px-6 py-4 font-semibold">位置/类型</th>
                <th class="px-6 py-4 font-semibold">报修时间</th>
                <th class="px-6 py-4 font-semibold">当前状态</th>
                <th class="px-6 py-4 font-semibold">当前环节</th>
                <th class="px-6 py-4 font-semibold">操作</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-slate-800">
              <tr v-for="item in viewList" :key="item.id">
                <td class="px-6 py-5 font-mono text-sky-400">{{ item.id }}</td>
                <td class="px-6 py-5">
                  <div class="font-medium">宿舍 {{ item.dormId }}</div>
                  <div class="text-[10px] text-slate-500">{{ item.repairType }} | {{ item.description }}</div>
                </td>
                <td class="px-6 py-5 text-sm text-slate-400">{{ item.createTime || '--' }}</td>
                <td class="px-6 py-5">
                  <span :class="`px-3 py-1 text-xs rounded-full ${statusClass(item.status)}`">{{ statusText(item.status) }}</span>
                </td>
                <td class="px-6 py-5">
                  <div class="flex items-center gap-2">
                    <span class="w-2 h-2 rounded-full bg-sky-500"></span>
                    <span class="text-xs text-slate-300">{{ stageText(item.status) }}</span>
                  </div>
                </td>
                <td class="px-6 py-5">
                  <button v-if="item.status === 'COMPLETED'" class="text-green-400 hover:underline text-sm font-medium" @click="reviewOne(item)">我的评价</button>
                  <button v-else class="text-sky-400 hover:underline text-sm font-medium">详情</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div class="mt-8 flex items-center justify-between text-slate-500 text-sm">
          <p>显示 1 到 {{ viewList.length }} 共 {{ repairs.length }} 条记录</p>
          <div class="flex gap-2">
            <button class="px-3 py-1 border border-slate-700 rounded hover:bg-slate-800">上一页</button>
            <button class="px-3 py-1 bg-sky-600 text-white rounded">1</button>
            <button class="px-3 py-1 border border-slate-700 rounded hover:bg-slate-800">2</button>
            <button class="px-3 py-1 border border-slate-700 rounded hover:bg-slate-800">3</button>
            <button class="px-3 py-1 border border-slate-700 rounded hover:bg-slate-800">下一页</button>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<style scoped>
.status-badge-yellow {
  background: rgba(234, 179, 8, 0.15);
  color: #eab308;
  border: 1px solid rgba(234, 179, 8, 0.3);
}

.status-badge-blue {
  background: rgba(14, 165, 233, 0.15);
  color: #0ea5e9;
  border: 1px solid rgba(14, 165, 233, 0.3);
}

.status-badge-green {
  background: rgba(34, 197, 94, 0.15);
  color: #22c55e;
  border: 1px solid rgba(34, 197, 94, 0.3);
}

tr:hover {
  background: rgba(14, 165, 233, 0.05);
}
</style>
