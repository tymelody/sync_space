<template>
  <div class="room-page">
    <div class="bg-gradient-orbs">
      <div class="orb orb-1"></div>
      <div class="orb orb-2"></div>
      <div class="orb orb-3"></div>
    </div>

    <header class="glass-header">
      <div class="header-content">
        <button class="back-button" @click="goBack">
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
            <path d="M19 12H5M5 12L12 19M5 12L12 5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          <span>返回</span>
        </button>

        <div class="room-info" v-if="room">
          <div class="room-title-section">
            <h1 class="room-title">{{ room.title }}</h1>
            <div class="room-meta">
              <span class="room-code">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2" stroke="currentColor" stroke-width="2"/>
                  <path d="M7 11V7C7 4.23858 9.23858 2 12 2C14.7614 2 17 4.23858 17 7V11" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                </svg>
                {{ room.roomCode }}
              </span>
              <span class="viewer-count">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                  <path d="M17 21V19C17 17.9391 16.5786 16.9217 15.8284 16.1716C15.0783 15.4214 14.0609 15 13 15H5C3.93913 15 2.92172 15.4214 2.17157 16.1716C1.42143 16.9217 1 17.9391 1 19V21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <circle cx="9" cy="7" r="4" stroke="currentColor" stroke-width="2"/>
                </svg>
                {{ members.length }} 人观看
              </span>
            </div>
          </div>
        </div>

        <div class="header-actions">
          <button class="action-btn" @click="showSettings = true" title="房间设置">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
              <circle cx="12" cy="12" r="3" stroke="currentColor" stroke-width="2"/>
              <path d="M19.4 15C19.2669 15.3016 19.2272 15.6362 19.286 15.9606C19.3448 16.285 19.4995 16.5843 19.73 16.82L19.79 16.88C19.976 17.0657 20.1235 17.2863 20.2241 17.5291C20.3248 17.7719 20.3766 18.0322 20.3766 18.295C20.3766 18.5578 20.3248 18.8181 20.2241 19.0609C20.1235 19.3037 19.976 19.5243 19.79 19.71C19.6043 19.896 19.3837 20.0435 19.1409 20.1441C18.8981 20.2448 18.6378 20.2966 18.375 20.2966C18.1122 20.2966 17.8519 20.2448 17.6091 20.1441C17.3663 20.0435 17.1457 19.896 16.96 19.71L16.9 19.65C16.6643 19.4195 16.365 19.2648 16.0406 19.206C15.7162 19.1472 15.3816 19.1869 15.08 19.32C14.7842 19.4468 14.532 19.6572 14.3543 19.9255C14.1766 20.1938 14.0813 20.5082 14.08 20.83V21C14.08 21.5304 13.8693 22.0391 13.4942 22.4142C13.1191 22.7893 12.6104 23 12.08 23C11.5496 23 11.0409 22.7893 10.6658 22.4142C10.2907 22.0391 10.08 21.5304 10.08 21V20.91C10.0723 20.579 9.96512 20.258 9.77251 19.9887C9.5799 19.7194 9.31074 19.5143 9 19.4C8.69838 19.2669 8.36381 19.2272 8.03941 19.286C7.71502 19.3448 7.41568 19.4995 7.18 19.73L7.12 19.79C6.93425 19.976 6.71368 20.1235 6.47088 20.2241C6.22808 20.3248 5.96783 20.3766 5.705 20.3766C5.44217 20.3766 5.18192 20.3248 4.93912 20.2241C4.69632 20.1235 4.47575 19.976 4.29 19.79C4.10405 19.6043 3.95653 19.3837 3.85588 19.1409C3.75523 18.8981 3.70343 18.6378 3.70343 18.375C3.70343 18.1122 3.75523 17.8519 3.85588 17.6091C3.95653 17.3663 4.10405 17.1457 4.29 16.96L4.35 16.9C4.58054 16.6643 4.73519 16.365 4.794 16.0406C4.85282 15.7162 4.81312 15.3816 4.68 15.08C4.55324 14.7842 4.34276 14.532 4.07447 14.3543C3.80618 14.1766 3.49179 14.0813 3.17 14.08H3C2.46957 14.08 1.96086 13.8693 1.58579 13.4942C1.21071 13.1191 1 12.6104 1 12.08C1 11.5496 1.21071 11.0409 1.58579 10.6658C1.96086 10.2907 2.46957 10.08 3 10.08H3.09C3.42099 10.0723 3.742 9.96512 4.0113 9.77251C4.28059 9.5799 4.48572 9.31074 4.6 9C4.73312 8.69838 4.77282 8.36381 4.714 8.03941C4.65519 7.71502 4.50054 7.41568 4.27 7.18L4.21 7.12C4.02405 6.93425 3.87653 6.71368 3.77588 6.47088C3.67523 6.22808 3.62343 5.96783 3.62343 5.705C3.62343 5.44217 3.67523 5.18192 3.77588 4.93912C3.87653 4.69632 4.02405 4.47575 4.21 4.29C4.39575 4.10405 4.61632 3.95653 4.85912 3.85588C5.10192 3.75523 5.36217 3.70343 5.625 3.70343C5.88783 3.70343 6.14808 3.75523 6.39088 3.85588C6.63368 3.95653 6.85425 4.10405 7.04 4.29L7.1 4.35C7.33568 4.58054 7.63502 4.73519 7.95941 4.794C8.28381 4.85282 8.61838 4.81312 8.92 4.68H9C9.29577 4.55324 9.54802 4.34276 9.72569 4.07447C9.90337 3.80618 9.99872 3.49179 10 3.17V3C10 2.46957 10.2107 1.96086 10.5858 1.58579C10.9609 1.21071 11.4696 1 12 1C12.5304 1 13.0391 1.21071 13.4142 1.58579C13.7893 1.96086 14 2.46957 14 3V3.09C14.0013 3.41179 14.0966 3.72618 14.2743 3.99447C14.452 4.26276 14.7042 4.47324 15 4.6C15.3016 4.73312 15.6362 4.77282 15.9606 4.714C16.285 4.65519 16.5843 4.50054 16.82 4.27L16.88 4.21C17.0657 4.02405 17.2863 3.87653 17.5291 3.77588C17.7719 3.67523 18.0322 3.62343 18.295 3.62343C18.5578 3.62343 18.8181 3.67523 19.0609 3.77588C19.3037 3.87653 19.5243 4.02405 19.71 4.21C19.896 4.39575 20.0435 4.61632 20.1441 4.85912C20.2448 5.10192 20.2966 5.36217 20.2966 5.625C20.2966 5.88783 20.2448 6.14808 20.1441 6.39088C20.0435 6.63368 19.896 6.85425 19.71 7.04L19.65 7.1C19.4195 7.33568 19.2648 7.63502 19.206 7.95941C19.1472 8.28381 19.1869 8.61838 19.32 8.92V9C19.4468 9.29577 19.6572 9.54802 19.9255 9.72569C20.1938 9.90337 20.5082 9.99872 20.83 10H21C21.5304 10 22.0391 10.2107 22.4142 10.5858C22.7893 10.9609 23 11.4696 23 12C23 12.5304 22.7893 13.0391 22.4142 13.4142C22.0391 13.7893 21.5304 14 21 14H20.91C20.5882 14.0013 20.2738 14.0966 20.0055 14.2743C19.7372 14.452 19.5268 14.7042 19.4 15Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </button>
          <button class="action-btn" @click="shareRoom" title="分享房间">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
              <circle cx="18" cy="5" r="3" stroke="currentColor" stroke-width="2"/>
              <circle cx="6" cy="12" r="3" stroke="currentColor" stroke-width="2"/>
              <circle cx="18" cy="19" r="3" stroke="currentColor" stroke-width="2"/>
              <path d="M8.59 13.51L15.42 17.49M15.41 6.51L8.59 10.49" stroke="currentColor" stroke-width="2"/>
            </svg>
          </button>
        </div>
      </div>
    </header>

    <main class="main-content" v-if="room">
      <div class="room-layout">
        <div class="player-section">
          <div class="video-container glass-card">
            <video
              ref="videoRef"
              :src="room.mediaUrl"
              @timeupdate="onTimeUpdate"
              @play="onPlay"
              @pause="onPause"
              @loadedmetadata="onLoadedMetadata"
            />
            <div class="video-overlay" v-if="!isPlaying && !isBuffering" @click="togglePlay">
              <div class="play-button-large">
                <svg width="48" height="48" viewBox="0 0 24 24" fill="none">
                  <polygon points="5 3 19 12 5 21 5 3" fill="currentColor"/>
                </svg>
              </div>
            </div>
            <div class="buffering-overlay" v-if="isBuffering">
              <div class="buffering-spinner"></div>
            </div>
          </div>

          <div class="player-controls glass-card">
            <div class="progress-section">
              <span class="time-display">{{ formatTime(currentTime) }}</span>
              <div class="progress-bar-container" @click="seekTo" :class="{ disabled: !isHost }">
                <div class="progress-bar">
                  <div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
                  <div class="progress-handle" v-if="isHost" :style="{ left: progressPercent + '%' }"></div>
                </div>
              </div>
              <span class="time-display">{{ formatTime(duration) }}</span>
            </div>

            <div class="controls-row">
              <div class="controls-left">
                <button class="control-btn" @click="togglePlay" :disabled="!isHost">
                  <svg v-if="!isPlaying" width="24" height="24" viewBox="0 0 24 24" fill="none">
                    <polygon points="5 3 19 12 5 21 5 3" fill="currentColor"/>
                  </svg>
                  <svg v-else width="24" height="24" viewBox="0 0 24 24" fill="none">
                    <rect x="6" y="4" width="4" height="16" fill="currentColor"/>
                    <rect x="14" y="4" width="4" height="16" fill="currentColor"/>
                  </svg>
                </button>
                <button class="control-btn" @click="skipBack">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
                    <path d="M11 19L2 12L11 5V19Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                    <path d="M22 19L13 12L22 5V19Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  </svg>
                </button>
                <button class="control-btn" @click="skipForward">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
                    <path d="M13 5L22 12L13 19V5Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                    <path d="M2 5L11 12L2 19V5Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  </svg>
                </button>
              </div>

              <div class="controls-center">
                <span class="sync-status" :class="{ synced: isSynced }">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
                    <path d="M23 4V10H17" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                    <path d="M1 20V14H7" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                    <path d="M3.51 9C4.01717 7.56678 4.87913 6.2854 6.01547 5.27542C7.1518 4.26543 8.52547 3.55976 10.0083 3.22426C11.4911 2.88875 13.0348 2.93434 14.4952 3.35677C15.9556 3.77921 17.2853 4.56471 18.36 5.64L23 10M1 14L5.64 18.36C6.71475 19.4353 8.04437 20.2208 9.50481 20.6432C10.9652 21.0657 12.5089 21.1112 13.9917 20.7757C15.4745 20.4402 16.8482 19.7346 17.9845 18.7246C19.1209 17.7146 19.9828 16.4332 20.49 15" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  </svg>
                  {{ isHost ? '你是房主' : (isSynced ? '已同步' : '同步中...') }}
                </span>
              </div>

              <div class="controls-right">
                <button class="control-btn" @click="toggleFullscreen">
                  <svg v-if="!isFullscreen" width="24" height="24" viewBox="0 0 24 24" fill="none">
                    <path d="M8 3H5C4.46957 3 3.96086 3.21071 3.58579 3.58579C3.21071 3.96086 3 4.46957 3 5V8M21 8V5C21 4.46957 20.7893 3.96086 20.4142 3.58579C20.0391 3.21071 19.5304 3 19 3H16M16 21H19C19.5304 21 20.0391 20.7893 20.4142 20.4142C20.7893 20.0391 21 19.5304 21 19V16M3 16V19C3 19.5304 3.21071 20.0391 3.58579 20.4142C3.96086 20.7893 4.46957 21 5 21H8" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  </svg>
                  <svg v-else width="24" height="24" viewBox="0 0 24 24" fill="none">
                    <path d="M8 3V8H3M21 8V3H16M16 21H21V16M3 16H8V21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  </svg>
                </button>
                <div class="volume-control">
                  <button class="control-btn" @click="toggleMute">
                    <svg v-if="!isMuted" width="24" height="24" viewBox="0 0 24 24" fill="none">
                      <polygon points="11 5 6 9 2 9 2 15 6 15 11 19 11 5" fill="currentColor"/>
                      <path d="M15.54 8.46C16.4774 9.39764 17.0039 10.6692 17.0039 11.995C17.0039 13.3208 16.4774 14.5924 15.54 15.53" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                    </svg>
                    <svg v-else width="24" height="24" viewBox="0 0 24 24" fill="none">
                      <polygon points="11 5 6 9 2 9 2 15 6 15 11 19 11 5" fill="currentColor"/>
                      <line x1="23" y1="9" x2="17" y2="15" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                      <line x1="17" y1="9" x2="23" y2="15" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                    </svg>
                  </button>
                  <input type="range" min="0" max="1" step="0.1" v-model="volume" class="volume-slider" @input="setVolume" />
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="sidebar-section">
          <div class="members-panel glass-card">
            <div class="panel-header">
              <h3 class="panel-title">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                  <path d="M17 21V19C17 17.9391 16.5786 16.9217 15.8284 16.1716C15.0783 15.4214 14.0609 15 13 15H5C3.93913 15 2.92172 15.4214 2.17157 16.1716C1.42143 16.9217 1 17.9391 1 19V21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <circle cx="9" cy="7" r="4" stroke="currentColor" stroke-width="2"/>
                </svg>
                在线成员
                <span class="member-count">{{ members.length }}</span>
              </h3>
            </div>
            <div class="members-list">
              <div
                v-for="member in members"
                :key="member.userId"
                class="member-item"
                :class="{ host: member.userId === room?.hostId }"
              >
                <div class="member-avatar">
                  <img :src="member.avatar || defaultAvatar" alt="avatar" />
                  <div class="online-indicator"></div>
                </div>
                <div class="member-info">
                  <span class="member-name">{{ member.username }}</span>
                  <span class="member-role" v-if="member.userId === room?.hostId">房主</span>
                </div>
              </div>
              <div v-if="members.length === 0" class="empty-members">
                <p>暂无其他成员</p>
              </div>
            </div>
          </div>

          <div class="danmaku-panel glass-card">
            <div class="panel-header">
              <h3 class="panel-title">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                  <path d="M4 4H20V16H4V4Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <path d="M2 8L4 8" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                  <path d="M6 8L8 8" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                  <path d="M10 8L12 8" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                  <path d="M4 20L20 20" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                  <path d="M8 20L8 16" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                  <path d="M16 20L16 16" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                </svg>
                弹幕
              </h3>
            </div>
            <div class="danmaku-display" ref="danmakuContainerRef">
              <div
                v-for="dm in danmakuList"
                :key="dm.id"
                class="danmaku-item"
                :style="{ color: dm.color || '#ffffff' }"
              >
                <span class="danmaku-author">{{ dm.username }}:</span>
                {{ dm.content }}
              </div>
              <div v-if="danmakuList.length === 0" class="empty-danmaku">
                <p>暂无弹幕</p>
              </div>
            </div>
            <div class="danmaku-input-section">
              <input
                type="text"
                v-model="danmakuContent"
                placeholder="发一条弹幕吧..."
                class="danmaku-input"
                @keyup.enter="sendDanmaku"
                maxlength="50"
              />
              <button class="danmaku-send-btn" @click="sendDanmaku" :disabled="!danmakuContent.trim()">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                  <path d="M22 2L11 13M22 2L15 22L11 13M22 2L2 9L11 13" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
              </button>
            </div>
          </div>
        </div>
      </div>
    </main>

    <div class="loading-overlay" v-if="loading">
      <div class="loading-spinner"></div>
      <p>正在连接房间...</p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { roomApi, danmakuApi } from '@/api'
