<template>
  <div class="profile-page">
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
        <div class="header-title" v-if="isOwnProfile">个人主页</div>
        <div class="header-actions" v-if="isOwnProfile">
          <button class="action-btn" @click="$router.push('/settings')">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
              <path d="M12 15C13.6569 15 15 13.6569 15 12C15 10.3431 13.6569 9 12 9C10.3431 9 9 10.3431 9 12C9 13.6569 10.3431 15 12 15Z" stroke="currentColor" stroke-width="2"/>
              <path d="M19.4 15C19.2669 15.3016 19.2272 15.6362 19.286 15.9606C19.3448 16.285 19.4995 16.5843 19.73 16.82L19.79 16.88C19.976 17.0657 20.1235 17.2863 20.2241 17.5291C20.3248 17.7719 20.3766 18.0322 20.3766 18.295C20.3766 18.5578 20.3248 18.8181 20.2241 19.0609C20.1235 19.3037 19.976 19.5243 19.79 19.71C19.6043 19.896 19.3837 20.0435 19.1409 20.1441C18.8981 20.2448 18.6378 20.2966 18.375 20.2966C18.1122 20.2966 17.8519 20.2448 17.6091 20.1441C17.3663 20.0435 17.1457 19.896 16.96 19.71L16.9 19.65C16.6643 19.4195 16.365 19.2648 16.0406 19.206C15.7162 19.1472 15.3816 19.1869 15.08 19.32C14.7842 19.4468 14.532 19.6572 14.3543 19.9255C14.1766 20.1938 14.0813 20.5082 14.08 20.83V21C14.08 21.5304 13.8693 22.0391 13.4942 22.4142C13.1191 22.7893 12.6104 23 12.08 23C11.5496 23 11.0409 22.7893 10.6658 22.4142C10.2907 22.0391 10.08 21.5304 10.08 21V20.91C10.0723 20.579 9.96512 20.258 9.77251 19.9887C9.5799 19.7194 9.31074 19.5143 9 19.4C8.69838 19.2669 8.36381 19.2272 8.03941 19.286C7.71502 19.3448 7.41568 19.4995 7.18 19.73L7.12 19.79C6.93425 19.976 6.71368 20.1235 6.47088 20.2241C6.22808 20.3248 5.96783 20.3766 5.705 20.3766C5.44217 20.3766 5.18192 20.3248 4.93912 20.2241C4.69632 20.1235 4.47575 19.976 4.29 19.79C4.10405 19.6043 3.95653 19.3837 3.85588 19.1409C3.75523 18.8981 3.70343 18.6378 3.70343 18.375C3.70343 18.1122 3.75523 17.8519 3.85588 17.6091C3.95653 17.3663 4.10405 17.1457 4.29 16.96L4.35 16.9C4.58054 16.6643 4.73519 16.365 4.794 16.0406C4.85282 15.7162 4.81312 15.3816 4.68 15.08C4.55324 14.7842 4.34276 14.532 4.07447 14.3543C3.80618 14.1766 3.49179 14.0813 3.17 14.08H3C2.46957 14.08 1.96086 13.8693 1.58579 13.4942C1.21071 13.1191 1 12.6104 1 12.08C1 11.5496 1.21071 11.0409 1.58579 10.6658C1.96086 10.2907 2.46957 10.08 3 10.08H3.09C3.42099 10.0723 3.742 9.96512 4.0113 9.77251C4.28059 9.5799 4.48572 9.31074 4.6 9C4.73312 8.69838 4.77282 8.36381 4.714 8.03941C4.65519 7.71502 4.50054 7.41568 4.27 7.18L4.21 7.12C4.02405 6.93425 3.87653 6.71368 3.77588 6.47088C3.67523 6.22808 3.62343 5.96783 3.62343 5.705C3.62343 5.44217 3.67523 5.18192 3.77588 4.93912C3.87653 4.69632 4.02405 4.47575 4.21 4.29C4.39575 4.10405 4.61632 3.95653 4.85912 3.85588C5.10192 3.75523 5.36217 3.70343 5.625 3.70343C5.88783 3.70343 6.14808 3.75523 6.39088 3.85588C6.63368 3.95653 6.85425 4.10405 7.04 4.29L7.1 4.35C7.33568 4.58054 7.63502 4.73519 7.95941 4.794C8.28381 4.85282 8.61838 4.81312 8.92 4.68H9C9.29577 4.55324 9.54802 4.34276 9.72569 4.07447C9.90337 3.80618 9.99872 3.49179 10 3.17V3C10 2.46957 10.2107 1.96086 10.5858 1.58579C10.9609 1.21071 11.4696 1 12 1C12.5304 1 13.0391 1.21071 13.4142 1.58579C13.7893 1.96086 14 2.46957 14 3V3.09C14.0013 3.41179 14.0966 3.72618 14.2743 3.99447C14.452 4.26276 14.7042 4.47324 15 4.6C15.3016 4.73312 15.6362 4.77282 15.9606 4.714C16.285 4.65519 16.5843 4.50054 16.82 4.27L16.88 4.21C17.0657 4.02405 17.2863 3.87653 17.5291 3.77588C17.7719 3.67523 18.0322 3.62343 18.295 3.62343C18.5578 3.62343 18.8181 3.67523 19.0609 3.77588C19.3037 3.87653 19.5243 4.02405 19.71 4.21C19.896 4.39575 20.0435 4.61632 20.1441 4.85912C20.2448 5.10192 20.2966 5.36217 20.2966 5.625C20.2966 5.88783 20.2448 6.14808 20.1441 6.39088C20.0435 6.63368 19.896 6.85425 19.71 7.04L19.65 7.1C19.4195 7.33568 19.2648 7.63502 19.206 7.95941C19.1472 8.28381 19.1869 8.61838 19.32 8.92V9C19.4468 9.29577 19.6572 9.54802 19.9255 9.72569C20.1938 9.90337 20.5082 9.99872 20.83 10H21C21.5304 10 22.0391 10.2107 22.4142 10.5858C22.7893 10.9609 23 11.4696 23 12C23 12.5304 22.7893 13.0391 22.4142 13.4142C22.0391 13.7893 21.5304 14 21 14H20.91C20.5882 14.0013 20.2738 14.0966 20.0055 14.2743C19.7372 14.452 19.5268 14.7042 19.4 15Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </button>
        </div>
      </div>
    </header>

    <main class="main-content" v-if="user">
      <div class="profile-header glass-card">
        <div class="profile-cover">
          <div class="cover-gradient"></div>
        </div>
        <div class="profile-info-section">
          <div class="avatar-container">
            <img :src="user.avatar || defaultAvatar" alt="avatar" class="profile-avatar"/>
            <div class="avatar-ring"></div>
          </div>
          <div class="profile-details">
            <div class="name-row">
              <h1 class="profile-name">{{ user.username }}</h1>
              <div class="verified-badge" v-if="user.verified">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                  <path d="M22 11.08V12C21.9988 14.7564 21.3005 17.4508 20.0093 19.7745C18.7182 22.0981 16.9033 23.9992 14.7914 25.2024C12.6795 26.4056 10.3483 26.8554 8.04817 26.5097C5.74804 26.1641 3.58845 25.039 1.83879 23.2847C0.0891243 21.5303 -0.290321 19.0211 0.137887 16.5952C0.566095 14.1692 1.69798 11.9689 3.33884 10.3447C4.9797 8.72042 7.04129 7.773 9.22 7.64" stroke="#667eea" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <path d="M22 4L12 14.01L9 11.01" stroke="#667eea" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
              </div>
            </div>
            <p class="profile-bio">{{ user.bio || '这个人很懒，什么都没写' }}</p>
            <div class="profile-tags" v-if="user.tags">
              <span v-for="tag in parsedTags" :key="tag" class="profile-tag">{{ tag }}</span>
            </div>
          </div>
          <div class="profile-actions">
            <button
              v-if="!isOwnProfile && authStore.isLoggedIn"
              class="follow-btn"
              :class="{ following: isFollowing }"
              @click="handleFollow"
            >
              <span v-if="!isFollowing">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
                  <path d="M12 5V19M5 12H19" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                </svg>
                关注
              </span>
              <span v-else>
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
                  <path d="M20 6L9 17L4 12" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
                已关注
              </span>
            </button>
            <button v-if="isOwnProfile" class="edit-btn" @click="$router.push('/settings')">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
                <path d="M11 4H4C3.46957 4 2.96086 4.21071 2.58579 4.58579C2.21071 4.96086 2 5.46957 2 6V20C2 20.5304 2.21071 21.0391 2.58579 21.4142C2.96086 21.7893 3.46957 22 4 22H18C18.5304 22 19.0391 21.7893 19.4142 21.4142C19.7893 21.0391 20 20.5304 20 20V13" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M18.5 2.50001C18.8978 2.10219 19.4374 1.87869 20 1.87869C20.5626 1.87869 21.1022 2.10219 21.5 2.50001C21.8978 2.89784 22.1213 3.4374 22.1213 4.00001C22.1213 4.56262 21.8978 5.10219 21.5 5.50001L12 15L8 16L9 12L18.5 2.50001Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
              编辑资料
            </button>
          </div>
        </div>
        <div class="stats-row">
          <div class="stat-item" @click="activeTab = 'notes'">
            <span class="stat-value">{{ notes.length }}</span>
            <span class="stat-label">笔记</span>
          </div>
          <div class="stat-item clickable" @click="activeTab = 'followers'">
            <span class="stat-value">{{ followerCount }}</span>
            <span class="stat-label">粉丝</span>
          </div>
          <div class="stat-item clickable" @click="activeTab = 'following'">
            <span class="stat-value">{{ followingCount }}</span>
            <span class="stat-label">关注</span>
          </div>
          <div class="stat-item" v-if="!isOwnProfile">
            <span class="stat-value">{{ likeCount }}</span>
            <span class="stat-label">获赞</span>
          </div>
        </div>
      </div>

      <div class="content-tabs glass-card">
        <div class="tabs-header">
          <button
            v-for="tab in tabs"
            :key="tab.key"
            class="tab-btn"
            :class="{ active: activeTab === tab.key }"
            @click="activeTab = tab.key"
          >
            <component :is="tab.icon" />
            {{ tab.label }}
          </button>
        </div>

        <div class="tab-content">
          <div v-if="activeTab === 'notes'" class="notes-grid">
            <div
              v-for="note in notes"
              :key="note.id"
              class="note-card"
              @click="$router.push(`/note/${note.id}`)"
            >
              <div class="note-media" v-if="note.mediaUrls && parsedMedia(note.mediaUrls).length > 0">
                <img :src="parsedMedia(note.mediaUrls)[0]" alt="" />
                <div class="note-type-badge" v-if="note.type === 2">
                  <svg width="12" height="12" viewBox="0 0 24 24" fill="currentColor">
                    <polygon points="5 3 19 12 5 21 5 3"/>
                  </svg>
                </div>
              </div>
              <div class="note-info">
                <h4 class="note-title">{{ note.title }}</h4>
                <div class="note-meta">
                  <span class="note-stat">
                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                      <path d="M12 21.35L10.55 20.03C5.4 15.36 2 12.28 2 8.5C2 5.42 4.42 3 7.5 3C9.24 3 10.91 3.81 12 5.09C13.09 3.81 14.76 3 16.5 3C19.58 3 22 5.42 22 8.5C22 12.28 18.6 15.36 13.45 20.04L12 21.35Z" stroke="currentColor" stroke-width="2"/>
                    </svg>
                    {{ note.likeCount }}
                  </span>
                  <span class="note-stat">
                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                      <path d="M21 15C21 15.5304 20.7893 16.0391 20.4142 16.4142C20.0391 16.7893 19.5304 17 19 17H7L3 21V5C3 4.46957 3.21071 3.96086 3.58579 3.58579C3.96086 3.21071 4.46957 3 5 3H19C19.5304 3 20.0391 3.21071 20.4142 3.58579C20.7893 3.96086 21 4.46957 21 5V15Z" stroke="currentColor" stroke-width="2"/>
                    </svg>
                    {{ note.commentCount }}
                  </span>
                </div>
              </div>
            </div>
            <div v-if="notes.length === 0" class="empty-state">
              <svg width="64" height="64" viewBox="0 0 24 24" fill="none">
                <path d="M4 19.5C4 18.837 4.26339 18.2011 4.73223 17.7322C5.20107 17.2634 5.83696 17 6.5 17H20" stroke="currentColor" stroke-width="1.5"/>
                <path d="M6.5 2H20V22H6.5C5.83696 22 5.20107 21.7366 4.73223 21.2678C4.26339 20.7989 4 20.163 4 19.5V4.5C4 3.83696 4.26339 3.20107 4.73223 2.73223C5.20107 2.26339 5.83696 2 6.5 2Z" stroke="currentColor" stroke-width="1.5"/>
              </svg>
              <p>还没有发布笔记</p>
            </div>
          </div>

          <div v-if="activeTab === 'collections'" class="notes-grid">
            <div
              v-for="note in collections"
              :key="note.id"
              class="note-card"
              @click="$router.push(`/note/${note.id}`)"
            >
              <div class="note-media" v-if="note.mediaUrls && parsedMedia(note.mediaUrls).length > 0">
                <img :src="parsedMedia(note.mediaUrls)[0]" alt="" />
              </div>
              <div class="note-info">
                <h4 class="note-title">{{ note.title }}</h4>
                <div class="note-meta">
                  <span class="note-stat">
                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                      <path d="M12 21.35L10.55 20.03C5.4 15.36 2 12.28 2 8.5C2 5.42 4.42 3 7.5 3C9.24 3 10.91 3.81 12 5.09C13.09 3.81 14.76 3 16.5 3C19.58 3 22 5.42 22 8.5C22 12.28 18.6 15.36 13.45 20.04L12 21.35Z" stroke="currentColor" stroke-width="2"/>
                    </svg>
                    {{ note.likeCount }}
                  </span>
                </div>
              </div>
            </div>
            <div v-if="collections.length === 0" class="empty-state">
              <svg width="64" height="64" viewBox="0 0 24 24" fill="none">
                <path d="M19 21L12 16L5 21V5C5 4.46957 5.21071 3.96086 5.58579 3.58579C5.96086 3.21071 6.46957 3 7 3H17C17.5304 3 18.0391 3.21071 18.4142 3.58579C18.7893 3.96086 19 4.46957 19 5V21Z" stroke="currentColor" stroke-width="1.5"/>
              </svg>
              <p>还没有收藏</p>
            </div>
          </div>

          <div v-if="activeTab === 'rooms'" class="rooms-grid">
            <div
              v-for="room in rooms"
              :key="room.id"
              class="room-card"
              @click="$router.push(`/room/${room.id}`)"
            >
              <div class="room-cover">
                <img :src="getVideoThumbnail(room.mediaUrl)" alt="" />
                <div class="room-live-badge">
                  <span class="live-dot"></span>
                  直播中
                </div>
              </div>
              <div class="room-info">
                <h4 class="room-title">{{ room.title }}</h4>
                <span class="room-code">{{ room.roomCode }}</span>
              </div>
            </div>
            <div v-if="rooms.length === 0" class="empty-state">
              <svg width="64" height="64" viewBox="0 0 24 24" fill="none">
                <path d="M14.752 11.168L7.5 4.71601V21.284L14.752 14.832H21.5V4.71601L14.752 11.168Z" stroke="currentColor" stroke-width="1.5"/>
              </svg>
              <p>还没有创建房间</p>
            </div>
          </div>
        </div>
      </div>
    </main>

    <div class="loading-overlay" v-if="loading">
      <div class="loading-spinner"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, h } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { noteApi, roomApi, userApi } from '@/api'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const user = ref(null)
