<template>
  <div class="room-page" v-loading="loading">
    <div class="room-layout" v-if="room">
      <div class="room-main">
        <div class="player-wrapper">
          <video
            ref="videoRef"
            :src="room.mediaUrl"
            class="video-player"
            playsinline
            @play="onPlay"
            @pause="onPause"
            @seeked="onSeeked"
            @ratechange="onRateChange"
          />
          <DanmakuOverlay :danmakus="danmakus" />
        </div>

        <div class="player-controls">
          <div class="control-left">
            <el-button @click="togglePlay" circle :disabled="!isHost">
              {{ isPlaying ? '暂停' : '播放' }}
            </el-button>
            <span class="time-display">{{ formatTime(currentTime) }}</span>
            <template v-if="isHost">
              <span class="rate-label">倍速</span>
              <el-select
                v-model="playbackRate"
                size="small"
                class="rate-select"
                @change="onHostRateChange"
              >
                <el-option v-for="r in rateOptions" :key="r" :label="`${r}x`" :value="r" />
              </el-select>
            </template>
            <span v-else class="rate-hint">倍速跟随房主</span>
          </div>
          <div class="control-center">
            <h3>{{ room.title }}</h3>
            <span class="room-code">房间号: {{ room.roomCode }}</span>
          </div>
          <div class="control-right">
            <el-button v-if="isHost" type="danger" size="small" @click="handleClose" round>关闭房间</el-button>
            <el-button v-else size="small" @click="handleLeave" round>离开房间</el-button>
          </div>
        </div>
      </div>

      <div class="room-sidebar">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="弹幕" name="danmaku">
            <div class="chat-messages" ref="chatRef">
              <div v-for="(msg, i) in messages" :key="i" class="chat-item" :class="msg.type">
                <span class="chat-user" v-if="msg.username">{{ msg.username }}</span>
                <span class="chat-text">{{ msg.content }}</span>
              </div>
            </div>
            <div class="chat-input">
              <el-input v-model="inputMsg" placeholder="发送弹幕..." @keyup.enter="sendDanmaku" size="small">
                <template #append>
                  <el-button @click="sendDanmaku">发送</el-button>
                </template>
              </el-input>
            </div>
          </el-tab-pane>
          <el-tab-pane :label="`成员 (${memberCount})`" name="members">
            <div class="member-list">
              <div class="member-item">
                <el-avatar :src="room.hostAvatar" :size="32" />
                <span>{{ room.hostNickname }}</span>
                <el-tag size="small" type="warning">房主</el-tag>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { roomApi } from '../api/room'
import { danmakuApi } from '../api/danmaku'
import { useUserStore } from '../stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import DanmakuOverlay from '../components/DanmakuOverlay.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const room = ref(null)
const loading = ref(true)
const videoRef = ref(null)
const chatRef = ref(null)
const ws = ref(null)
const isPlaying = ref(false)
const currentTime = ref(0)
const playbackRate = ref(1)
const messages = ref([])
const danmakus = ref([])
const inputMsg = ref('')
const activeTab = ref('danmaku')
const memberCount = ref(1)
const isSyncing = ref(false)
const applyingRemote = ref(false)

/** 最近一次权威快照（用于观众端本地外推 + 小偏差校正） */
let snapRecvWallMs = 0
let snapAuthTime = 0
let snapPlaying = false
let snapRate = 1

const rateOptions = [0.5, 0.75, 1, 1.25, 1.5, 2]

const DRIFT_SOFT_SEC = 2.0
const DRIFT_HARD_SEC = 2.5

const isHost = computed(() => {
  return room.value && userStore.user && String(room.value.hostId) === String(userStore.user.id)
})