import { ElMessage } from 'element-plus'
import SockJS from 'sockjs-client'
import Stomp from 'stompjs'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const room = ref(null)
const members = ref([])
const danmakuList = ref([])

const videoRef = ref()
const danmakuContainerRef = ref()

const isPlaying = ref(false)
const currentTime = ref(0)
const duration = ref(0)
const isHost = ref(false)
const isMuted = ref(false)
const isFullscreen = ref(false)
const isBuffering = ref(false)
const isSynced = ref(true)
const volume = ref(1)
const danmakuContent = ref('')
const loading = ref(true)
const showSettings = ref(false)

const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'

let stompClient = null
let syncInterval = null
let lastSyncTime = 0

const roomId = computed(() => route.params.id)

const progressPercent = computed(() => {
  if (!duration.value) return 0
  return (currentTime.value / duration.value) * 100
})

async function loadRoom() {
  try {
    const response = await roomApi.getRoomById(roomId.value)
    if (response.data.code === 200) {
      room.value = response.data.data
      isHost.value = room.value.hostId === authStore.userId
    }
  } catch (error) {
    ElMessage.error('加载房间失败')
    router.push('/rooms')
  }
}

async function loadRoomState() {
  try {
    const response = await roomApi.getRoomState(roomId.value)
    if (response.data.code === 200) {
      const state = response.data.data
      members.value = state.members || []
      currentTime.value = state.currentTime || 0
      isPlaying.value = state.isPlaying || false
      if (videoRef.value && !isHost.value) {
        videoRef.value.currentTime = currentTime.value
      }
    }
  } catch (error) {
    console.error('加载房间状态失败', error)
  }
}

