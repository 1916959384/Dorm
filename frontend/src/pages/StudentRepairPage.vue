<script setup>
import { onMounted, reactive, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { request } from '../api'
import { clearAuth } from '../auth'

const router = useRouter()
const dormitoryList = ref([])
const form = reactive({
  dormId: '',
  repairType: '水电维修',
  phone: '',
  description: '',
  imageUrl: ''
})
const uploading = ref(false)
const dragOver = ref(false)

const typeMap = {
  水电维修: '水电',
  木工门锁: '门锁',
  空调家电: '空调',
  校园网络: '网络',
  其他: '其他'
}

function logout() {
  clearAuth()
  router.push('/login')
}

function resetForm() {
  form.repairType = '水电维修'
  form.phone = ''
  form.description = ''
  form.imageUrl = ''
  if (dormitoryList.value.length > 0) {
    form.dormId = dormitoryList.value[0].id
  }
}

function checkAndReadFile(file) {
  if (!file) {
    return
  }
  if (!file.type.startsWith('image/')) {
    window.alert('请上传图片文件')
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    window.alert('图片大小不能超过5MB')
    return
  }
  uploading.value = true
  const reader = new FileReader()
  reader.onload = () => {
    form.imageUrl = String(reader.result || '')
    uploading.value = false
  }
  reader.onerror = () => {
    uploading.value = false
    window.alert('读取图片失败')
  }
  reader.readAsDataURL(file)
}

function handleFileChange(event) {
  const file = event.target.files && event.target.files[0]
  checkAndReadFile(file)
}

function handleDrop(event) {
  dragOver.value = false
  const file = event.dataTransfer.files && event.dataTransfer.files[0]
  checkAndReadFile(file)
}

async function submitRepair() {
  try {
    await request('/student/repair/create', 'POST', {
      dormId: Number(form.dormId),
      repairType: typeMap[form.repairType] || '其他',
      description: form.description || '未填写详细描述',
      imageUrl: form.imageUrl,
      phone: form.phone
    })
    window.alert('报修提交成功！')
    router.push('/student/list')
  } catch (e) {
    window.alert(e.message || '提交失败')
  }
}

onMounted(async () => {
  try {
    const list = await request('/student/dormitory/list')
    dormitoryList.value = list
    if (list.length > 0) {
      form.dormId = list[0].id
    }
  } catch (e) {
    if (String(e.message || '').includes('403')) {
      logout()
    }
  }
})
</script>

<template>
  <div class="bg-[#0f172a] text-slate-200 min-h-screen flex">
    <aside class="w-64 bg-[#020617] border-r border-slate-800 flex flex-col hidden md:flex">
      <div class="p-6">
        <div class="flex items-center gap-3 mb-8">
          <span class="iconify text-sky-400 text-3xl" data-icon="solar:buildings-bold-duotone"></span>
          <span class="font-bold text-lg tracking-tight text-white line-clamp-1">宿舍报修系统</span>
        </div>
        <nav class="space-y-2">
          <RouterLink class="flex items-center gap-3 px-4 py-3 rounded-lg text-slate-400 hover:text-sky-400 hover:bg-slate-800/50 transition-all" to="/student/index">
            <span class="iconify text-xl" data-icon="solar:home-smile-angle-bold"></span>
            <span>首页概览</span>
          </RouterLink>
          <RouterLink class="flex items-center gap-3 px-4 py-3 rounded-lg sidebar-item-active bg-sky-500/10 border-l-4 border-sky-500 text-sky-400" to="/student/repair">
            <span class="iconify text-xl" data-icon="solar:pen-new-square-bold"></span>
            <span>我要报修</span>
          </RouterLink>
          <RouterLink class="flex items-center gap-3 px-4 py-3 rounded-lg text-slate-400 hover:text-sky-400 hover:bg-slate-800/50 transition-all" to="/student/list">
            <span class="iconify text-xl" data-icon="solar:clipboard-list-bold"></span>
            <span>我的报修</span>
          </RouterLink>
        </nav>
      </div>
    </aside>
    <main class="flex-1 overflow-y-auto">
      <header class="h-16 border-b border-slate-800 bg-[#020617]/50 backdrop-blur flex items-center justify-between px-8 sticky top-0 z-10">
        <div class="flex items-center gap-2 text-slate-400 text-sm">
          <span>学生端</span>
          <span class="iconify" data-icon="iconamoon:arrow-right-2-light"></span>
          <span class="text-slate-200">故障报修</span>
        </div>
        <div class="text-sm text-slate-500 font-mono cursor-pointer" @click="logout">2026-03-07 10:45:22</div>
      </header>
      <div class="p-8 max-w-4xl mx-auto">
        <div class="bg-slate-900/50 border border-slate-800 rounded-3xl p-8 shadow-2xl">
          <div class="flex items-center gap-4 mb-10 border-b border-slate-800 pb-6">
            <div class="w-14 h-14 bg-sky-500/20 rounded-2xl flex items-center justify-center text-sky-400">
              <span class="iconify text-3xl" data-icon="solar:shield-warning-bold"></span>
            </div>
            <div>
              <h1 class="text-2xl font-bold text-white">报修信息登记</h1>
              <p class="text-slate-500 text-sm">请详细填写报修内容，我们将尽快安排师傅上门。</p>
            </div>
          </div>
          <form class="space-y-8" @submit.prevent="submitRepair">
            <div class="grid grid-cols-1 md:grid-cols-2 gap-8">
              <div>
                <label class="block text-sm font-medium text-slate-400 mb-2">宿舍楼栋/房间</label>
                <select v-model="form.dormId" class="w-full tech-input rounded-xl px-4 py-3 appearance-none">
                  <option v-for="d in dormitoryList" :key="d.id" :value="d.id">{{ d.building }}{{ d.room }}室</option>
                </select>
              </div>
              <div>
                <label class="block text-sm font-medium text-slate-400 mb-2">联系电话</label>
                <input v-model="form.phone" class="w-full tech-input rounded-xl px-4 py-3" placeholder="留下手机号便于联系" required type="tel" />
              </div>
            </div>
            <div class="grid grid-cols-1 md:grid-cols-2 gap-8">
              <div>
                <label class="block text-sm font-medium text-slate-400 mb-2">维修类型</label>
                <select v-model="form.repairType" class="w-full tech-input rounded-xl px-4 py-3 appearance-none">
                  <option>水电维修</option>
                  <option>木工门锁</option>
                  <option>空调家电</option>
                  <option>校园网络</option>
                  <option>其他</option>
                </select>
              </div>
              <div>
                <label class="block text-sm font-medium text-slate-400 mb-2">故障图片URL</label>
                <input v-model="form.imageUrl" class="w-full tech-input rounded-xl px-4 py-3" placeholder="可粘贴图片链接（可为空）" type="text" />
              </div>
            </div>
            <div>
              <label class="block text-sm font-medium text-slate-400 mb-2">故障详细描述</label>
              <textarea v-model="form.description" class="w-full tech-input rounded-xl px-4 py-3" placeholder="请详细描述故障现象（选填，如：水龙头漏水、空调不制冷等）" rows="4"></textarea>
            </div>
            <div>
              <label class="block text-sm font-medium text-slate-400 mb-2">故障图片上传</label>
              <div
                :class="`border-2 border-dashed rounded-2xl p-10 flex flex-col items-center justify-center transition-all ${dragOver ? 'border-sky-500 bg-sky-500/10' : 'border-slate-700 hover:border-sky-500/50 hover:bg-sky-500/5'}`"
                @dragover.prevent="dragOver = true"
                @dragleave.prevent="dragOver = false"
                @drop.prevent="handleDrop"
              >
                <input class="hidden" type="file" accept="image/*" id="repair-upload-file" @change="handleFileChange" />
                <span class="iconify text-5xl text-slate-600 mb-4" data-icon="solar:camera-add-bold"></span>
                <p class="text-slate-500">拖拽图片到此处，或点击下方按钮选择图片</p>
                <p class="text-[10px] text-slate-600 mt-2">支持 JPG、PNG，不超过 5MB</p>
                <label class="mt-4 px-4 py-2 bg-slate-800 text-slate-200 rounded-lg cursor-pointer hover:bg-slate-700" for="repair-upload-file">
                  选择图片
                </label>
                <p v-if="uploading" class="text-xs text-sky-400 mt-3">图片读取中...</p>
                <p v-else-if="form.imageUrl" class="text-xs text-emerald-400 mt-3">图片已就绪，可直接提交</p>
              </div>
              <img v-if="form.imageUrl" :src="form.imageUrl" class="mt-4 max-h-48 rounded-xl border border-slate-700" />
            </div>
            <div class="flex items-center gap-2 text-sm text-yellow-500/80 bg-yellow-500/10 p-4 rounded-xl">
              <span class="iconify" data-icon="solar:info-circle-bold"></span>
              <p>温馨提示：夜间报修如遇紧急情况（如大面积漏水、断电），请直接拨打后勤紧急电话 0351-XXXXXXX</p>
            </div>
            <div class="flex gap-4 pt-6">
              <button class="flex-1 btn-gradient text-white font-bold py-4 rounded-xl transition-transform active:scale-95" type="submit">提交报修申请</button>
              <button class="px-8 border border-slate-700 hover:bg-slate-800 text-slate-400 rounded-xl font-bold transition-colors" type="button" @click="resetForm">重置</button>
            </div>
          </form>
        </div>
      </div>
    </main>
  </div>
</template>

<style scoped>
.tech-input {
  background: rgba(15, 23, 42, 0.6);
  border: 1px solid rgba(14, 165, 233, 0.2);
  color: white;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.tech-input:focus {
  border-color: #0ea5e9;
  background: rgba(15, 23, 42, 0.9);
  box-shadow: 0 0 15px rgba(14, 165, 233, 0.3);
  outline: none;
}

.btn-gradient {
  background: linear-gradient(135deg, #0ea5e9 0%, #2563eb 100%);
  box-shadow: 0 4px 15px rgba(37, 99, 235, 0.3);
}
</style>
