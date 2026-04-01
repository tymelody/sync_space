<template>
  <div class="rooms-page">
    <div class="bg-gradient-orbs">
      <div class="orb orb-1"></div>
      <div class="orb orb-2"></div>
      <div class="orb orb-3"></div>
    </div>

    <header class="glass-header">
      <div class="header-content">
        <button class="back-button" @click="$router.push('/')">
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
            <path d="M19 12H5M5 12L12 19M5 12L12 5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          <span>返回</span>
        </button>
        <h1 class="header-title">同步影院</h1>
        <button class="create-btn" @click="showCreateModal = true" v-if="authStore.isLoggedIn">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
            <path d="M12 5V19M5 12H19" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
          </svg>
          创建房间
        </button>
      </div>
    </header>

    <main class="main-content">
      <div class="rooms-hero glass-card">
        <div class="hero-content">
          <h2 class="hero-title">与朋友一起同步观影</h2>
          <p class="hero-subtitle">创建房间，邀请好友，一起观看同一部电影，享受同步的快乐</p>
        </div>
        <div class="hero-stats">
          <div class="stat-item">
            <span class="stat-value">{{ rooms.length }}</span>
            <span class="stat-label">正在直播</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">{{ totalViewers }}</span>
            <span class="stat-label">在线人数</span>
          </div>
        </div>
      </div>

      <div class="rooms-grid" v-if="rooms.length > 0">
        <div
          v-for="room in rooms"
          :key="room.id"
          class="room-card glass-card"
          @click="$router.push(`/room/${room.id}`)"
        >
          <div class="room-cover">
            <img :src="getRoomCover(room)" alt="" />
            <div class="room-status">
              <span class="live-badge" v-if="room.status === 'live'">
                <span class="live-dot"></span>
                直播中
              </span>
              <span class="idle-badge" v-else>空闲</span>
            </div>
            <div class="room-viewers">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                <path d="M17 21V19C17 17.9391 16.5786 16.9217 15.8284 16.1716C15.0783 15.4214 14.0609 15 13 15H5C3.93913 15 2.92172 15.4214 2.17157 16.1716C1.42143 16.9217 1 17.9391 1 19V21" stroke="currentColor" stroke-width="2"/>
                <circle cx="9" cy="7" r="4" stroke="currentColor" stroke-width="2"/>
              </svg>
              {{ room.viewerCount || 0 }}
            </div>
          </div>
          <div class="room-info">
            <h3 class="room-title">{{ room.title }}</h3>
            <div class="room-host">
              <img :src="room.host?.avatar || defaultAvatar" alt="" class="host-avatar"/>
              <span class="host-name">{{ room.host?.username || '未知用户' }}</span>
            </div>
            <div class="room-code-display">
              <span class="code-label">房间码</span>
              <span class="code-value">{{ room.roomCode }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="empty-state glass-card" v-else>
        <svg width="80" height="80" viewBox="0 0 24 24" fill="none">
          <path d="M14.752 11.168L7.5 4.71601V21.284L14.752 14.832H21.5V4.71601L14.752 11.168Z" stroke="currentColor" stroke-width="1.5"/>
        </svg>
        <p>暂无房间</p>
        <span class="empty-hint">成为第一个创建房间的人吧！</span>
      </div>
    </main>

    <div class="modal-overlay" v-if="showCreateModal" @click.self="showCreateModal = false">
      <div class="create-modal glass-card">
        <div class="modal-header">
          <h3>创建房间</h3>
          <button class="close-btn" @click="showCreateModal = false">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
              <path d="M18 6L6 18M6 6L18 18" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            </svg>
          </button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>房间名称</label>
            <input type="text" v-model="newRoom.title" placeholder="给房间起个名字" />
          </div>
          <div class="form-group">
            <label>媒体链接</label>
            <input type="text" v-model="newRoom.mediaUrl" placeholder="输入视频URL" />
          </div>
          <div class="form-group">
            <label>房间类型</label>
            <div class="type-options">
              <button
                v-for="type in roomTypes"
                :key="type.value"
                class="type-btn"
                :class="{ active: newRoom.type === type.value }"
                @click="newRoom.type = type.value"
              >
                {{ type.label }}
              </button>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="cancel-btn" @click="showCreateModal = false">取消</button>
          <button class="confirm-btn" @click="handleCreateRoom" :disabled="!newRoom.title">创建</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { roomApi } from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

const rooms = ref([])
const showCreateModal = ref(false)
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'

const newRoom = ref({
  title: '',
  mediaUrl: '',
  type: 'movie'
})

const roomTypes = [
  { value: 'movie', label: '电影' },
  { value: 'tv', label: '电视剧' },
  { value: 'anime', label: '动漫' },
  { value: 'other', label: '其他' }
]

const totalViewers = computed(() => {
  return rooms.value.reduce((sum, room) => sum + (room.viewerCount || 0), 0)
})

function getRoomCover(room) {
  if (room.coverUrl) return room.coverUrl
  return 'https://picsum.photos/400/225?random=room' + room.id
}

async function loadRooms() {
  try {
    const response = await roomApi.getRoomList()
    if (response.data.code === 200) {
      rooms.value = response.data.data.records || []
    }
  } catch (error) {
    console.error('加载房间失败', error)
  }
}

async function handleCreateRoom() {
  if (!newRoom.value.title.trim()) {
    ElMessage.warning('请输入房间名称')
    return
  }

  try {
    const response = await roomApi.createRoom(newRoom.value)
    if (response.data.code === 200) {
      ElMessage.success('房间创建成功！')
      showCreateModal.value = false
      newRoom.value = { title: '', mediaUrl: '', type: 'movie' }
      await loadRooms()
      const roomId = response.data.data?.id
      if (roomId) {
        router.push(`/room/${roomId}`)
      }
    }
  } catch (error) {
    ElMessage.error('创建房间失败')
  }
}

onMounted(() => {
  loadRooms()
})
</script>

<style scoped>
* { margin: 0; padding: 0; box-sizing: border-box; }
.rooms-page { min-height: 100vh; background: linear-gradient(135deg, #0a0a0f 0%, #1a1a2e 50%, #16213e 100%); position: relative; }
.bg-gradient-orbs { position: fixed; top: 0; left: 0; width: 100%; height: 100%; pointer-events: none; overflow: hidden; z-index: 0; }
.orb { position: absolute; border-radius: 50%; filter: blur(80px); opacity: 0.3; animation: float 20s ease-in-out infinite; }
.orb-1 { width: 600px; height: 600px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); top: -200px; right: -200px; }
.orb-2 { width: 500px; height: 500px; background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); bottom: -150px; left: -150px; animation-delay: -5s; }
.orb-3 { width: 400px; height: 400px; background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); top: 50%; left: 50%; transform: translate(-50%, -50%); animation-delay: -10s; }
@keyframes float { 0%, 100% { transform: translate(0, 0) scale(1); } 25% { transform: translate(50px, -50px) scale(1.1); } 50% { transform: translate(-30px, 30px) scale(0.95); } 75% { transform: translate(-50px, -30px) scale(1.05); } }