async function loadDanmaku() {
  try {
    const response = await danmakuApi.getRecentDanmaku(roomId.value)
    if (response.data.code === 200) {
      danmakuList.value = response.data.data
      nextTick(() => scrollDanmaku())
    }
  } catch (error) {
    console.error('加载弹幕失败', error)
  }
}

function connectWebSocket() {
  const socket = SockJS(`/ws/sync-room`)
  stompClient = Stomp.over(socket)

  stompClient.connect({}, () => {
    stompClient.subscribe(`/topic/room/${roomId.value}`, (message) => {
      const data = JSON.parse(message.body)
      handleMessage(data)
    })

    stompClient.send(`/app/room/${roomId.value}/join`, {}, JSON.stringify({
      userId: authStore.userId,
      username: authStore.username,
      avatar: authStore.user?.avatar
    }))

    loading.value = false
  }, (error) => {
    console.error('WebSocket连接失败', error)
    ElMessage.error('连接房间失败，请重试')
    loading.value = false
  })
}

function handleMessage(data) {
  switch (data.type) {
    case 'PLAY':
      if (!isHost.value && videoRef.value) {
        videoRef.value.play()
        isPlaying.value = true
        isSynced.value = true
      }
      break
    case 'PAUSE':
      if (!isHost.value && videoRef.value) {
        videoRef.value.pause()
        isPlaying.value = false
        isSynced.value = true
      }
      break
    case 'SEEK':
      if (!isHost.value && videoRef.value) {
        videoRef.value.currentTime = data.currentTime
        currentTime.value = data.currentTime
        isSynced.value = true
      }
      break
    case 'SYNC':
      if (!isHost.value) {
        const timeDiff = Math.abs(videoRef.value?.currentTime - data.currentTime)
        isSynced.value = timeDiff < 1
        currentTime.value = data.currentTime
        isPlaying.value = data.isPlaying
        if (videoRef.value) {
          videoRef.value.currentTime = data.currentTime
          if (data.isPlaying) {
            videoRef.value.play()
          } else {
            videoRef.value.pause()
          }
        }
      }
      lastSyncTime = Date.now()
      break
    case 'DANMAKU':
      danmakuList.value.push(data)
      nextTick(() => scrollDanmaku())
      break
    case 'JOIN':
      if (!members.value.find(m => m.userId === data.userId)) {
        members.value.push({ userId: data.userId, username: data.username, avatar: data.avatar })
      }
      if (data.username !== authStore.username) {
        ElMessage.info(`${data.username} 加入了房间`)
      }
      break
    case 'LEAVE':
      members.value = members.value.filter(m => m.userId !== data.userId)
      ElMessage.info(`${data.username} 离开了房间`)
      break
  }
}

