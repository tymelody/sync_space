<template>
  <div class="page-container">
    <div class="cinema-header">
      <h2 class="section-title">同步影院</h2>
      <el-button type="primary" round @click="showCreate = true">创建房间</el-button>
    </div>

    <div class="search-bar" role="search">
      <input
        v-model="searchKeyword"
        class="search-input"
        type="text"
        placeholder="搜索房间号..."
        @keyup.enter="searchByCode"
      />
      <button class="search-btn" type="button" aria-label="搜索" @click="searchByCode">
        <el-icon><Search /></el-icon>
      </button>
    </div>

    <div class="room-grid" v-loading="loading">
      <div v-for="room in rooms" :key="room.id" class="room-card" @click="joinRoom(room)">
        <div class="room-cover">
          <div class="room-status" :class="{ active: room.status === 1 }">
            {{ room.status === 1 ? '进行中' : '已结束' }}
          </div>
          <div class="room-members">👥 {{ room.memberCount }}/{{ room.maxMembers }}</div>
        </div>
        <div class="room-info">
          <h3 class="room-title">{{ room.title }}</h3>
          <p class="room-media">{{ room.mediaTitle || '未设置片源' }}</p>
          <div class="room-host">
            <el-avatar :src="room.hostAvatar" :size="24" />
            <span>{{ room.hostNickname }}</span>
            <el-icon v-if="room.hasPassword" class="lock-icon"><Lock /></el-icon>
          </div>
        </div>
      </div>
    </div>

    <el-empty v-if="!loading && rooms.length === 0" description="暂无房间，创建一个吧~" />

    <el-dialog v-model="showCreate" title="创建房间" width="480px">
      <el-form :model="createForm" label-position="top">
        <el-form-item label="房间名称">
          <el-input v-model="createForm.title" placeholder="给你的房间起个名字" />
        </el-form-item>
        <el-form-item label="视频链接">
          <el-input v-model="createForm.mediaUrl" placeholder="粘贴视频URL (MP4)" />
        </el-form-item>
        <el-form-item label="视频标题">
          <el-input v-model="createForm.mediaTitle" placeholder="视频名称 (选填)" />
        </el-form-item>
        <el-form-item label="房间密码 (选填)">
          <el-input v-model="createForm.password" placeholder="不设置则为公开房间" show-password />
        </el-form-item>
        <el-form-item label="最大人数">
          <el-input-number v-model="createForm.maxMembers" :min="2" :max="50" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreate = false">取消</el-button>
        <el-button type="primary" @click="handleCreate" :loading="creating">创建</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showPassword" title="输入房间密码" width="360px">
      <el-input v-model="passwordInput" placeholder="请输入密码" show-password @keyup.enter="confirmJoin" />
      <template #footer>
        <el-button @click="showPassword = false">取消</el-button>
        <el-button type="primary" @click="confirmJoin">加入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { roomApi } from '../api/room'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import { Lock, Search } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const rooms = ref([])
const loading = ref(true)
const showCreate = ref(false)
const creating = ref(false)
const searchKeyword = ref('')
const showPassword = ref(false)
const passwordInput = ref('')
const pendingRoom = ref(null)

const createForm = reactive({
  title: '',
  mediaUrl: '',
  mediaTitle: '',
  password: '',
  maxMembers: 20
})

async function fetchRooms() {
  const res = await roomApi.list({ page: 1, size: 50, status: 1 })
  rooms.value = res.data.records || []
}

async function handleCreate() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再创建房间')
    router.push('/login')
    return
  }

  if (!createForm.title.trim()) {
    ElMessage.warning('请输入房间名称')
    return
  }
  creating.value = true
  try {
    const res = await roomApi.create(createForm)
    ElMessage.success('房间创建成功！')
    showCreate.value = false
    router.push(`/room/${res.data.id}`)
  } catch (e) {
    // error toast is handled by axios interceptor
  } finally {
    creating.value = false
  }
}

function joinRoom(room) {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }

  if (room.status === 0) {
    ElMessage.warning('房间已关闭')
    return
  }

  if (room.hasPassword) {
    pendingRoom.value = room
    passwordInput.value = ''
    showPassword.value = true
  } else {
    doJoin(room.id, null)
  }
}

async function confirmJoin() {
  if (pendingRoom.value) {
    await doJoin(pendingRoom.value.id, passwordInput.value)
    showPassword.value = false
  }
}

async function doJoin(roomId, password) {
  try {
    await roomApi.join(roomId, password)
    router.push(`/room/${roomId}`)
  } catch (e) {
    // handled by interceptor
  }
}

async function searchByCode() {
  const code = searchKeyword.value?.trim().toUpperCase()
  if (!code) {
    ElMessage.warning('请输入房间号')
    return
  }
  loading.value = true
  try {
    const res = await roomApi.getByCode(code)
    joinRoom(res.data)
  } catch {
    // interceptor shows error
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await fetchRooms()
  loading.value = false
})
</script>

<style scoped>
.cinema-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
}

.search-bar {
  margin-bottom: 24px;
  width: 100%;
  max-width: 640px;
  min-height: 56px;
  padding: 8px 12px 8px 18px;
  border: 2px solid transparent;
  border-radius: 999px;
  background: #ededf0;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: background-color 0.2s ease, border-color 0.2s ease;
}

.search-bar:hover,
.search-bar:focus-within {
  background: #ffffff;
  border-color: var(--primary);
}

.search-input {
  flex: 1;
  border: 0;
  background: transparent;
  outline: none;
  color: #1f2937;
  font-size: 14px;
}

.search-input::placeholder {
  color: #4b5563;
}

.search-btn {
  width: 44px;
  height: 44px;
  border: 0;
  outline: none;
  border-radius: 999px;
  background-color: rgba(46, 147, 255, 1);
  color: #ffffff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
}

.search-btn:focus,
.search-btn:focus-visible {
  outline: none;
  box-shadow: none;
}

.search-btn:hover {
  background-color: rgba(46, 147, 255, 1);
}

.room-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.room-card {
  background: var(--card-bg);
  border-radius: var(--radius);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: var(--shadow);
}

.room-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-hover);
}

.room-cover {
  height: 140px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 12px;
}

.room-status {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

.room-status.active {
  background: rgba(52, 211, 153, 0.8);
}

.room-members {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

.room-info {
  padding: 16px;
}

.room-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 6px;
}

.room-media {
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 12px;
}

.room-host {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--text-secondary);
}

.lock-icon {
  margin-left: auto;
  color: var(--text-light);
}
</style>