function formatTime(seconds) {
  const m = Math.floor(seconds / 60)
  const s = Math.floor(seconds % 60)
  return `${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
}

function localAuthoritativeTime() {
  if (!snapRecvWallMs) return null
  const now = Date.now()
  if (!snapPlaying) return snapAuthTime
  return snapAuthTime + ((now - snapRecvWallMs) / 1000) * snapRate
}

function applyStateSnapshot(msg) {
  const video = videoRef.value
  if (!video) return

  applyingRemote.value = true
  isSyncing.value = true

  const auth = msg.authoritativeTime != null ? msg.authoritativeTime : msg.currentTime || 0
  const rate = msg.playbackRate != null ? msg.playbackRate : 1
  const playing = !!msg.isPlaying

  snapRecvWallMs = Date.now()
  snapAuthTime = auth
  snapPlaying = playing
  snapRate = rate

  video.playbackRate = rate
  playbackRate.value = rate

  video.currentTime = auth
  isPlaying.value = playing
  currentTime.value = auth

  if (playing) {
    video.play().catch(() => {})
  } else {
    video.pause()
  }

  if (msg.data?.memberCount != null) {
    memberCount.value = msg.data.memberCount
  }

  nextTick(() => {
    applyingRemote.value = false
    setTimeout(() => { isSyncing.value = false }, 300)
  })
}

function connectWebSocket() {
  const protocol = location.protocol === 'https:' ? 'wss:' : 'ws:'
  const wsUrl = `${protocol}//${location.host}/ws/sync-room/${route.params.id}?token=${userStore.token}`

  ws.value = new WebSocket(wsUrl)

  ws.value.onopen = () => {
    addSystemMessage('已连接到房间')
  }

  ws.value.onmessage = (event) => {
    const msg = JSON.parse(event.data)
    handleWsMessage(msg)
  }

  ws.value.onclose = () => {
    addSystemMessage('连接已断开')
    setTimeout(() => {
      if (room.value) connectWebSocket()
    }, 3000)
  }

  ws.value.onerror = () => {
    addSystemMessage('连接出错')
  }
}

function handleWsMessage(msg) {
  const video = videoRef.value
  if (!video && msg.type !== 'DANMAKU') return

  switch (msg.type) {
    case 'STATE_SNAPSHOT':
      applyStateSnapshot(msg)
      if (msg.reason === 'DRIFT_CORRECT') {
        addSystemMessage('进度已与房主对齐')
      }
      break

    case 'CONTROL_REJECTED':
      ElMessage.warning(msg.reason || '无控制权限')
      break

    case 'SYNC':
      applyStateSnapshot({
        ...msg,
        authoritativeTime: msg.currentTime,
        isPlaying: msg.data?.isPlaying,
        playbackRate: msg.playbackRate ?? 1
      })
      memberCount.value = msg.data?.memberCount || memberCount.value
      break

    case 'DANMAKU':
      danmakus.value.push({ content: msg.content, username: msg.username })
      messages.value.push({ type: 'danmaku', username: msg.username, content: msg.content })
      scrollChat()
      break

    case 'JOIN':
      memberCount.value++
      addSystemMessage(`${msg.username} 加入了房间`)
      break

    case 'LEAVE':
      memberCount.value = Math.max(1, memberCount.value - 1)
      addSystemMessage(`${msg.username} 离开了房间`)
      break
  }
}

function togglePlay() {
  const video = videoRef.value
  if (!video || !isHost.value) {
    if (!isHost.value) ElMessage.info('只有房主可以控制播放')
    return
  }

  if (video.paused) {
    video.play()
  } else {
    video.pause()
  }
}

function onPlay() {
  if (applyingRemote.value) return
  isPlaying.value = true
  currentTime.value = videoRef.value?.currentTime || 0
  if (isHost.value && !isSyncing.value) {
    sendWsMessage({ type: 'PLAY', currentTime: videoRef.value?.currentTime })
  }
}

function onPause() {
  if (applyingRemote.value) return
  isPlaying.value = false
  currentTime.value = videoRef.value?.currentTime || 0
  if (isHost.value && !isSyncing.value) {
    sendWsMessage({ type: 'PAUSE', currentTime: videoRef.value?.currentTime })
  }
}

function onSeeked() {
  if (applyingRemote.value) return
  currentTime.value = videoRef.value?.currentTime || 0
  if (isHost.value && !isSyncing.value) {
    sendWsMessage({ type: 'SEEK', currentTime: videoRef.value?.currentTime })
  }
}

function onRateChange() {
  if (applyingRemote.value || !isHost.value || isSyncing.value) return
  const v = videoRef.value
  if (!v) return
  sendWsMessage({ type: 'RATE', currentTime: v.currentTime, playbackRate: v.playbackRate })
}

function onHostRateChange(r) {
  const v = videoRef.value
  if (!v || !isHost.value) return
  v.playbackRate = r
  sendWsMessage({ type: 'RATE', currentTime: v.currentTime, playbackRate: r })
}

function sendDanmaku() {
  if (!inputMsg.value.trim()) return
  const text = inputMsg.value.trim()
  const t = videoRef.value?.currentTime ?? 0
  sendWsMessage({ type: 'DANMAKU', content: text, currentTime: t })
  danmakus.value.push({ content: text, username: userStore.user?.nickname })
  messages.value.push({ type: 'danmaku', username: '我', content: text })
  inputMsg.value = ''
  scrollChat()
}

