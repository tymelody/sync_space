<template>
  <div class="topic-page">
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
        <div class="header-title-section">
          <h1 class="header-title">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
              <path d="M20.59 13.41L13.42 20.58C13.2343 20.766 13.0137 20.9135 12.7709 21.0141C12.5281 21.1148 12.2678 21.1666 12.005 21.1666C11.7422 21.1666 11.4819 21.1148 11.2391 21.0141C10.9963 20.9135 10.7757 20.766 10.59 20.58L2 12V2H12L20.58 10.58C20.766 10.7757 20.9135 10.9963 21.0141 11.2391C21.1148 11.4819 21.1666 11.7422 21.1666 12.005C21.1666 12.2678 21.1148 12.5281 21.0141 12.7709C20.9135 13.0137 20.766 13.2343 20.58 13.43" stroke="currentColor" stroke-width="2"/>
              <circle cx="7" cy="7" r="1.5" stroke="currentColor" stroke-width="2"/>
            </svg>
            #{{ topicName }}
          </h1>
          <span class="topic-count">{{ notes.length }} 篇笔记</span>
        </div>
        <button class="follow-topic-btn" v-if="authStore.isLoggedIn" @click="handleFollow" :class="{ following: isFollowing }">
          {{ isFollowing ? '已关注' : '关注话题' }}
        </button>
      </div>
    </header>

    <main class="main-content">
      <div class="topic-hero glass-card">
        <div class="hero-icon">
          <svg width="48" height="48" viewBox="0 0 24 24" fill="none">
            <path d="M20.59 13.41L13.42 20.58C13.2343 20.766 13.0137 20.9135 12.7709 21.0141C12.5281 21.1148 12.2678 21.1666 12.005 21.1666C11.7422 21.1666 11.4819 21.1148 11.2391 21.0141C10.9963 20.9135 10.7757 20.766 10.59 20.58L2 12V2H12L20.58 10.58C20.766 10.7757 20.9135 10.9963 21.0141 11.2391C21.1148 11.4819 21.1666 11.7422 21.1666 12.005C21.1666 12.2678 21.1148 12.5281 21.0141 12.7709C20.9135 13.0137 20.766 13.2343 20.58 13.43" stroke="#ff6b6b" stroke-width="2"/>
            <circle cx="7" cy="7" r="1.5" stroke="#ff6b6b" stroke-width="2"/>
          </svg>
        </div>
        <div class="hero-stats">
          <div class="stat-item">
            <span class="stat-value">{{ notes.length }}</span>
            <span class="stat-label">笔记</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">{{ viewCount }}</span>
            <span class="stat-label">浏览</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">{{ followerCount }}</span>
            <span class="stat-label">关注</span>
          </div>
        </div>
      </div>

      <div class="notes-section">
        <div class="notes-grid" v-if="notes.length > 0">
          <div
            v-for="note in notes"
            :key="note.id"
            class="note-card glass-card"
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
              <div class="note-author">
                <img :src="note.author?.avatar || defaultAvatar" alt="" class="author-avatar"/>
                <span class="author-name">{{ note.author?.username }}</span>
              </div>
              <div class="note-stats">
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
        </div>

        <div class="empty-state glass-card" v-else>
          <svg width="80" height="80" viewBox="0 0 24 24" fill="none">
            <path d="M20.59 13.41L13.42 20.58C13.2343 20.766 13.0137 20.9135 12.7709 21.0141C12.5281 21.1148 12.2678 21.1666 12.005 21.1666C11.7422 21.1666 11.4819 21.1148 11.2391 21.0141C10.9963 20.9135 10.7757 20.766 10.59 20.58L2 12V2H12L20.58 10.58C20.766 10.7757 20.9135 10.9963 21.0141 11.2391C21.1148 11.4819 21.1666 11.7422 21.1666 12.005C21.1666 12.2678 21.1148 12.5281 21.0141 12.7709C20.9135 13.0137 20.766 13.2343 20.58 13.43" stroke="currentColor" stroke-width="1.5"/>
            <circle cx="7" cy="7" r="1.5" stroke="currentColor" stroke-width="1.5"/>
          </svg>
          <p>暂无相关笔记</p>
          <span class="empty-hint">成为第一个发布相关笔记的人吧！</span>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { noteApi, searchApi } from '@/api'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const notes = ref([])
const isFollowing = ref(false)
const viewCount = ref(0)
const followerCount = ref(0)
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'

const topicName = computed(() => route.params.name)

function parsedMedia(mediaUrls) {
  try {
    const urls = JSON.parse(mediaUrls)
    return Array.isArray(urls) ? urls : []
  } catch {
    return []
  }
}

async function loadNotes() {
  try {
    const response = await searchApi.searchByTag(topicName.value)
    if (response.data.code === 200) {
      notes.value = response.data.data || []
    }
  } catch (error) {
    console.error('加载笔记失败', error)
  }
}

async function handleFollow() {
  if (!authStore.isLoggedIn) {
    router.push('/login')
    return
  }
  isFollowing.value = !isFollowing.value
  ElMessage.success(isFollowing.value ? '关注成功' : '取消关注')
}

onMounted(() => {
  loadNotes()
})
</script>