function togglePlay() {
  if (!isHost.value) return

  if (isPlaying.value) {
    videoRef.value?.pause()
    stompClient?.send(`/app/room/${roomId.value}/pause`, {}, JSON.stringify({
      userId: authStore.userId
    }))
  } else {
    videoRef.value?.play()
    stompClient?.send(`/app/room/${roomId.value}/play`, {}, JSON.stringify({
      userId: authStore.userId
    }))
  }
}

function onPlay() {
  if (!isHost.value) return
  isPlaying.value = true
  stompClient?.send(`/app/room/${roomId.value}/play`, {}, JSON.stringify({
    userId: authStore.userId
  }))
}

function onPause() {
  if (!isHost.value) return
  isPlaying.value = false
  stompClient?.send(`/app/room/${roomId.value}/pause`, {}, JSON.stringify({
    userId: authStore.userId
  }))
}

function onTimeUpdate() {
  if (!videoRef.value) return
  currentTime.value = videoRef.value.currentTime
  duration.value = videoRef.value.duration || 0

  if (isHost.value && Date.now() - lastSyncTime > 2000) {
    stompClient?.send(`/app/room/${roomId.value}/sync`, {}, JSON.stringify({
      userId: authStore.userId,
      currentTime: currentTime.value,
      isPlaying: isPlaying.value
    }))
    lastSyncTime = Date.now()
  }
}