const notes = ref([])
const collections = ref([])
const rooms = ref([])

const activeTab = ref('notes')
const followerCount = ref(0)
const followingCount = ref(0)
const isFollowing = ref(false)
const likeCount = ref(0)
const loading = ref(true)

const notesPage = ref(1)
const collectionsPage = ref(1)
const hasMoreNotes = ref(true)
const hasMoreCollections = ref(true)

const userId = computed(() => route.params.userId || authStore.userId)
const isOwnProfile = computed(() => userId.value == authStore.userId)
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'

const parsedTags = computed(() => {
  if (!user.value?.tags) return []
  try {
    const tags = JSON.parse(user.value.tags)
    return Array.isArray(tags) ? tags : []
  } catch {
    return []
  }
})

const NotesIcon = {
  render() {
    return h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none' }, [
      h('path', { d: 'M4 19.5C4 18.837 4.26339 18.2011 4.73223 17.7322C5.20107 17.2634 5.83696 17 6.5 17H20', stroke: 'currentColor', 'stroke-width': 2 }),
      h('path', { d: 'M6.5 2H20V22H6.5C5.83696 22 5.20107 21.7366 4.73223 21.2678C4.26339 20.7989 4 20.163 4 19.5V4.5C4 3.83696 4.26339 3.20107 4.73223 2.73223C5.20107 2.26339 5.83696 2 6.5 2Z', stroke: 'currentColor', 'stroke-width': 2 })
    ])
  }
}