async function loadDanmakuHistory(roomId) {
  try {
    const res = await danmakuApi.listByRoom(roomId, { limit: 100 })
    const list = res.data || []
    for (const d of list) {
      const name = d.nickname || d.username || '用户'
      messages.value.push({ type: 'danmaku', username: name, content: d.content })
    }
    if (list.length) {
      addSystemMessage('已加载历史弹幕')
      scrollChat()
    }
  } catch {
    // optional history
  }
}

function sendWsMessage(data) {
  if (ws.value?.readyState === WebSocket.OPEN) {
    ws.value.send(JSON.stringify(data))
  }
}

function addSystemMessage(content) {
  messages.value.push({ type: 'system', content })
  scrollChat()
}

function scrollChat() {
  nextTick(() => {
    if (chatRef.value) {
      chatRef.value.scrollTop = chatRef.value.scrollHeight
    }
  })
}

async function handleClose() {
  await ElMessageBox.confirm('确定要关闭房间吗？', '提示')
  await roomApi.close(route.params.id)
  ws.value?.close()
  router.push('/cinema')
}

async function handleLeave() {
  await roomApi.leave(route.params.id)
  ws.value?.close()
  router.push('/cinema')
}

let heartbeatTimer = null
let driftTimer = null
let timeDisplayTimer = null

onMounted(async () => {
  try {
    const res = await roomApi.getDetail(route.params.id)
    room.value = res.data
    playbackRate.value = res.data.playbackRate ?? 1
    await loadDanmakuHistory(route.params.id)
    connectWebSocket()
  } catch (e) {
    router.push('/cinema')
  } finally {
    loading.value = false
  }

  heartbeatTimer = setInterval(() => {
    const v = videoRef.value
    if (ws.value?.readyState === WebSocket.OPEN && v) {
      sendWsMessage({ type: 'HEARTBEAT', currentTime: v.currentTime })
    }
  }, 12000)

  driftTimer = setInterval(() => {
    const v = videoRef.value
    if (!v || isHost.value || applyingRemote.value || isSyncing.value) return
    const auth = localAuthoritativeTime()
    if (auth == null) return
    const drift = Math.abs(v.currentTime - auth)
    if (drift >= DRIFT_HARD_SEC) {
      applyingRemote.value = true
      isSyncing.value = true
      v.currentTime = auth
      setTimeout(() => {
        applyingRemote.value = false
        isSyncing.value = false
      }, 250)
    } else if (drift >= DRIFT_SOFT_SEC && !v.paused && snapPlaying) {
      const dir = auth > v.currentTime ? 1 : -1
      v.currentTime = v.currentTime + dir * 0.08
    }
  }, 400)

  timeDisplayTimer = setInterval(() => {
    const v = videoRef.value
    if (v && !v.paused) currentTime.value = v.currentTime
  }, 500)
})

onUnmounted(() => {
  if (heartbeatTimer) clearInterval(heartbeatTimer)
  if (driftTimer) clearInterval(driftTimer)
  if (timeDisplayTimer) clearInterval(timeDisplayTimer)
  if (ws.value) {
    ws.value.close()
    ws.value = null
  }
})
</script>

<style scoped>
.room-page {
  height: calc(100vh - 60px);
  padding: 0;
}

.room-layout {
  display: grid;
  grid-template-columns: 1fr 340px;
  height: 100%;
}

.room-main {
  display: flex;
  flex-direction: column;
  background: #000;
}

.player-wrapper {
  flex: 1;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.video-player {
  width: 100%;
  max-height: calc(100vh - 120px);
  outline: none;
}

.player-controls {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 20px;
  background: #111;
  color: white;
}

.control-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.rate-label {
  font-size: 12px;
  color: #aaa;
}

.rate-select {
  width: 88px;
}

.rate-hint {
  font-size: 12px;
  color: #888;
}

.time-display {
  font-size: 13px;
  font-family: monospace;
}

.control-center {
  text-align: center;
}

.control-center h3 {
  font-size: 14px;
  margin-bottom: 2px;
}

.room-code {
  font-size: 12px;
  color: #999;
}

.room-sidebar {
  background: var(--card-bg);
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
}

.room-sidebar :deep(.el-tabs) {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.room-sidebar :deep(.el-tabs__content) {
  flex: 1;
  overflow: hidden;
}

.room-sidebar :deep(.el-tab-pane) {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.chat-item {
  margin-bottom: 8px;
  font-size: 13px;
  line-height: 1.5;
}

.chat-item.system {
  color: var(--text-light);
  font-size: 12px;
  text-align: center;
}

.chat-item.danmaku .chat-user {
  color: var(--primary);
  font-weight: 500;
  margin-right: 8px;
}

.chat-input {
  padding: 12px;
  border-top: 1px solid var(--border);
}

.member-list {
  padding: 12px;
}

.member-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
}
</style>
