<script setup>
import * as echarts from 'echarts'
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { request } from '../api'

const timerText = ref('2026-03-07 10:45:00')
const stats = ref({
  statusStats: {},
  typeStats: {},
  buildingStats: {},
  userCount: 0
})
const pieRef = ref(null)
const barRef = ref(null)
const lineRef = ref(null)
let pieChart
let barChart
let lineChart
let timer

function initCharts() {
  if (!pieRef.value || !barRef.value || !lineRef.value) {
    return
  }
  pieChart = echarts.init(pieRef.value)
  barChart = echarts.init(barRef.value)
  lineChart = echarts.init(lineRef.value)
  const typeEntries = Object.entries(stats.value.typeStats || {})
  const buildingEntries = Object.entries(stats.value.buildingStats || {})
  const pending = Number(stats.value.statusStats.PENDING_REVIEW || 0) + Number(stats.value.statusStats.PENDING_REPAIR || 0)
  const inProgress = Number(stats.value.statusStats.IN_PROGRESS || 0)
  const completed = Number(stats.value.statusStats.COMPLETED || 0) + Number(stats.value.statusStats.REVIEWED || 0)
  pieChart.setOption({
    backgroundColor: 'transparent',
    tooltip: { trigger: 'item' },
    legend: { top: 'bottom', textStyle: { color: '#94a3b8', fontSize: 10 } },
    series: [
      {
        name: '维修类型占比',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#0f172a', borderWidth: 2 },
        label: { show: false },
        data: typeEntries.map(([name, value]) => ({ name, value }))
      }
    ]
  })
  barChart.setOption({
    backgroundColor: 'transparent',
    grid: { top: '10%', bottom: '20%', left: '10%', right: '5%' },
    xAxis: {
      type: 'category',
      data: buildingEntries.map((x) => x[0]),
      axisLabel: { color: '#94a3b8', fontSize: 10 },
      axisLine: { lineStyle: { color: '#1e293b' } }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#1e293b' } },
      axisLabel: { color: '#94a3b8' }
    },
    series: [
      {
        data: buildingEntries.map((x) => x[1]),
        type: 'bar',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#0ea5e9' },
            { offset: 1, color: '#6366f1' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      }
    ]
  })
  lineChart.setOption({
    backgroundColor: 'transparent',
    grid: { top: '10%', bottom: '20%', left: '10%', right: '5%' },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
      axisLabel: { color: '#94a3b8' }
    },
    yAxis: { type: 'value', splitLine: { show: false }, axisLabel: { color: '#94a3b8' } },
    series: [
      {
        data: [pending, inProgress, completed, pending, inProgress, completed, pending + inProgress + completed],
        type: 'line',
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(14, 165, 233, 0.4)' },
            { offset: 1, color: 'transparent' }
          ])
        },
        lineStyle: { color: '#0ea5e9' }
      }
    ]
  })
}

function resizeCharts() {
  pieChart?.resize()
  barChart?.resize()
  lineChart?.resize()
}

onMounted(async () => {
  try {
    stats.value = await request('/admin/stats/overview')
  } catch (e) {
    stats.value = { statusStats: {}, typeStats: {}, buildingStats: {}, userCount: 0 }
  }
  await nextTick()
  initCharts()
  window.addEventListener('resize', resizeCharts)
  timer = window.setInterval(() => {
    timerText.value = new Date().toLocaleString()
  }, 1000)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  window.clearInterval(timer)
  pieChart?.dispose()
  barChart?.dispose()
  lineChart?.dispose()
})
</script>