const CollectionsIcon = {
  render() {
    return h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none' }, [
      h('path', { d: 'M19 21L12 16L5 21V5C5 4.46957 5.21071 3.96086 5.58579 3.58579C5.96086 3.21071 6.46957 3 7 3H17C17.5304 3 18.0391 3.21071 18.4142 3.58579C18.7893 3.96086 19 4.46957 19 5V21Z', stroke: 'currentColor', 'stroke-width': 2 })
    ])
  }
}

const RoomsIcon = {
  render() {
    return h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none' }, [
      h('path', { d: 'M14.752 11.168L7.5 4.71601V21.284L14.752 14.832H21.5V4.71601L14.752 11.168Z', stroke: 'currentColor', 'stroke-width': 2 })
    ])
  }
}

const tabs = [
  { key: 'notes', label: '笔记', icon: NotesIcon },
  { key: 'collections', label: '收藏', icon: CollectionsIcon },
  { key: 'rooms', label: '房间', icon: RoomsIcon }
]

function parsedMedia(mediaUrls) {
  try {
    const urls = JSON.parse(mediaUrls)
    return Array.isArray(urls) ? urls : []
  } catch {
    return []
  }
}

async function loadUser() {
  try {
    const response = await userApi.getUser(userId.value)
    if (response.data.code === 200) {
      user.value = response.data.data
    }
  } catch (error) {
    ElMessage.error('加载用户信息失败')
  }
}