function onLoadedMetadata() {
  if (videoRef.value && !isHost.value) {
    videoRef.value.currentTime = currentTime.value
  }
}

function seekTo(event) {
  if (!isHost.value || !videoRef.value) return
  const rect = event.currentTarget.getBoundingClientRect()
  const percent = (event.clientX - rect.left) / rect.width
  const newTime = percent * duration.value
  videoRef.value.currentTime = newTime
  stompClient?.send(`/app/room/${roomId.value}/seek`, {}, JSON.stringify({
    userId: authStore.userId,
    currentTime: newTime
  }))
}

function skipBack() {
  if (!videoRef.value) return
  const newTime = Math.max(0, currentTime.value - 10)
  videoRef.value.currentTime = newTime
  if (isHost.value) {
    stompClient?.send(`/app/room/${roomId.value}/seek`, {}, JSON.stringify({
      userId: authStore.userId,
      currentTime: newTime
    }))
  }
}

function skipForward() {
  if (!videoRef.value) return
  const newTime = Math.min(duration.value, currentTime.value + 10)
  videoRef.value.currentTime = newTime
  if (isHost.value) {
    stompClient?.send(`/app/room/${roomId.value}/seek`, {}, JSON.stringify({
      userId: authStore.userId,
      currentTime: newTime
    }))
  }
}