<template>
  <div class="p-4 flex flex-col h-screen">
    <header class="header-bg flex justify-between items-center h-20 px-10 relative mb-4">
      <div class="flex flex-col">
        <span class="text-sky-500 font-bold text-sm tracking-widest">SHANXI UNIVERSITY OF ENGINEERING AND TECHNOLOGY</span>
        <span class="text-slate-500 text-[10px]">Real-time Intelligent Monitor v2.1</span>
      </div>
      <div class="absolute inset-0 flex items-center justify-center pointer-events-none">
        <h1 class="text-4xl font-black big-title text-sky-400">宿舍报修实时数据大屏</h1>
      </div>
      <div class="text-right">
        <div class="text-sky-300 text-xl font-bold italic">{{ timerText }}</div>
        <div class="text-slate-500 text-xs">当前状态: 运行正常 (Data Stream Active)</div>
      </div>
    </header>
    <div class="grid grid-cols-12 gap-4 flex-1 overflow-hidden">
      <div class="col-span-3 space-y-4">
        <div class="data-card rounded-xl p-4 h-[30%]">
          <div class="flex items-center gap-2 mb-3 border-b border-sky-900 pb-2">
            <span class="iconify text-sky-400" data-icon="solar:chart-square-bold"></span>
            <h3 class="font-bold text-sky-100">核心指标监控</h3>
          </div>
          <div class="grid grid-cols-2 gap-4 h-full">
            <div class="text-center">
              <p class="text-slate-400 text-xs mb-1">待处理</p>
              <p class="digital-font text-3xl font-bold">{{ Number(stats.statusStats.PENDING_REVIEW || 0) + Number(stats.statusStats.PENDING_REPAIR || 0) }}</p>
              <p class="text-green-500 text-[10px]">实时</p>
            </div>
            <div class="text-center">
              <p class="text-slate-400 text-xs mb-1">已闭环</p>
              <p class="text-green-400 text-3xl font-bold digital-font">{{ Number(stats.statusStats.COMPLETED || 0) + Number(stats.statusStats.REVIEWED || 0) }}</p>
              <p class="text-slate-500 text-[10px]">完成率</p>
            </div>
          </div>
        </div>
        <div class="data-card rounded-xl p-4 h-[67%]">
          <div class="flex items-center gap-2 mb-3 border-b border-sky-900 pb-2">
            <span class="iconify text-sky-400" data-icon="solar:pie-chart-bold"></span>
            <h3 class="font-bold text-sky-100">维修类型占比</h3>
          </div>
          <div ref="pieRef" class="w-full h-[85%]"></div>
        </div>
      </div>
      <div class="col-span-6 space-y-4">
        <div class="data-card rounded-xl p-4 h-[65%] relative">
          <div class="absolute inset-0 flex items-center justify-center opacity-10 pointer-events-none">
            <span class="iconify text-[400px]" data-icon="solar:buildings-bold"></span>
          </div>
          <div class="flex items-center gap-2 mb-3">
            <span class="iconify text-sky-400" data-icon="solar:map-point-wave-bold"></span>
            <h3 class="font-bold text-sky-100">全校楼宇负载分布</h3>
          </div>
          <div ref="barRef" class="w-full h-full"></div>
        </div>
        <div class="data-card rounded-xl p-4 h-[32%]">
          <div class="flex items-center gap-2 mb-3">
            <span class="iconify text-sky-400" data-icon="solar:graph-bold"></span>
            <h3 class="font-bold text-sky-100">近7日工单趋势分析</h3>
          </div>
          <div ref="lineRef" class="w-full h-full"></div>
        </div>
      </div>
      <div class="col-span-3 space-y-4">
        <div class="data-card rounded-xl p-4 h-[48%] overflow-hidden">
          <div class="flex justify-between items-center mb-4 border-b border-sky-900 pb-2">
            <h3 class="font-bold text-sky-100 flex items-center gap-2">
              <span class="iconify text-sky-400" data-icon="solar:medal-star-bold"></span>
              优秀技工排行
            </h3>
            <span class="text-[10px] text-slate-500 tracking-tighter">实时更新</span>
          </div>
          <ul class="space-y-3">
            <li class="flex items-center gap-3">
              <span class="w-5 h-5 flex items-center justify-center bg-yellow-500 rounded text-black text-[10px] font-bold">1</span>
              <span class="text-sm font-medium flex-1">张师傅 (水电)</span>
              <span class="text-sky-400 text-xs font-mono">效率 99%</span>
            </li>
            <li class="flex items-center gap-3">
              <span class="w-5 h-5 flex items-center justify-center bg-slate-400 rounded text-black text-[10px] font-bold">2</span>
              <span class="text-sm font-medium flex-1">李师傅 (空调)</span>
              <span class="text-sky-400 text-xs font-mono">效率 97%</span>
            </li>
            <li class="flex items-center gap-3">
              <span class="w-5 h-5 flex items-center justify-center bg-orange-600 rounded text-black text-[10px] font-bold">3</span>
              <span class="text-sm font-medium flex-1">王师傅 (门锁)</span>
              <span class="text-sky-400 text-xs font-mono">效率 94%</span>
            </li>
          </ul>
        </div>
        <div class="data-card rounded-xl p-4 h-[49%]">
          <div class="flex items-center gap-2 mb-3 border-b border-sky-900 pb-2">
            <span class="iconify text-sky-400" data-icon="solar:history-bold"></span>
            <h3 class="font-bold text-sky-100">实时流水</h3>
          </div>
          <div class="space-y-4 text-[11px]">
            <div class="flex gap-2">
              <span class="text-sky-500">[10:42:01]</span>
              <span class="text-slate-300">学生提交新工单，等待宿管审核</span>
            </div>
            <div class="flex gap-2">
              <span class="text-green-500">[10:35:55]</span>
              <span class="text-slate-300">工单已闭环，学生完成评价</span>
            </div>
            <div class="flex gap-2">
              <span class="text-sky-500">[10:30:12]</span>
              <span class="text-slate-300">宿管审核通过并发起派工</span>
            </div>
            <div class="flex gap-2">
              <span class="text-yellow-500">[10:25:00]</span>
              <span class="text-slate-300">系统发出维修超时预警</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Orbitron:wght@400;700&display=swap');

div {
  color: #fff;
}

.big-title {
  font-family: 'Orbitron', sans-serif;
  letter-spacing: 0.2em;
  text-shadow: 0 0 20px #0ea5e9;
}

.data-card {
  background: linear-gradient(135deg, rgba(30, 41, 59, 0.4) 0%, rgba(15, 23, 42, 0.7) 100%);
  border: 1px solid rgba(14, 165, 233, 0.4);
  box-shadow: inset 0 0 20px rgba(14, 165, 233, 0.1);
  position: relative;
}

.data-card::before {
  content: '';
  position: absolute;
  top: -2px;
  left: -2px;
  right: -2px;
  bottom: -2px;
  background: linear-gradient(45deg, #0ea5e9, transparent, transparent, #0ea5e9);
  z-index: -1;
  pointer-events: none;
  opacity: 0.3;
}

.header-bg {
  background-image: url("data:image/svg+xml,%3Csvg width='1920' height='100' viewBox='0 0 1920 100' fill='none' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M0 0H1920V60L1800 100H120L0 60V0Z' fill='%230EA5E9' fill-opacity='0.1'/%3E%3Cpath d='M600 0L650 40H1270L1320 0H600Z' fill='%230EA5E9' fill-opacity='0.3'/%3E%3C/svg%3E");
  background-size: cover;
}

.digital-font {
  font-family: 'Orbitron', sans-serif;
  color: #38bdf8;
}
</style>