async function loadCounts() {
  try {
    const [followers, following] = await Promise.all([
      userApi.getFollowerCount(userId.value),
      userApi.getFollowingCount(userId.value)
    ])
    followerCount.value = followers.data.data || 0
    followingCount.value = following.data.data || 0
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}

async function checkFollowing() {
  if (!isOwnProfile.value && authStore.isLoggedIn) {
    try {
      const response = await userApi.isFollowing(userId.value)
      isFollowing.value = response.data.data || false
    } catch (error) {
      console.error('检查关注状态失败', error)
    }
  }
}

async function loadNotes() {
  try {
    const response = await noteApi.getUserNotes(userId.value, notesPage.value)
    if (response.data.code === 200) {
      const newNotes = response.data.data.records
      notes.value.push(...newNotes)
      hasMoreNotes.value = newNotes.length === 10
      notesPage.value++
    }
  } catch (error) {
    console.error('加载笔记失败', error)
  }
}

async function loadCollections() {
  try {
    const response = await noteApi.getUserCollections(userId.value, collectionsPage.value)
    if (response.data.code === 200) {
      const newCollections = response.data.data.records
      collections.value.push(...newCollections)
      hasMoreCollections.value = newCollections.length === 10
      collectionsPage.value++
    }
  } catch (error) {
    console.error('加载收藏失败', error)
  }
}

async function loadRooms() {
  try {
    const response = await roomApi.getUserRooms(userId.value)
    if (response.data.code === 200) {
      rooms.value = response.data.data.records || []
    }
  } catch (error) {
    console.error('加载房间失败', error)
  }
}

async function handleFollow() {
  if (!authStore.isLoggedIn) {
    router.push('/login')
    return
  }
  try {
    await userApi.follow(userId.value)
    isFollowing.value = !isFollowing.value
    followerCount.value += isFollowing.value ? 1 : -1
    ElMessage.success(isFollowing.value ? '关注成功' : '取消关注')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

function getVideoThumbnail(url) {
  if (url && (url.includes('mp4') || url.includes('video'))) {
    return 'https://picsum.photos/400/225?random=video'
  }
  return 'https://picsum.photos/400/225?random=music'
}

function goBack() {
  router.back()
}

watch(activeTab, (newTab) => {
  if (newTab === 'notes' && notes.value.length === 0) {
    loadNotes()
  } else if (newTab === 'collections' && collections.value.length === 0) {
    loadCollections()
  } else if (newTab === 'rooms' && rooms.value.length === 0) {
    loadRooms()
  }
})

onMounted(async () => {
  loading.value = true
  await Promise.all([loadUser(), loadCounts(), checkFollowing(), loadNotes()])
  loading.value = false

  if (route.query.tab) {
    activeTab.value = route.query.tab
  }
})
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.profile-page {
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
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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
  max-width: 1000px;
  margin: 0 auto;
  padding: 16px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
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

.header-title {
  font-size: 18px;
  font-weight: 600;
  color: white;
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
  max-width: 1000px;
  margin: 0 auto;
  padding: 32px 24px;
}

.glass-card {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 24px;
  overflow: hidden;
}

.profile-header {
  margin-bottom: 24px;
}

.profile-cover {
  height: 160px;
  position: relative;
  overflow: hidden;
}

.cover-gradient {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  opacity: 0.6;
}

.profile-info-section {
  display: flex;
  align-items: flex-start;
  gap: 24px;
  padding: 0 32px 24px;
  position: relative;
}

.avatar-container {
  position: relative;
  margin-top: -48px;
}

.profile-avatar {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid rgba(26, 26, 46, 1);
  position: relative;
  z-index: 2;
}

.avatar-ring {
  position: absolute;
  inset: -6px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea, #764ba2, #f093fb);
  z-index: 1;
  animation: ringPulse 3s ease-in-out infinite;
}

@keyframes ringPulse {
  0%, 100% { opacity: 0.5; transform: scale(1); }
  50% { opacity: 0.8; transform: scale(1.05); }
}

.profile-details {
  flex: 1;
  padding-top: 16px;
}

.name-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.profile-name {
  font-size: 28px;
  font-weight: 800;
  color: white;
}

.verified-badge {
  display: flex;
  align-items: center;
}

.profile-bio {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.7);
  margin-bottom: 16px;
  line-height: 1.6;
}

.profile-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.profile-tag {
  padding: 6px 14px;
  background: rgba(102, 126, 234, 0.15);
  border: 1px solid rgba(102, 126, 234, 0.3);
  border-radius: 20px;
  color: #667eea;
  font-size: 13px;
}

.profile-actions {
  padding-top: 16px;
}

.follow-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 28px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 12px;
  color: white;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.follow-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4);
}

.follow-btn.following {
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.edit-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 28px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  color: white;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.edit-btn:hover {
  background: rgba(255, 255, 255, 0.2);
}

.stats-row {
  display: flex;
  padding: 20px 32px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.stat-item {
  flex: 1;
  text-align: center;
  cursor: default;
}

.stat-item.clickable {
  cursor: pointer;
  transition: all 0.2s ease;
}

.stat-item.clickable:hover {
  transform: translateY(-2px);
}

.stat-value {
  display: block;
  font-size: 24px;
  font-weight: 800;
  color: white;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
}

.content-tabs {
  padding: 0;
}

.tabs-header {
  display: flex;
  padding: 0 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.tab-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 20px 24px;
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.5);
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  position: relative;
  transition: all 0.3s ease;
}

.tab-btn:hover {
  color: rgba(255, 255, 255, 0.8);
}

.tab-btn.active {
  color: white;
}

.tab-btn.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 24px;
  right: 24px;
  height: 3px;
  background: linear-gradient(90deg, #667eea, #764ba2);
  border-radius: 3px 3px 0 0;
}

.tab-content {
  padding: 24px;
}

.notes-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.note-card {
  background: rgba(255, 255, 255, 0.03);
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
}

.note-card:hover {
  transform: translateY(-4px);
  background: rgba(255, 255, 255, 0.08);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.3);
}

.note-media {
  position: relative;
  aspect-ratio: 1;
  overflow: hidden;
}

.note-media img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.note-card:hover .note-media img {
  transform: scale(1.1);
}

.note-type-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 107, 107, 0.9);
  border-radius: 50%;
  color: white;
}