.glass-header { position: sticky; top: 0; z-index: 100; background: rgba(10, 10, 15, 0.8); backdrop-filter: blur(20px); border-bottom: 1px solid rgba(255, 255, 255, 0.1); }
.header-content { max-width: 1200px; margin: 0 auto; padding: 16px 24px; display: flex; align-items: center; justify-content: space-between; }
.back-button { display: flex; align-items: center; gap: 8px; background: rgba(255, 255, 255, 0.1); border: 1px solid rgba(255, 255, 255, 0.1); color: white; padding: 10px 20px; border-radius: 12px; cursor: pointer; transition: all 0.3s ease; font-size: 14px; }
.back-button:hover { background: rgba(255, 255, 255, 0.2); transform: translateX(-4px); }
.header-title { font-size: 20px; font-weight: 700; color: white; }
.create-btn { display: flex; align-items: center; gap: 8px; padding: 10px 20px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border: none; border-radius: 12px; color: white; font-size: 14px; font-weight: 600; cursor: pointer; transition: all 0.3s ease; }
.create-btn:hover { transform: scale(1.05); box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4); }

.main-content { position: relative; z-index: 2; max-width: 1200px; margin: 0 auto; padding: 32px 24px; }
.glass-card { background: rgba(255, 255, 255, 0.05); backdrop-filter: blur(20px); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 24px; }