function toggleMute() {
  if (!videoRef.value) return
  isMuted.value = !isMuted.value
  videoRef.value.muted = isMuted.value
}

function setVolume() {
  if (!videoRef.value) return
  videoRef.value.volume = volume.value
}

function toggleFullscreen() {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
    isFullscreen.value = true
  } else {
    document.exitFullscreen()
    isFullscreen.value = false
  }
}

async function sendDanmaku() {
  if (!danmakuContent.value.trim()) return

  try {
    await danmakuApi.sendDanmaku(roomId.value, danmakuContent.value)
    danmakuContent.value = ''
  } catch (error) {
    ElMessage.error('发送弹幕失败')
  }
}

function scrollDanmaku() {
  if (danmakuContainerRef.value) {
    danmakuContainerRef.value.scrollTop = danmakuContainerRef.value.scrollHeight
  }
}

function formatTime(seconds) {
  if (!seconds || isNaN(seconds)) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

function goBack() {
  router.push('/rooms')
}

function shareRoom() {
  const url = window.location.href
  navigator.clipboard.writeText(url)
  ElMessage.success('房间链接已复制到剪贴板')
}

onMounted(async () => {
  await loadRoom()
  loadRoomState()
  loadDanmaku()
  connectWebSocket()

  syncInterval = setInterval(() => {
    if (isHost.value && videoRef.value && isPlaying.value) {
      stompClient?.send(`/app/room/${roomId.value}/sync`, {}, JSON.stringify({
        userId: authStore.userId,
        currentTime: currentTime.value,
        isPlaying: isPlaying.value
      }))
    }
  }, 3000)
})

onUnmounted(() => {
  if (stompClient) {
    stompClient.send(`/app/room/${roomId.value}/leave`, {}, JSON.stringify({
      userId: authStore.userId,
      username: authStore.username
    }))
    stompClient.disconnect()
  }
  if (syncInterval) {
    clearInterval(syncInterval)
  }
})
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.room-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #0a0a0f 0%, #1a1a2e 50%, #16213e 100%);
  position: relative;
  overflow-x: hidden;
}