.note-info {
  padding: 16px;
}

.note-title {
  font-size: 15px;
  font-weight: 600;
  color: white;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.note-meta {
  display: flex;
  gap: 16px;
}

.note-stat {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
}

.rooms-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 20px;
}

.room-card {
  background: rgba(255, 255, 255, 0.03);
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
}

.room-card:hover {
  transform: translateY(-4px);
  background: rgba(255, 255, 255, 0.08);
}

.room-cover {
  position: relative;
  aspect-ratio: 16 / 9;
  overflow: hidden;
}

.room-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.room-live-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: rgba(255, 107, 107, 0.9);
  border-radius: 20px;
  color: white;
  font-size: 12px;
  font-weight: 600;
}

.live-dot {
  width: 6px;
  height: 6px;
  background: white;
  border-radius: 50%;
  animation: livePulse 1s ease-in-out infinite;
}

@keyframes livePulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.room-info {
  padding: 16px;
}

.room-title {
  font-size: 15px;
  font-weight: 600;
  color: white;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.room-code {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
}

.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 64px 32px;
  color: rgba(255, 255, 255, 0.4);
}

.empty-state svg {
  margin-bottom: 16px;
  opacity: 0.5;
}

.loading-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.loading-spinner {
  width: 48px;
  height: 48px;
  border: 3px solid rgba(255, 255, 255, 0.1);
  border-top-color: #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

@media (max-width: 768px) {
  .profile-info-section {
    flex-direction: column;
    align-items: center;
    text-align: center;
    padding: 0 24px 24px;
  }

  .profile-details {
    padding-top: 12px;
  }

  .name-row {
    justify-content: center;
    flex-wrap: wrap;
  }

  .profile-tags {
    justify-content: center;
  }

  .profile-actions {
    padding-top: 12px;
  }

  .stats-row {
    padding: 16px;
  }

  .tabs-header {
    overflow-x: auto;
    padding: 0 12px;
  }

  .tab-btn {
    padding: 16px 16px;
    white-space: nowrap;
  }

  .notes-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .rooms-grid {
    grid-template-columns: 1fr;
  }
}
</style>