.rooms-hero { padding: 48px; margin-bottom: 32px; display: flex; justify-content: space-between; align-items: center; }
.hero-title { font-size: 32px; font-weight: 800; color: white; margin-bottom: 12px; }
.hero-subtitle { font-size: 15px; color: rgba(255, 255, 255, 0.6); max-width: 400px; }
.hero-stats { display: flex; gap: 48px; }
.stat-item { text-align: center; }
.stat-value { display: block; font-size: 36px; font-weight: 800; background: linear-gradient(135deg, #667eea, #764ba2); -webkit-background-clip: text; -webkit-text-fill-color: transparent; margin-bottom: 8px; }
.stat-label { font-size: 14px; color: rgba(255, 255, 255, 0.5); }

.rooms-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 24px; }
.room-card { padding: 0; overflow: hidden; cursor: pointer; transition: all 0.3s ease; }
.room-card:hover { transform: translateY(-8px); box-shadow: 0 20px 40px rgba(0, 0, 0, 0.4); }
.room-cover { position: relative; aspect-ratio: 16 / 9; overflow: hidden; }
.room-cover img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.5s ease; }
.room-card:hover .room-cover img { transform: scale(1.1); }
.room-status { position: absolute; top: 12px; left: 12px; }
.live-badge { display: flex; align-items: center; gap: 6px; padding: 6px 14px; background: rgba(255, 107, 107, 0.9); border-radius: 20px; color: white; font-size: 12px; font-weight: 600; }
.live-dot { width: 6px; height: 6px; background: white; border-radius: 50%; animation: livePulse 1s ease-in-out infinite; }
@keyframes livePulse { 0%, 100% { opacity: 1; } 50% { opacity: 0.5; } }
.idle-badge { padding: 6px 14px; background: rgba(255, 255, 255, 0.2); border-radius: 20px; color: white; font-size: 12px; font-weight: 600; }
.room-viewers { position: absolute; bottom: 12px; right: 12px; display: flex; align-items: center; gap: 6px; padding: 6px 12px; background: rgba(0, 0, 0, 0.6); border-radius: 20px; color: white; font-size: 12px; }
.room-info { padding: 20px; }
.room-title { font-size: 16px; font-weight: 600; color: white; margin-bottom: 12px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.room-host { display: flex; align-items: center; gap: 10px; margin-bottom: 12px; }
.host-avatar { width: 28px; height: 28px; border-radius: 50%; object-fit: cover; }
.host-name { font-size: 13px; color: rgba(255, 255, 255, 0.7); }
.room-code-display { display: flex; align-items: center; justify-content: space-between; padding: 10px 14px; background: rgba(102, 126, 234, 0.1); border-radius: 10px; }
.code-label { font-size: 12px; color: rgba(255, 255, 255, 0.5); }
.code-value { font-size: 14px; font-weight: 600; color: #667eea; font-family: monospace; }

.empty-state { text-align: center; padding: 80px 32px; color: rgba(255, 255, 255, 0.4); }
.empty-state svg { margin-bottom: 24px; opacity: 0.5; }
.empty-state p { font-size: 18px; margin-bottom: 8px; color: rgba(255, 255, 255, 0.6); }
.empty-hint { font-size: 14px; }

.modal-overlay { position: fixed; inset: 0; background: rgba(0, 0, 0, 0.8); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.create-modal { width: 480px; padding: 0; overflow: hidden; }
.modal-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 24px; border-bottom: 1px solid rgba(255, 255, 255, 0.1); }
.modal-header h3 { font-size: 18px; font-weight: 600; color: white; }
.close-btn { width: 36px; height: 36px; display: flex; align-items: center; justify-content: center; background: rgba(255, 255, 255, 0.05); border: none; border-radius: 10px; color: white; cursor: pointer; transition: all 0.3s ease; }
.close-btn:hover { background: rgba(255, 255, 255, 0.1); }
.modal-body { padding: 24px; }
.form-group { margin-bottom: 20px; }
.form-group:last-child { margin-bottom: 0; }
.form-group label { display: block; font-size: 14px; font-weight: 500; color: rgba(255, 255, 255, 0.8); margin-bottom: 10px; }
.form-group input { width: 100%; padding: 14px 16px; background: rgba(255, 255, 255, 0.05); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 12px; color: white; font-size: 14px; outline: none; transition: all 0.3s ease; }
.form-group input:focus { border-color: #667eea; background: rgba(102, 126, 234, 0.1); }
.form-group input::placeholder { color: rgba(255, 255, 255, 0.4); }
.type-options { display: flex; gap: 10px; }
.type-btn { flex: 1; padding: 12px; background: rgba(255, 255, 255, 0.05); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 10px; color: rgba(255, 255, 255, 0.7); font-size: 14px; cursor: pointer; transition: all 0.3s ease; }
.type-btn:hover { background: rgba(255, 255, 255, 0.1); }
.type-btn.active { background: rgba(102, 126, 234, 0.2); border-color: #667eea; color: #667eea; }
.modal-footer { display: flex; gap: 12px; padding: 20px 24px; border-top: 1px solid rgba(255, 255, 255, 0.1); }
.cancel-btn { flex: 1; padding: 14px; background: rgba(255, 255, 255, 0.05); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 12px; color: rgba(255, 255, 255, 0.7); font-size: 14px; cursor: pointer; transition: all 0.3s ease; }
.cancel-btn:hover { background: rgba(255, 255, 255, 0.1); }
.confirm-btn { flex: 1; padding: 14px; background: linear-gradient(135deg, #667eea, #764ba2); border: none; border-radius: 12px; color: white; font-size: 14px; font-weight: 600; cursor: pointer; transition: all 0.3s ease; }
.confirm-btn:hover:not(:disabled) { transform: scale(1.02); box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4); }
.confirm-btn:disabled { opacity: 0.5; cursor: not-allowed; }

@media (max-width: 768px) {
  .rooms-hero { flex-direction: column; text-align: center; gap: 24px; padding: 32px; }
  .hero-stats { justify-content: center; }
  .rooms-grid { grid-template-columns: 1fr; }
}
</style>