.bg-gradient-orbs {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
  z-index: 0;
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.3;
  animation: float 20s ease-in-out infinite;
}

.orb-1 {
  width: 600px;
  height: 600px;
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%);
  top: -200px;
  right: -200px;
  animation-delay: 0s;
}

.orb-2 {
  width: 500px;
  height: 500px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  bottom: -150px;
  left: -150px;
  animation-delay: -5s;
}

.orb-3 {
  width: 400px;
  height: 400px;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: -10s;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  25% { transform: translate(50px, -50px) scale(1.1); }
  50% { transform: translate(-30px, 30px) scale(0.95); }
  75% { transform: translate(-50px, -30px) scale(1.05); }
}

.glass-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(10, 10, 15, 0.8);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.header-content {
  max-width: 1600px;
  margin: 0 auto;
  padding: 16px 24px;
  display: flex;
  align-items: center;
  gap: 24px;
}

.back-button {
  display: flex;
  align-items: center;
  gap: 8px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: white;
  padding: 10px 20px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
}

.back-button:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateX(-4px);
}

.room-info {
  flex: 1;
}

.room-title-section {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.room-title {
  font-size: 20px;
  font-weight: 700;
  color: white;
}

.room-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
}

.room-code, .viewer-count {
  display: flex;
  align-items: center;
  gap: 6px;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.action-btn {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  color: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.action-btn:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: scale(1.05);
}

.main-content {
  position: relative;
  z-index: 2;
  padding: 24px;
  max-width: 1600px;
  margin: 0 auto;
}

.room-layout {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 24px;
}

.glass-card {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  overflow: hidden;
}

.player-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.video-container {
  position: relative;
  background: #000;
  border-radius: 20px;
  overflow: hidden;
  aspect-ratio: 16 / 9;
}

.video-container video {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.video-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.video-overlay:hover .play-button-large {
  transform: scale(1.1);
}

.play-button-large {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(102, 126, 234, 0.9);
  border-radius: 50%;
  color: white;
  transition: all 0.3s ease;
}

.buffering-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
}

.buffering-spinner {
  width: 60px;
  height: 60px;
  border: 4px solid rgba(255, 255, 255, 0.1);
  border-top-color: #ff6b6b;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.player-controls {
  padding: 20px 24px;
}

.progress-section {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.time-display {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
  min-width: 50px;
  font-family: monospace;
}

.progress-bar-container {
  flex: 1;
  height: 24px;
  display: flex;
  align-items: center;
  cursor: pointer;
}

.progress-bar-container.disabled {
  cursor: not-allowed;
  opacity: 0.5;
}

.progress-bar {
  width: 100%;
  height: 6px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 3px;
  position: relative;
  overflow: visible;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #ff6b6b, #ff8e53);
  border-radius: 3px;
  transition: width 0.1s linear;
}

.progress-handle {
  position: absolute;
  top: 50%;
  transform: translate(-50%, -50%);
  width: 16px;
  height: 16px;
  background: white;
  border-radius: 50%;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
  transition: transform 0.2s ease;
}

.progress-bar-container:hover .progress-handle {
  transform: translate(-50%, -50%) scale(1.2);
}

.controls-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.controls-left, .controls-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.controls-center {
  display: flex;
  align-items: center;
}

.control-btn {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  color: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.control-btn:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.15);
  transform: scale(1.05);
}

.control-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.sync-status {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: rgba(255, 107, 107, 0.2);
  border-radius: 20px;
  font-size: 13px;
  color: #ff6b6b;
  transition: all 0.3s ease;
}

.sync-status.synced {
  background: rgba(74, 222, 128, 0.2);
  color: #4ade80;
}

.volume-control {
  display: flex;
  align-items: center;
  gap: 8px;
}

.volume-slider {
  width: 80px;
  height: 4px;
  -webkit-appearance: none;
  appearance: none;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 2px;
  outline: none;
}

.volume-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  appearance: none;
  width: 14px;
  height: 14px;
  background: white;
  border-radius: 50%;
  cursor: pointer;
}