<style scoped>
* { margin: 0; padding: 0; box-sizing: border-box; }
.topic-page { min-height: 100vh; background: linear-gradient(135deg, #0a0a0f 0%, #1a1a2e 50%, #16213e 100%); position: relative; }
.bg-gradient-orbs { position: fixed; top: 0; left: 0; width: 100%; height: 100%; pointer-events: none; overflow: hidden; z-index: 0; }
.orb { position: absolute; border-radius: 50%; filter: blur(80px); opacity: 0.3; animation: float 20s ease-in-out infinite; }
.orb-1 { width: 600px; height: 600px; background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%); top: -200px; right: -200px; }
.orb-2 { width: 500px; height: 500px; background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); bottom: -150px; left: -150px; animation-delay: -5s; }
.orb-3 { width: 400px; height: 400px; background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); top: 50%; left: 50%; transform: translate(-50%, -50%); animation-delay: -10s; }
@keyframes float { 0%, 100% { transform: translate(0, 0) scale(1); } 25% { transform: translate(50px, -50px) scale(1.1); } 50% { transform: translate(-30px, 30px) scale(0.95); } 75% { transform: translate(-50px, -30px) scale(1.05); } }

.glass-header { position: sticky; top: 0; z-index: 100; background: rgba(10, 10, 15, 0.8); backdrop-filter: blur(20px); border-bottom: 1px solid rgba(255, 255, 255, 0.1); }
.header-content { max-width: 1000px; margin: 0 auto; padding: 16px 24px; display: flex; align-items: center; justify-content: space-between; }
.back-button { display: flex; align-items: center; gap: 8px; background: rgba(255, 255, 255, 0.1); border: 1px solid rgba(255, 255, 255, 0.1); color: white; padding: 10px 20px; border-radius: 12px; cursor: pointer; transition: all 0.3s ease; font-size: 14px; }
.back-button:hover { background: rgba(255, 255, 255, 0.2); transform: translateX(-4px); }
.header-title-section { display: flex; flex-direction: column; gap: 4px; }
.header-title { display: flex; align-items: center; gap: 10px; font-size: 20px; font-weight: 700; color: white; }
.topic-count { font-size: 13px; color: rgba(255, 255, 255, 0.5); }
.follow-topic-btn { padding: 10px 24px; background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%); border: none; border-radius: 12px; color: white; font-size: 14px; font-weight: 600; cursor: pointer; transition: all 0.3s ease; }
.follow-topic-btn:hover { transform: scale(1.05); box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4); }
.follow-topic-btn.following { background: rgba(255, 255, 255, 0.1); border: 1px solid rgba(255, 255, 255, 0.2); }

.main-content { position: relative; z-index: 2; max-width: 1000px; margin: 0 auto; padding: 32px 24px; }
.glass-card { background: rgba(255, 255, 255, 0.05); backdrop-filter: blur(20px); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 24px; }

.topic-hero { padding: 40px; margin-bottom: 32px; display: flex; align-items: center; gap: 32px; }
.hero-icon { width: 80px; height: 80px; display: flex; align-items: center; justify-content: center; background: rgba(102, 126, 234, 0.1); border-radius: 20px; }
.hero-stats { display: flex; gap: 48px; }
.stat-item { text-align: center; }
.stat-value { display: block; font-size: 28px; font-weight: 800; color: white; margin-bottom: 4px; }
.stat-label { font-size: 13px; color: rgba(255, 255, 255, 0.5); }

.notes-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 20px; }
.note-card { padding: 0; overflow: hidden; cursor: pointer; transition: all 0.3s ease; }
.note-card:hover { transform: translateY(-8px); box-shadow: 0 20px 40px rgba(0, 0, 0, 0.4); }
.note-media { position: relative; aspect-ratio: 1; overflow: hidden; }
.note-media img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.5s ease; }
.note-card:hover .note-media img { transform: scale(1.1); }
.note-type-badge { position: absolute; top: 12px; right: 12px; width: 28px; height: 28px; display: flex; align-items: center; justify-content: center; background: rgba(255, 107, 107, 0.9); border-radius: 50%; color: white; }
.note-info { padding: 16px; }
.note-title { font-size: 15px; font-weight: 600; color: white; margin-bottom: 12px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.note-author { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }
.author-avatar { width: 24px; height: 24px; border-radius: 50%; object-fit: cover; }
.author-name { font-size: 13px; color: rgba(255, 255, 255, 0.7); }
.note-stats { display: flex; gap: 16px; }
.note-stat { display: flex; align-items: center; gap: 4px; font-size: 13px; color: rgba(255, 255, 255, 0.5); }

.empty-state { text-align: center; padding: 80px 32px; color: rgba(255, 255, 255, 0.4); }
.empty-state svg { margin-bottom: 24px; opacity: 0.5; }
.empty-state p { font-size: 18px; margin-bottom: 8px; color: rgba(255, 255, 255, 0.6); }
.empty-hint { font-size: 14px; }

@media (max-width: 768px) {
  .topic-hero { flex-direction: column; text-align: center; padding: 32px; }
  .hero-stats { justify-content: center; }
  .notes-grid { grid-template-columns: repeat(2, 1fr); gap: 12px; }
}
</style>
