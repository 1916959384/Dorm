<script setup>
import { computed, onMounted, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { request } from '../api'
import { clearAuth, getUser } from '../auth'

const router = useRouter()
const user = ref(getUser())
const repairs = ref([])

const totalCount = computed(() => repairs.value.length)
const processingCount = computed(() => repairs.value.filter((x) => ['PENDING_REVIEW', 'PENDING_REPAIR', 'IN_PROGRESS'].includes(x.status)).length)
const doneCount = computed(() => repairs.value.filter((x) => ['COMPLETED', 'REVIEWED'].includes(x.status)).length)
const latest = computed(() => (repairs.value.length > 0 ? repairs.value[0] : null))

function logout() {
  clearAuth()
  router.push('/login')
}

function stageClass(name) {
  const status = latest.value?.status || 'PENDING_REVIEW'
  const rank = {
    PENDING_REVIEW: 2,
    PENDING_REPAIR: 3,
    IN_PROGRESS: 4,
    COMPLETED: 5,
    REVIEWED: 5
  }[status] || 2
  const stage = { submit: 1, audit: 2, assign: 3, handle: 4, review: 5 }[name]
  return stage <= rank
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
    <aside class="w-64 bg-[#020617] border-r border-slate-800 flex flex-col">
      <div class="p-6">
        <div class="flex items-center gap-3 mb-8">
          <span class="iconify text-sky-400 text-3xl" data-icon="solar:buildings-bold-duotone"></span>
          <span class="font-bold text-lg tracking-tight text-white line-clamp-1">宿舍报修系统</span>
        </div>
        <nav class="space-y-2">
          <RouterLink class="flex items-center gap-3 px-4 py-3 rounded-lg sidebar-item-active" to="/student/index">
            <span class="iconify text-xl" data-icon="solar:home-smile-angle-bold"></span>
            <span>首页概览</span>
          </RouterLink>
          <RouterLink class="flex items-center gap-3 px-4 py-3 rounded-lg text-slate-400 hover:text-sky-400 hover:bg-slate-800/50 transition-all" to="/student/repair">
            <span class="iconify text-xl" data-icon="solar:pen-new-square-bold"></span>
            <span>我要报修</span>
          </RouterLink>
          <RouterLink class="flex items-center gap-3 px-4 py-3 rounded-lg text-slate-400 hover:text-sky-400 hover:bg-slate-800/50 transition-all" to="/student/list">
            <span class="iconify text-xl" data-icon="solar:clipboard-list-bold"></span>
            <span>我的报修</span>
          </RouterLink>
          <RouterLink class="flex items-center gap-3 px-4 py-3 rounded-lg text-slate-400 hover:text-sky-400 hover:bg-slate-800/50 transition-all" to="/big-screen">
            <span class="iconify text-xl" data-icon="solar:chart-square-bold"></span>
            <span>数据看板</span>
          </RouterLink>
        </nav>
      </div>
      <div class="mt-auto p-6 border-t border-slate-800">
        <div class="flex items-center gap-3">
          <div class="w-10 h-10 rounded-full bg-sky-500/20 border border-sky-500/50 flex items-center justify-center text-sky-400 font-bold">{{ (user?.username || '同').slice(0, 1) }}</div>
          <div>
            <p class="text-sm font-medium text-white">{{ user?.username || '张同学' }}</p>
            <p class="text-xs text-slate-500">{{ user?.userId || '' }}</p>
          </div>
        </div>
      </div>
    </aside>
    <main class="flex-1 overflow-y-auto bg-slate-900/30">
      <header class="h-16 border-b border-slate-800 bg-[#020617]/50 backdrop-blur flex items-center justify-between px-8 sticky top-0 z-10">
        <div class="flex items-center gap-2 text-slate-400 text-sm">
          <span>学生端</span>
          <span class="iconify" data-icon="iconamoon:arrow-right-2-light"></span>
          <span class="text-slate-200">首页概览</span>
        </div>
        <div class="flex items-center gap-6">
          <div class="text-sm text-slate-500">2026年03月07日 星期六</div>
          <button class="relative text-slate-400 hover:text-white">
            <span class="iconify text-2xl" data-icon="solar:bell-bing-bold"></span>
            <span class="absolute top-0 right-0 w-2 h-2 bg-red-500 rounded-full border-2 border-[#020617]"></span>
          </button>
          <button class="text-slate-400 hover:text-red-400 flex items-center gap-1 text-sm" @click="logout">
            <span class="iconify" data-icon="solar:logout-bold"></span>
            退出
          </button>
        </div>
      </header>
      <div class="p-8 max-w-7xl mx-auto">
        <div class="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-8">
          <div class="lg:col-span-2 bg-gradient-to-br from-sky-600 to-blue-800 rounded-3xl p-8 relative overflow-hidden shadow-2xl shadow-sky-900/20">
            <div class="relative z-10">
              <h2 class="text-3xl font-bold text-white mb-2">你好, {{ user?.username || '张同学' }}!</h2>
              <p class="text-sky-100/80 mb-6">欢迎学习生活在工科大。如果遇到设施损坏，请及时报修。</p>
              <div class="flex gap-4">
                <RouterLink class="bg-white text-blue-700 px-6 py-2.5 rounded-xl font-bold hover:bg-sky-50 transition-colors flex items-center gap-2" to="/student/repair">
                  <span class="iconify" data-icon="solar:add-circle-bold"></span>
                  发起新报修
                </RouterLink>
                <RouterLink class="bg-blue-900/30 backdrop-blur border border-white/20 text-white px-6 py-2.5 rounded-xl font-bold hover:bg-blue-900/50 transition-colors" to="/student/list">
                  查看进度
                </RouterLink>
              </div>
            </div>
            <span class="iconify absolute -right-8 -bottom-8 text-white/10 text-[180px] rotate-12" data-icon="solar:buildings-bold"></span>
          </div>
          <div class="tech-card rounded-3xl p-6">
            <div class="flex justify-between items-center mb-4">
              <h3 class="font-bold flex items-center gap-2">
                <span class="iconify text-yellow-400 text-xl" data-icon="solar:notification-lines-remove-bold"></span>
                系统公告
              </h3>
              <a class="text-sky-400 text-xs hover:underline" href="#">全部</a>
            </div>
            <ul class="space-y-4">
              <li class="border-b border-slate-800 pb-3">
                <p class="text-sm font-medium line-clamp-1">关于3月8日电力检修的通知</p>
                <span class="text-[10px] text-slate-500">2026-03-07 10:00</span>
              </li>
              <li class="border-b border-slate-800 pb-3">
                <p class="text-sm font-medium line-clamp-1">宿舍保修系统2.0版本正式上线</p>
                <span class="text-[10px] text-slate-500">2026-03-01 09:00</span>
              </li>
              <li>
                <p class="text-sm font-medium line-clamp-1">网络中心：1号楼光纤维护完毕</p>
                <span class="text-[10px] text-slate-500">2026-02-28 15:30</span>
              </li>
            </ul>
          </div>
        </div>
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
          <div class="tech-card rounded-2xl p-6 flex items-center gap-4">
            <div class="w-12 h-12 bg-sky-500/20 rounded-xl flex items-center justify-center text-sky-400">
              <span class="iconify text-2xl" data-icon="solar:file-text-bold"></span>
            </div>
            <div>
              <p class="text-slate-500 text-sm">累计报修</p>
              <h4 class="text-2xl font-bold">{{ totalCount }}</h4>
            </div>
          </div>
          <div class="tech-card rounded-2xl p-6 flex items-center gap-4">
            <div class="w-12 h-12 bg-yellow-500/20 rounded-xl flex items-center justify-center text-yellow-500">
              <span class="iconify text-2xl" data-icon="solar:clock-circle-bold"></span>
            </div>
            <div>
              <p class="text-slate-500 text-sm">处理中</p>
              <h4 class="text-2xl font-bold">{{ processingCount }}</h4>
            </div>
          </div>
          <div class="tech-card rounded-2xl p-6 flex items-center gap-4">
            <div class="w-12 h-12 bg-green-500/20 rounded-xl flex items-center justify-center text-green-500">
              <span class="iconify text-2xl" data-icon="solar:check-circle-bold"></span>
            </div>
            <div>
              <p class="text-slate-500 text-sm">已完成</p>
              <h4 class="text-2xl font-bold">{{ doneCount }}</h4>
            </div>
          </div>
          <div class="tech-card rounded-2xl p-6 flex items-center gap-4">
            <div class="w-12 h-12 bg-red-500/20 rounded-xl flex items-center justify-center text-red-500">
              <span class="iconify text-2xl" data-icon="solar:star-bold"></span>
            </div>
            <div>
              <p class="text-slate-500 text-sm">平均评分</p>
              <h4 class="text-2xl font-bold">5.0</h4>
            </div>
          </div>
        </div>
        <div class="tech-card rounded-3xl p-8 mb-8">
          <div class="flex justify-between items-center mb-8">
            <h3 class="text-xl font-bold flex items-center gap-2">
              <span class="iconify text-sky-400" data-icon="solar:map-point-wave-bold"></span>
              实时进度跟进
            </h3>
            <span class="text-sky-400 text-sm">单号：{{ latest?.id || '--' }}</span>
          </div>
          <div class="relative px-10">
            <div class="absolute left-10 right-10 top-5 h-1 bg-slate-800"></div>
            <div class="relative z-10 flex justify-between">
              <div class="flex flex-col items-center gap-2">
                <div :class="stageClass('submit') ? 'w-10 h-10 rounded-full bg-sky-500 flex items-center justify-center shadow-lg shadow-sky-500/50' : 'w-10 h-10 rounded-full bg-slate-800 border-2 border-slate-700 flex items-center justify-center text-slate-600'">
                  <span class="iconify text-white" data-icon="solar:check-read-bold"></span>
                </div>
                <span :class="stageClass('submit') ? 'text-xs font-bold text-sky-400' : 'text-xs font-bold text-slate-600'">已提交</span>
              </div>
              <div class="flex flex-col items-center gap-2">
                <div :class="stageClass('audit') ? 'w-10 h-10 rounded-full bg-sky-500 flex items-center justify-center shadow-lg shadow-sky-500/50' : 'w-10 h-10 rounded-full bg-slate-800 border-2 border-slate-700 flex items-center justify-center text-slate-600'">
                  <span class="iconify text-white" data-icon="solar:user-rounded-bold"></span>
                </div>
                <span :class="stageClass('audit') ? 'text-xs font-bold text-sky-400' : 'text-xs font-bold text-slate-600'">宿管审核</span>
              </div>
              <div class="flex flex-col items-center gap-2">
                <div :class="stageClass('assign') ? 'w-10 h-10 rounded-full bg-sky-500 flex items-center justify-center shadow-lg shadow-sky-500/50' : 'w-10 h-10 rounded-full bg-slate-800 border-2 border-slate-700 flex items-center justify-center text-slate-600'">
                  <span class="iconify text-white" data-icon="solar:tools-bold"></span>
                </div>
                <span :class="stageClass('assign') ? 'text-xs font-bold text-sky-400' : 'text-xs font-bold text-slate-600'">维修派工</span>
              </div>
              <div class="flex flex-col items-center gap-2">
                <div :class="stageClass('handle') ? 'w-10 h-10 rounded-full bg-sky-500 flex items-center justify-center shadow-lg shadow-sky-500/50' : 'w-10 h-10 rounded-full bg-slate-800 border-2 border-slate-700 flex items-center justify-center text-slate-600'">
                  <span class="iconify text-white" data-icon="solar:reorder-bold"></span>
                </div>
                <span :class="stageClass('handle') ? 'text-xs font-bold text-sky-400' : 'text-xs font-bold text-slate-600'">维修处理</span>
              </div>
              <div class="flex flex-col items-center gap-2">
                <div :class="stageClass('review') ? 'w-10 h-10 rounded-full bg-sky-500 flex items-center justify-center shadow-lg shadow-sky-500/50' : 'w-10 h-10 rounded-full bg-slate-800 border-2 border-slate-700 flex items-center justify-center text-slate-600'">
                  <span class="iconify text-white" data-icon="solar:plain-bold"></span>
                </div>
                <span :class="stageClass('review') ? 'text-xs font-bold text-sky-400' : 'text-xs font-bold text-slate-600'">待评价</span>
              </div>
            </div>
          </div>
        </div>
        <footer class="text-center text-slate-600 text-xs py-4">山西工程科技职业大学 后勤保障部 版权所有 © 2026</footer>
      </div>
    </main>
  </div>
</template>

<style scoped>
.sidebar-item-active {
  background: linear-gradient(90deg, rgba(14, 165, 233, 0.2) 0%, rgba(14, 165, 233, 0) 100%);
  border-left: 4px solid #0ea5e9;
  color: #0ea5e9;
}

.tech-card {
  background: rgba(30, 41, 59, 0.5);
  border: 1px solid rgba(14, 165, 233, 0.1);
  transition: all 0.3s ease;
}

.tech-card:hover {
  border-color: rgba(14, 165, 233, 0.4);
  transform: translateY(-5px);
  box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.3);
}
</style>