.sidebar-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.members-panel, .danmaku-panel {
  display: flex;
  flex-direction: column;
}

.panel-header {
  padding: 16px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.panel-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 15px;
  font-weight: 600;
  color: white;
}

.member-count {
  padding: 2px 10px;
  background: rgba(102, 126, 234, 0.2);
  border-radius: 10px;
  font-size: 12px;
  font-weight: normal;
}

.members-list {
  padding: 12px;
  max-height: 280px;
  overflow-y: auto;
}

.member-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 12px;
  transition: background 0.2s ease;
}

.member-item:hover {
  background: rgba(255, 255, 255, 0.05);
}

.member-item.host {
  background: rgba(102, 126, 234, 0.1);
}

.member-avatar {
  position: relative;
}

.member-avatar img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.online-indicator {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 12px;
  height: 12px;
  background: #4ade80;
  border: 2px solid rgba(26, 26, 46, 1);
  border-radius: 50%;
}

.member-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.member-name {
  font-size: 14px;
  font-weight: 500;
  color: white;
}

.member-role {
  font-size: 11px;
  color: #ff6b6b;
}

.empty-members, .empty-danmaku {
  padding: 32px;
  text-align: center;
  color: rgba(255, 255, 255, 0.4);
}

.danmaku-display {
  flex: 1;
  padding: 16px;
  max-height: 300px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.danmaku-item {
  font-size: 14px;
  line-height: 1.5;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.5);
  animation: danmakuFadeIn 0.3s ease;
}

@keyframes danmakuFadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.danmaku-author {
  font-weight: 600;
  margin-right: 6px;
}

.danmaku-input-section {
  display: flex;
  gap: 8px;
  padding: 16px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.danmaku-input {
  flex: 1;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  color: white;
  font-size: 14px;
  outline: none;
  transition: all 0.3s ease;
}

.danmaku-input:focus {
  border-color: #ff6b6b;
  background: rgba(102, 126, 234, 0.1);
}

.danmaku-input::placeholder {
  color: rgba(255, 255, 255, 0.4);
}

.danmaku-send-btn {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ff6b6b, #ff8e53);
  border: none;
  border-radius: 12px;
  color: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.danmaku-send-btn:hover:not(:disabled) {
  transform: scale(1.05);
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.4);
}

.danmaku-send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.loading-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.9);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  gap: 16px;
}

.loading-spinner {
  width: 48px;
  height: 48px;
  border: 3px solid rgba(255, 255, 255, 0.1);
  border-top-color: #ff6b6b;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

.loading-overlay p {
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
}

@media (max-width: 1200px) {
  .room-layout {
    grid-template-columns: 1fr;
  }

  .sidebar-section {
    flex-direction: row;
  }

  .members-panel, .danmaku-panel {
    flex: 1;
  }
}

@media (max-width: 768px) {
  .header-content {
    flex-wrap: wrap;
  }

  .room-info {
    order: 3;
    width: 100%;
    margin-top: 12px;
  }

  .sidebar-section {
    flex-direction: column;
  }

  .controls-center {
    display: none;
  }

  .volume-slider {
    display: none;
  }
}
</style>
