<template>
  <div class="home" ref="homeRef">
    <div class="ambient-bg">
      <div class="gradient-orb orb-1"></div>
      <div class="gradient-orb orb-2"></div>
      <div class="gradient-orb orb-3"></div>
      <div class="floating-particles">
        <span v-for="i in 20" :key="i" class="particle" :style="getParticleStyle(i)"></span>
      </div>
    </div>

    <header class="glass-header" :class="{ scrolled: isScrolled }">
      <div class="header-inner">
        <div class="logo-section">
          <div class="logo-icon">
            <svg viewBox="0 0 40 40" fill="none">
              <circle cx="20" cy="20" r="18" stroke="url(#logoGrad)" stroke-width="3"/>
              <path d="M14 20L18 24L26 16" stroke="url(#logoGrad)" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/>
              <defs>
                <linearGradient id="logoGrad" x1="0" y1="0" x2="40" y2="40">
                  <stop offset="0%" stop-color="#ff6b6b"/>
                  <stop offset="100%" stop-color="#ff8e8e"/>
                </linearGradient>
              </defs>
            </svg>
          </div>
          <div class="logo-text">
            <span class="brand">同频</span>
            <span class="tagline">SyncSpace</span>
          </div>
        </div>

        <div class="search-wrapper" @click="openSearch">
          <div class="search-box">
            <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="11" cy="11" r="8"/>
              <path d="m21 21-4.35-4.35"/>
            </svg>
            <span class="search-placeholder">探索 笔记 / 用户 / 话题...</span>
            <div class="search-shortcut">
              <kbd>⌘</kbd><kbd>K</kbd>
            </div>
          </div>
        </div>

        <nav class="nav-actions">
          <button class="nav-btn" @click="$router.push('/rooms')" title="同步影院">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="2" y="3" width="20" height="14" rx="2" ry="2"/>
              <line x1="8" y1="21" x2="16" y2="21"/>
              <line x1="12" y1="17" x2="12" y2="21"/>
            </svg>
          </button>

          <div class="notification-wrapper" v-if="authStore.isLoggedIn">
            <button class="nav-btn" @click="showNotifications = true" title="通知">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
                <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
              </svg>
              <span class="badge" v-if="unreadCount > 0">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
            </button>
          </div>

          <div class="user-menu" v-if="authStore.isLoggedIn" @click="showUserMenu = !showUserMenu">
            <div class="avatar-wrapper">
              <img :src="authStore.avatar" :alt="authStore.username" class="user-avatar" />
              <div class="online-indicator"></div>
            </div>
            <div class="user-dropdown glass-dropdown" v-if="showUserMenu">
              <div class="dropdown-header">
                <img :src="authStore.avatar" class="dropdown-avatar" />
                <div class="dropdown-info">
                  <span class="dropdown-name">{{ authStore.username }}</span>
                  <span class="dropdown-id">ID: {{ authStore.userId }}</span>
                </div>
              </div>
              <div class="dropdown-divider"></div>
              <button class="dropdown-item" @click="$router.push(`/profile/${authStore.userId}`)">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
                我的主页
              </button>
              <button class="dropdown-item" @click="$router.push(`/profile/${authStore.userId}?tab=collections`)">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M19 21l-7-5-7 5V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z"/></svg>
                我的收藏
              </button>
              <button class="dropdown-item" @click="$router.push('/publish')">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 5v14M5 12h14"/></svg>
                发布笔记
              </button>
              <button class="dropdown-item" @click="$router.push('/settings')">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z"/></svg>
                设置
              </button>
              <div class="dropdown-divider"></div>
              <button class="dropdown-item logout" @click="handleLogout">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" y1="12" x2="9" y2="12"/></svg>
                退出登录
              </button>
            </div>
          </div>

          <div class="auth-btns" v-else>
            <button class="btn-login" @click="$router.push('/login')">登录</button>
            <button class="btn-register" @click="$router.push('/register')">注册</button>
          </div>
        </nav>
      </div>
    </header>

    <div class="category-strip">
      <div class="category-scroll">
        <button
          v-for="cat in categories"
          :key="cat.key"
          class="category-btn"
          :class="{ active: activeCategory === cat.key }"
          @click="selectCategory(cat)"
        >
          <span class="cat-icon" v-html="cat.icon"></span>
          <span class="cat-name">{{ cat.label }}</span>
        </button>
      </div>
    </div>

    <main class="main-content">
      <div class="content-layout">
        <section class="feed-section">
          <div class="feed-tabs">
            <button
              v-for="tab in feedTabs"
              :key="tab.key"
              class="feed-tab"
              :class="{ active: activeFeed === tab.key }"
              @click="switchFeed(tab.key)"
            >
              {{ tab.label }}
            </button>
          </div>

          <div class="masonry-grid" v-loading="loading">
            <article
              v-for="(note, index) in notes"
              :key="note.id"
              class="note-card"
              :style="{ animationDelay: `${index * 0.05}s` }"
              @click="goToNote(note)"
            >
              <div class="card-media" v-if="note.mediaUrls && JSON.parse(note.mediaUrls).length > 0">
                <el-image
                  :src="JSON.parse(note.mediaUrls)[0]"
                  fit="cover"
                  class="card-image"
                  :lazy="true"
                />
                <div class="media-overlay">
                  <span class="media-count" v-if="JSON.parse(note.mediaUrls).length > 1">
                    <svg viewBox="0 0 24 24" fill="currentColor"><rect x="3" y="3" width="18" height="18" rx="2" ry="2"/><circle cx="8.5" cy="8.5" r="1.5"/><polyline points="21 15 16 10 5 21"/></svg>
                    {{ JSON.parse(note.mediaUrls).length }}
                  </span>
                  <span class="media-type video" v-if="note.type === 2">
                    <svg viewBox="0 0 24 24" fill="currentColor"><polygon points="5 3 19 12 5 21 5 3"/></svg>
                  </span>
                </div>
                <div class="card-likes">
                  <button class="like-btn" :class="{ liked: note.isLiked }" @click.stop="handleLike(note)">
                    <svg viewBox="0 0 24 24" :fill="note.isLiked ? 'currentColor' : 'none'" stroke="currentColor" stroke-width="2">
                      <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/>
                    </svg>
                  </button>
                  <span class="like-count">{{ note.likeCount || 0 }}</span>
                </div>
              </div>

              <div class="card-body">
                <h3 class="card-title">{{ note.title }}</h3>
                <div class="card-author">
                  <img :src="note.author?.avatar" class="author-avatar" />
                  <span class="author-name">{{ note.author?.username }}</span>
                </div>
              </div>

              <div class="card-tags" v-if="note.tags">
                <span class="tag" v-for="tag in JSON.parse(note.tags).slice(0, 2)" :key="tag">#{{ tag }}</span>
              </div>
            </article>
          </div>

          <div class="load-more-section" v-if="hasMore">
            <button class="load-more-btn" @click="loadMore" :loading="loading">
              <span v-if="!loading">加载更多</span>
              <span v-else class="loading-dots">
                <span></span><span></span><span></span>
              </span>
            </button>
          </div>

          <div class="end-section" v-else-if="notes.length > 0">
            <div class="end-line"></div>
            <span class="end-text">没有更多了</span>
            <div class="end-line"></div>
          </div>
        </section>

        <aside class="sidebar">
          <div class="sidebar-card trending-topics">
            <div class="card-header">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="23 6 13.5 15.5 8.5 10.5 1 18"/><polyline points="17 6 23 6 23 12"/></svg>
              <h3>热门话题</h3>
            </div>
            <div class="topic-list">
              <div
                v-for="(topic, idx) in hotTopics"
                :key="topic.name"
                class="topic-item"
                @click="$router.push(`/topic/${topic.name}`)"
              >
                <span class="topic-rank" :class="{ gold: idx === 0, silver: idx === 1, bronze: idx === 2 }">
                  {{ idx + 1 }}
                </span>
                <div class="topic-content">
                  <span class="topic-name">{{ topic.name }}</span>
                  <span class="topic-meta">{{ topic.count }} 浏览</span>
                </div>
                <div class="topic-trend" :class="{ up: topic.trending }">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="18 15 12 9 6 15"/>
                  </svg>
                </div>
              </div>
            </div>
          </div>

          <div class="sidebar-card live-rooms">
            <div class="card-header">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><polygon points="10 8 16 12 10 16 10 8" fill="currentColor"/></svg>
              <h3>正在直播</h3>
              <span class="live-badge">LIVE</span>
            </div>
            <div class="room-list">
              <div
                v-for="room in popularRooms"
                :key="room.id"
                class="room-card"
                @click="goToRoom(room)"
              >
                <div class="room-thumbnail">
                  <img :src="room.thumbnail || `https://picsum.photos/160/90?random=${room.id}`" />
                  <div class="room-overlay">
                    <span class="viewer-count">
                      <svg viewBox="0 0 24 24" fill="currentColor"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
                      {{ room.memberCount || 0 }}
                    </span>
                  </div>
                </div>
                <div class="room-info">
                  <h4>{{ room.title }}</h4>
                  <p>{{ room.host?.username }}</p>
                </div>
              </div>
            </div>
          </div>

          <div class="sidebar-card quick-actions" v-if="!authStore.isLoggedIn">
            <h3>开启同频之旅</h3>
            <p>加入我们，发现更多精彩内容</p>
            <button class="cta-btn" @click="$router.push('/register')">
              <span>立即加入</span>
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="5" y1="12" x2="19" y2="12"/><polyline points="12 5 19 12 12 19"/></svg>
            </button>
          </div>

          <div class="sidebar-card official">
            <div class="official-header">
              <img src="https://api.dicebear.com/7.x/avataaars/svg?seed=official" class="official-avatar" />
              <div>
                <h4>同频官方</h4>
                <span>官方账号</span>
              </div>
            </div>
            <p class="official-desc">欢迎来到同频！这里是官方信息发布平台，我们会不定期分享平台最新动态和活动信息。</p>
            <button class="follow-btn">+ 关注</button>
          </div>
        </aside>
      </div>
    </main>

    <Teleport to="body">
      <Transition name="search-modal">
        <div class="search-modal" v-if="showSearch" @click.self="showSearch = false">
          <div class="search-container">
            <div class="search-input-wrapper">
              <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="11" cy="11" r="8"/><path d="m21 21-4.35-4.35"/>
              </svg>
              <input
                ref="searchInputRef"
                v-model="searchKeyword"
                placeholder="搜索笔记、用户、话题..."
                @input="debounceSearch"
                class="search-input"
              />
              <button class="search-close" @click="showSearch = false">
                <kbd>ESC</kbd>
              </button>
            </div>

            <div class="search-results" v-if="searchResults.notes?.length || searchResults.users?.length">
              <div class="result-section" v-if="searchResults.notes?.length">
                <h4>笔记</h4>
                <div
                  v-for="note in searchResults.notes"
                  :key="note.id"
                  class="result-item"
                  @click="goToNote(note); showSearch = false"
                >
                  <img :src="JSON.parse(note.mediaUrls || '[]')[0]" class="result-thumb" v-if="note.mediaUrls && JSON.parse(note.mediaUrls).length > 0" />
                  <div class="result-info">
                    <span class="result-title">{{ note.title }}</span>
                    <span class="result-meta">{{ note.author?.username }} · {{ note.likeCount }}赞</span>
                  </div>
                </div>
              </div>
              <div class="result-section" v-if="searchResults.users?.length">
                <h4>用户</h4>
                <div
                  v-for="user in searchResults.users"
                  :key="user.id"
                  class="result-item"
                  @click="$router.push(`/profile/${user.id}`); showSearch = false"
                >
                  <img :src="user.avatar" class="result-avatar" />
                  <div class="result-info">
                    <span class="result-title">{{ user.username }}</span>
                    <span class="result-meta">{{ user.bio || '暂无简介' }}</span>
                  </div>
                </div>
              </div>
            </div>

            <div class="search-empty" v-else-if="searchKeyword && !searching">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <circle cx="11" cy="11" r="8"/><path d="m21 21-4.35-4.35"/>
              </svg>
              <p>未找到相关结果</p>
            </div>

            <div class="search-suggestions" v-else>
              <div class="suggestion-section" v-if="hotSearch.length">
                <h4>热门搜索</h4>
                <div class="suggestion-tags">
                  <span v-for="tag in hotSearch" :key="tag" class="suggestion-tag" @click="searchKeyword = tag; debounceSearch()">{{ tag }}</span>
                </div>
              </div>
              <div class="suggestion-section" v-if="searchHistory.length">
                <div class="history-header">
                  <h4>搜索历史</h4>
                  <button @click="clearHistory">清空</button>
                </div>
                <div class="suggestion-tags">
                  <span v-for="h in searchHistory" :key="h" class="suggestion-tag history" @click="searchKeyword = h; debounceSearch()">{{ h }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </Transition>

      <Teleport to="body">
        <Transition name="notification-drawer">
          <div class="notification-panel" v-if="showNotifications">
            <div class="panel-header">
              <h3>通知</h3>
              <button @click="markAllRead" v-if="notifications.length > 0">全部已读</button>
            </div>
            <div class="notification-list">
              <div
                v-for="notif in notifications"
                :key="notif.id"
                class="notification-item"
                :class="{ unread: !notif.isRead }"
                @click="handleNotificationClick(notif)"
              >
                <img :src="notif.fromAvatar || notif.fromUsername" class="notif-avatar" />
                <div class="notif-content">
                  <p><strong>{{ notif.fromUsername }}</strong> {{ notif.content }}</p>
                  <span class="notif-time">{{ formatTime(notif.createTime) }}</span>
                </div>
                <div class="unread-dot" v-if="!notif.isRead"></div>
              </div>
              <div class="empty-notif" v-if="notifications.length === 0">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.73 21a2 2 0 0 1-3.46 0"/>
                </svg>
                <p>暂无通知</p>
              </div>
            </div>
          </div>
        </Transition>
      </Teleport>

      <div class="panel-backdrop" v-if="showNotifications" @click="showNotifications = false"></div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { noteApi, roomApi, searchApi, notificationApi } from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

const notes = ref([])
const page = ref(1)
const size = 20
const hasMore = ref(true)
const loading = ref(false)
const isScrolled = ref(false)
const activeCategory = ref('all')
const activeFeed = ref('recommend')
const showSearch = ref(false)
const showNotifications = ref(false)
const showUserMenu = ref(false)
const searchKeyword = ref('')
const searching = ref(false)
const searchResults = ref({ notes: [], users: [] })
const searchHistory = ref(JSON.parse(localStorage.getItem('searchHistory') || '[]'))
const hotSearch = ref(['电影推荐', '学习打卡', '摄影技巧', '音乐分享', '美食探店'])
const notifications = ref([])
const unreadCount = ref(0)

const searchInputRef = ref()
const homeRef = ref()

let searchTimer = null
let notifTimer = null

const categories = [
  { key: 'all', label: '推荐', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/></svg>' },
  { key: 'movie', label: '影视', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="2" y="2" width="20" height="20" rx="2.18" ry="2.18"/><line x1="7" y1="2" x2="7" y2="22"/><line x1="17" y1="2" x2="17" y2="22"/><line x1="2" y1="12" x2="22" y2="12"/><line x1="2" y1="7" x2="7" y2="7"/><line x1="2" y1="17" x2="7" y2="17"/><line x1="17" y1="17" x2="22" y2="17"/><line x1="17" y1="7" x2="22" y2="7"/></svg>', tag: '电影' },
  { key: 'music', label: '音乐', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M9 18V5l12-2v13"/><circle cx="6" cy="18" r="3"/><circle cx="18" cy="16" r="3"/></svg>', tag: '音乐' },
  { key: 'study', label: '学习', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"/><path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"/></svg>', tag: '学习' },
  { key: 'photo', label: '摄影', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z"/><circle cx="12" cy="13" r="4"/></svg>', tag: '摄影' },
  { key: 'game', label: '游戏', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="2" y="6" width="20" height="12" rx="2"/><path d="M6 12h4"/><path d="M8 10v4"/><circle cx="16" cy="10" r="1" fill="currentColor"/><circle cx="18" cy="12" r="1" fill="currentColor"/></svg>', tag: '游戏' },
  { key: 'food', label: '美食', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M18 8h1a4 4 0 0 1 0 8h-1"/><path d="M2 8h16v9a4 4 0 0 1-4 4H6a4 4 0 0 1-4-4V8z"/><line x1="6" y1="1" x2="6" y2="4"/><line x1="10" y1="1" x2="10" y2="4"/><line x1="14" y1="1" x2="14" y2="4"/></svg>', tag: '美食' },
  { key: 'travel', label: '旅行', icon: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><polygon points="16.24 7.76 14.12 14.12 7.76 16.24 9.88 9.88 16.24 7.76"/></svg>', tag: '旅行' },
]

const feedTabs = [
  { key: 'recommend', label: '推荐' },
  { key: 'latest', label: '最新' },
  { key: 'following', label: '关注' },
]

const hotTopics = ref([
  { name: '电影推荐', count: '128.5万', trending: true },
  { name: '学习打卡', count: '98.3万', trending: true },
  { name: '摄影技巧', count: '86.7万', trending: false },
  { name: '音乐分享', count: '75.2万', trending: true },
  { name: '美食探店', count: '62.1万', trending: false },
])

const popularRooms = ref([])

function getParticleStyle(i) {
  return {
    left: `${Math.random() * 100}%`,
    animationDelay: `${Math.random() * 20}s`,
    animationDuration: `${15 + Math.random() * 10}s`
  }
}

async function loadNotes() {
  if (loading.value) return
  loading.value = true
  try {
    const cat = categories.find(c => c.key === activeCategory.value)
    const response = await noteApi.getFeed(page.value, size, cat?.tag || null)
    if (response.data.code === 200) {
      const newNotes = response.data.data.records
      if (page.value === 1) notes.value = newNotes
      else notes.value.push(...newNotes)
      hasMore.value = newNotes.length === size
      page.value++
    }
  } catch (error) {
    ElMessage.error('加载笔记失败')
  } finally {
    loading.value = false
  }
}

function loadMore() { loadNotes() }

function switchFeed(key) {
  activeFeed.value = key
  page.value = 1
  hasMore.value = true
  loadNotes()
}

function selectCategory(cat) {
  activeCategory.value = cat.key
  page.value = 1
  hasMore.value = true
  loadNotes()
}

async function loadPopularRooms() {
  try {
    const response = await roomApi.getRoomList(1, 5, 1)
    if (response.data.code === 200) {
      popularRooms.value = response.data.data.records
    }
  } catch (error) { console.error(error) }
}

async function loadNotifications() {
  if (!authStore.isLoggedIn) return
  try {
    const response = await notificationApi.getNotifications(1, 20)
    if (response.data.code === 200) notifications.value = response.data.data.records
    const countRes = await notificationApi.getUnreadCount()
    if (countRes.data.code === 200) unreadCount.value = countRes.data.data
  } catch (error) { console.error(error) }
}

function openSearch() {
  showSearch.value = true
  nextTick(() => searchInputRef.value?.focus())
}

function debounceSearch() {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(performSearch, 300)
}

async function performSearch() {
  if (!searchKeyword.value.trim()) { searchResults.value = { notes: [], users: [] }; return }
  searching.value = true
  try {
    const [notesRes, usersRes] = await Promise.all([
      searchApi.searchNotes(searchKeyword.value, 1, 10),
      searchApi.searchUsers(searchKeyword.value)
    ])
    searchResults.value = {
      notes: notesRes.data.data?.records || [],
      users: usersRes.data.data || []
    }
  } catch (error) { console.error(error) }
  finally { searching.value = false }
}

function clearHistory() {
  searchHistory.value = []
  localStorage.removeItem('searchHistory')
}

function addToHistory(kw) {
  if (!kw) return
  searchHistory.value = [kw, ...searchHistory.value.filter(h => h !== kw)].slice(0, 10)
  localStorage.setItem('searchHistory', JSON.stringify(searchHistory.value))
}

async function handleLike(note) {
  if (!authStore.isLoggedIn) { router.push('/login'); return }
  try {
    await noteApi.likeNote(note.id)
    note.isLiked = !note.isLiked
    note.likeCount = (note.likeCount || 0) + (note.isLiked ? 1 : -1)
  } catch (error) { ElMessage.error('操作失败') }
}

function goToNote(note) {
  addToHistory(searchKeyword.value)
  router.push(`/note/${note.id}`)
}

function goToRoom(room) {
  if (!authStore.isLoggedIn) { router.push('/login'); return }
  router.push(`/room/${room.id}`)
}

async function handleNotificationClick(notif) {
  if (!notif.isRead) {
    notif.isRead = true
    unreadCount.value = Math.max(0, unreadCount.value - 1)
    try { await notificationApi.markAsRead(notif.id) } catch (error) {}
  }
  if (notif.targetType === 'note') {
    router.push(`/note/${notif.targetId}`)
    showNotifications.value = false
  }
}

async function markAllRead() {
  try {
    await notificationApi.markAllAsRead()
    notifications.value.forEach(n => n.isRead = true)
    unreadCount.value = 0
  } catch (error) {}
}

function handleLogout() {
  authStore.logout()
  showUserMenu.value = false
  router.push('/')
}

function formatTime(time) {
  if (!time) return ''
  const diff = new Date() - new Date(time)
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  return `${Math.floor(diff / 86400000)}天前`
}

function handleScroll() {
  isScrolled.value = window.scrollY > 20
}

function handleClickOutside(e) {
  if (showUserMenu.value && !e.target.closest('.user-menu')) {
    showUserMenu.value = false
  }
}

onMounted(() => {
  loadNotes()
  loadPopularRooms()
  if (authStore.isLoggedIn) {
    loadNotifications()
    notifTimer = setInterval(loadNotifications, 30000)
  }
  window.addEventListener('scroll', handleScroll)
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  if (searchTimer) clearTimeout(searchTimer)
  if (notifTimer) clearInterval(notifTimer)
  window.removeEventListener('scroll', handleScroll)
  document.removeEventListener('click', handleClickOutside)
})
</script>

<style scoped>
.home {
  min-height: 100vh;
  background:
    radial-gradient(ellipse at 20% 0%, rgba(255, 107, 89, 0.15) 0%, transparent 50%),
    radial-gradient(ellipse at 80% 20%, rgba(255, 142, 94, 0.12) 0%, transparent 45%),
    radial-gradient(ellipse at 40% 80%, rgba(255, 179, 107, 0.1) 0%, transparent 50%),
    linear-gradient(180deg, #070b14 0%, #0d1526 40%, #111827 100%);
  position: relative;
  overflow-x: hidden;
}

.ambient-bg {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 0;
}

.gradient-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(120px);
  opacity: 0.5;
  will-change: transform;
}

.orb-1 {
  width: 700px;
  height: 700px;
  background: radial-gradient(circle, rgba(255, 99, 132, 0.35) 0%, rgba(255, 154, 139, 0.15) 40%, transparent 70%);
  top: -250px;
  right: -150px;
  animation: orbFloat1 22s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}

.orb-2 {
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(255, 142, 83, 0.28) 0%, rgba(255, 167, 119, 0.12) 45%, transparent 70%);
  bottom: 5%;
  left: -120px;
  animation: orbFloat2 28s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}

.orb-3 {
  width: 550px;
  height: 550px;
  background: radial-gradient(circle, rgba(255, 200, 87, 0.25) 0%, rgba(255, 216, 143, 0.1) 45%, transparent 70%);
  top: 35%;
  right: 18%;
  animation: orbFloat3 32s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}

@keyframes orbFloat1 {
  0%, 100% { transform: translate(0, 0) scale(1) rotate(0deg); }
  25% { transform: translate(-40px, 60px) scale(1.08) rotate(5deg); }
  50% { transform: translate(-80px, 20px) scale(1.12) rotate(-3deg); }
  75% { transform: translate(-30px, -40px) scale(1.05) rotate(2deg); }
}

@keyframes orbFloat2 {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(50px, -35px) scale(0.95); }
  66% { transform: translate(-25px, 45px) scale(1.05); }
}

@keyframes orbFloat3 {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(-30px, 50px) scale(1.06); }
}

.floating-particles {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.particle {
  position: absolute;
  width: 3px;
  height: 3px;
  background: rgba(255, 255, 255, 0.4);
  border-radius: 50%;
  box-shadow: 0 0 6px rgba(255, 255, 255, 0.3), 0 0 12px rgba(255, 142, 94, 0.2);
  animation: particleFloat linear infinite;
}

@keyframes particleFloat {
  0% { transform: translateY(100vh) translateX(0) scale(0); opacity: 0; }
  10% { opacity: 1; transform: translateY(90vh) translateX(10px) scale(1); }
  90% { opacity: 0.8; }
  100% { transform: translateY(-10vh) translateX(-20px) scale(0.5); opacity: 0; }
}

.glass-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(7, 11, 20, 0.75);
  backdrop-filter: blur(24px) saturate(180%);
  -webkit-backdrop-filter: blur(24px) saturate(180%);
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.glass-header.scrolled {
  background: rgba(7, 11, 20, 0.92);
  box-shadow:
    0 4px 30px rgba(0, 0, 0, 0.35),
    0 1px 3px rgba(0, 0, 0, 0.2),
    inset 0 -1px 0 rgba(255, 255, 255, 0.05);
}

.header-inner {
  max-width: 1400px;
  margin: 0 auto;
  padding: 16px 24px;
  display: flex;
  align-items: center;
  gap: 32px;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon svg {
  width: 40px;
  height: 40px;
}

.logo-text {
  display: flex;
  flex-direction: column;
}

.brand {
  font-size: 22px;
  font-weight: 800;
  background: linear-gradient(135deg, #ff6b6b, #ff8e8e);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  line-height: 1.2;
}

.tagline {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.5);
  letter-spacing: 2px;
  text-transform: uppercase;
}

.search-wrapper {
  flex: 1;
  max-width: 500px;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 13px 18px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.search-box::before {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(circle at var(--mouse-x, 50%) var(--mouse-y, 50%), rgba(255, 142, 94, 0.1), transparent 60%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.search-box:hover::before {
  opacity: 1;
}

.search-box:hover {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 142, 94, 0.25);
  transform: translateY(-2px);
  box-shadow:
    0 8px 25px rgba(0, 0, 0, 0.3),
    0 0 40px rgba(255, 142, 94, 0.08);
}

.search-icon {
  width: 20px;
  height: 20px;
  color: rgba(255, 255, 255, 0.5);
}

.search-placeholder {
  flex: 1;
  color: rgba(255, 255, 255, 0.4);
  font-size: 14px;
}

.search-shortcut {
  display: flex;
  gap: 4px;
}

.search-shortcut kbd {
  padding: 4px 8px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 6px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.nav-btn {
  width: 42px;
  height: 42px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 14px;
  cursor: pointer;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.nav-btn::after {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(circle at center, rgba(255, 142, 94, 0.2), transparent 70%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.nav-btn svg {
  width: 20px;
  height: 20px;
  color: rgba(255, 255, 255, 0.65);
  transition: all 0.3s ease;
  position: relative;
  z-index: 1;
}

.nav-btn:hover {
  background: rgba(255, 142, 94, 0.12);
  border-color: rgba(255, 142, 94, 0.35);
  transform: translateY(-3px) scale(1.05);
  box-shadow:
    0 8px 25px rgba(0, 0, 0, 0.3),
    0 0 30px rgba(255, 142, 94, 0.12);
}

.nav-btn:hover::after {
  opacity: 1;
}

.nav-btn:hover svg {
  color: #ff8e5e;
  transform: scale(1.1);
}

.badge {
  position: absolute;
  top: -6px;
  right: -6px;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  background: linear-gradient(135deg, #ff6b6b, #ff8e8e);
  border-radius: 10px;
  font-size: 11px;
  font-weight: 600;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-menu {
  position: relative;
}

.avatar-wrapper {
  position: relative;
  cursor: pointer;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  border: 2px solid rgba(255, 255, 255, 0.1);
  transition: all 0.3s ease;
}

.avatar-wrapper:hover .user-avatar {
  border-color: #ff6b6b;
  transform: scale(1.05);
}

.online-indicator {
  position: absolute;
  bottom: -2px;
  right: -2px;
  width: 12px;
  height: 12px;
  background: #4ade80;
  border: 2px solid #0a0a0f;
  border-radius: 50%;
}

.glass-dropdown {
  position: absolute;
  top: calc(100% + 12px);
  right: 0;
  width: 280px;
  background: rgba(20, 20, 30, 0.95);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  padding: 8px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.4);
}

.dropdown-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
}

.dropdown-avatar {
  width: 48px;
  height: 48px;
  border-radius: 12px;
}

.dropdown-info {
  display: flex;
  flex-direction: column;
}

.dropdown-name {
  font-weight: 600;
  color: white;
}

.dropdown-id {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.dropdown-divider {
  height: 1px;
  background: rgba(255, 255, 255, 0.1);
  margin: 8px 0;
}

.dropdown-item {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: transparent;
  border: none;
  border-radius: 10px;
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.dropdown-item svg {
  width: 18px;
  height: 18px;
}

.dropdown-item:hover {
  background: rgba(255, 107, 107, 0.2);
  color: #ff6b6b;
}

.dropdown-item.logout:hover {
  background: rgba(239, 68, 68, 0.2);
  color: #ef4444;
}

.auth-btns {
  display: flex;
  gap: 8px;
}

.btn-login, .btn-register {
  padding: 10px 20px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-login {
  background: transparent;
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: rgba(255, 255, 255, 0.8);
}

.btn-login:hover {
  border-color: #ff6b6b;
  color: #ff6b6b;
}

.btn-register {
  background: linear-gradient(135deg, #ff6b6b, #ff8e8e);
  border: none;
  color: white;
}

.btn-register:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(255, 107, 107, 0.4);
}

.category-strip {
  position: sticky;
  top: 73px;
  z-index: 99;
  background: rgba(10, 10, 15, 0.8);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.category-scroll {
  max-width: 1400px;
  margin: 0 auto;
  padding: 12px 24px;
  display: flex;
  gap: 8px;
  overflow-x: auto;
  scrollbar-width: none;
}

.category-scroll::-webkit-scrollbar { display: none; }

.category-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 11px 20px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 22px;
  color: rgba(255, 255, 255, 0.65);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.category-btn::before {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(circle at center, rgba(255, 142, 94, 0.15), transparent 70%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.cat-icon {
  display: flex;
  align-items: center;
  position: relative;
  z-index: 1;
}

.cat-icon :deep(svg) {
  width: 18px;
  height: 18px;
  transition: transform 0.3s ease;
}

.category-btn:hover {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 142, 94, 0.25);
  color: white;
  transform: translateY(-2px);
}

.category-btn:hover::before {
  opacity: 1;
}

.category-btn:hover .cat-icon :deep(svg) {
  transform: scale(1.1);
}

.category-btn.active {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border-color: #2563eb;
  color: #ffffff;
  box-shadow: 0 8px 18px rgba(37, 99, 235, 0.35);
}

.category-btn.active .cat-name {
  color: #ffffff;
  font-weight: 600;
}

.category-btn.active .cat-icon :deep(svg) {
  color: #ffffff;
}

.main-content {
  position: relative;
  z-index: 1;
  max-width: 1400px;
  margin: 0 auto;
  padding: 32px 24px;
}

.content-layout {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 32px;
}

.feed-section {
  min-width: 0;
}

.feed-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 24px;
}

.feed-tab {
  padding: 11px 26px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 14px;
  color: rgba(255, 255, 255, 0.55);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.feed-tab::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(
    135deg,
    rgba(255, 142, 94, 0.15),
    rgba(255, 107, 107, 0.12)
  );
  opacity: 0;
  transition: opacity 0.3s ease;
}

.feed-tab:hover {
  color: rgba(255, 255, 255, 0.85);
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(255, 142, 94, 0.2);
  transform: translateY(-2px);
}

.feed-tab.active {
  background:
    linear-gradient(135deg, #ff8e5e 0%, #ffaf6f 50%, #ffdf9f 100%);
  border-color: transparent;
  color: white;
  font-weight: 600;
  box-shadow:
    0 8px 25px rgba(255, 142, 94, 0.35),
    0 4px 12px rgba(255, 142, 94, 0.2);
}

.masonry-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.note-card {
  position: relative;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.07) 0%, rgba(255, 255, 255, 0.02) 100%);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 28px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  animation: cardFadeIn 0.7s cubic-bezier(0.4, 0, 0.2, 1) backwards;
  box-shadow:
    0 20px 50px rgba(0, 0, 0, 0.18),
    0 8px 20px rgba(0, 0, 0, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.06);
}

.note-card::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(
    180deg,
    rgba(255, 142, 94, 0.08) 0%,
    transparent 40%,
    transparent
  );
  opacity: 0;
  transition: opacity 0.45s ease;
  pointer-events: none;
  z-index: 1;
}

@keyframes cardFadeIn {
  from {
    opacity: 0;
    transform: translateY(35px) scale(0.96);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.note-card:hover {
  transform: translateY(-10px) scale(1.02);
  border-color: rgba(255, 142, 94, 0.25);
  box-shadow:
    0 30px 65px rgba(0, 0, 0, 0.35),
    0 15px 35px rgba(0, 0, 0, 0.22),
    0 0 60px rgba(255, 142, 94, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.1);
}

.note-card:hover::before {
  opacity: 1;
}

.card-media {
  position: relative;
  aspect-ratio: 4/3;
  overflow: hidden;
}

.card-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}

.note-card:hover .card-image {
  transform: scale(1.1);
}

.media-overlay {
  position: absolute;
  top: 12px;
  right: 12px;
  display: flex;
  gap: 8px;
}

.media-count, .media-type {
  padding: 6px 10px;
  background: rgba(0, 0, 0, 0.6);
  backdrop-filter: blur(10px);
  border-radius: 8px;
  font-size: 12px;
  color: white;
  display: flex;
  align-items: center;
  gap: 4px;
}

.media-count svg, .media-type svg {
  width: 14px;
  height: 14px;
}

.media-type.video {
  background: rgba(255, 107, 107, 0.8);
}

.card-likes {
  position: absolute;
  bottom: 12px;
  right: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  background: rgba(0, 0, 0, 0.6);
  backdrop-filter: blur(10px);
  border-radius: 20px;
}

.like-btn {
  background: transparent;
  border: none;
  cursor: pointer;
  padding: 0;
  display: flex;
}

.like-btn svg {
  width: 18px;
  height: 18px;
  color: white;
  transition: all 0.3s ease;
}

.like-btn.liked svg {
  color: #ff6b6b;
  transform: scale(1.2);
}

.like-count {
  font-size: 13px;
  color: white;
  font-weight: 500;
}

.card-body {
  padding: 16px;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: white;
  line-height: 1.5;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-author {
  display: flex;
  align-items: center;
  gap: 8px;
}

.author-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
}

.author-name {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
}

.card-tags {
  padding: 0 16px 16px;
  display: flex;
  gap: 8px;
}

.tag {
  padding: 4px 10px;
  background: rgba(255, 107, 107, 0.15);
  border-radius: 10px;
  font-size: 12px;
  color: #ff8e8e;
}

.load-more-section {
  text-align: center;
  margin-top: 40px;
}

.load-more-btn {
  padding: 14px 48px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 24px;
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.load-more-btn:hover {
  background: rgba(255, 107, 107, 0.2);
  border-color: #ff6b6b;
}

.loading-dots {
  display: flex;
  gap: 4px;
}

.loading-dots span {
  width: 8px;
  height: 8px;
  background: #ff6b6b;
  border-radius: 50%;
  animation: bounce 1.4s ease-in-out infinite;
}

.loading-dots span:nth-child(1) { animation-delay: 0s; }
.loading-dots span:nth-child(2) { animation-delay: 0.2s; }
.loading-dots span:nth-child(3) { animation-delay: 0.4s; }

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}

.end-section {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-top: 40px;
  color: rgba(255, 255, 255, 0.3);
  font-size: 13px;
}

.end-line {
  flex: 1;
  height: 1px;
  background: rgba(255, 255, 255, 0.1);
}

.sidebar {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.sidebar-card {
  background:
    linear-gradient(180deg, rgba(255, 255, 255, 0.06) 0%, rgba(255, 255, 255, 0.02) 100%);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 26px;
  padding: 22px;
  box-shadow:
    0 20px 50px rgba(0, 0, 0, 0.18),
    0 8px 20px rgba(0, 0, 0, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.05);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.sidebar-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(
    90deg,
    transparent,
    rgba(255, 142, 94, 0.3),
    transparent
  );
  opacity: 0;
  transition: opacity 0.3s ease;
}

.sidebar-card:hover {
  border-color: rgba(255, 142, 94, 0.2);
  transform: translateY(-4px);
  box-shadow:
    0 25px 60px rgba(0, 0, 0, 0.25),
    0 10px 25px rgba(0, 0, 0, 0.18),
    inset 0 1px 0 rgba(255, 255, 255, 0.08);
}

.sidebar-card:hover::before {
  opacity: 1;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.card-header svg {
  width: 20px;
  height: 20px;
  color: #ff6b6b;
}

.card-header h3 {
  font-size: 15px;
  font-weight: 600;
  color: white;
}

.topic-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.topic-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.topic-item:hover {
  background: rgba(255, 255, 255, 0.05);
}

.topic-rank {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.5);
}

.topic-rank.gold { background: linear-gradient(135deg, #ffd700, #ffb700); color: #000; }
.topic-rank.silver { background: linear-gradient(135deg, #c0c0c0, #a8a8a8); color: #000; }
.topic-rank.bronze { background: linear-gradient(135deg, #cd7f32, #b86b2a); color: #fff; }

.topic-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.topic-name {
  font-size: 14px;
  color: white;
}

.topic-meta {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
}

.topic-trend {
  color: rgba(255, 255, 255, 0.3);
}

.topic-trend.up { color: #4ade80; }

.topic-trend svg {
  width: 16px;
  height: 16px;
}

.live-badge {
  margin-left: auto;
  padding: 4px 8px;
  background: #ef4444;
  border-radius: 6px;
  font-size: 10px;
  font-weight: 700;
  color: white;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.6; }
}

.room-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.room-card {
  display: flex;
  gap: 12px;
  cursor: pointer;
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
}

.room-card:hover {
  background: rgba(255, 255, 255, 0.05);
}

.room-thumbnail {
  width: 100px;
  height: 60px;
  border-radius: 10px;
  overflow: hidden;
  position: relative;
  flex-shrink: 0;
}

.room-thumbnail img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.room-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(transparent 50%, rgba(0,0,0,0.6));
  display: flex;
  align-items: flex-end;
  padding: 6px;
}

.viewer-count {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  color: white;
}

.viewer-count svg {
  width: 12px;
  height: 12px;
}

.room-info h4 {
  font-size: 14px;
  font-weight: 500;
  color: white;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.room-info p {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.quick-actions {
  text-align: center;
  padding: 28px 20px;
}

.quick-actions h3 {
  font-size: 18px;
  font-weight: 700;
  color: white;
  margin-bottom: 8px;
}

.quick-actions p {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
  margin-bottom: 20px;
}

.cta-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 12px 28px;
  background: linear-gradient(135deg, #ff6b6b, #ff8e8e);
  border: none;
  border-radius: 24px;
  color: white;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.cta-btn svg {
  width: 18px;
  height: 18px;
}

.cta-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(255, 107, 107, 0.4);
}

.official-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.official-avatar {
  width: 48px;
  height: 48px;
  border-radius: 12px;
}

.official-header h4 {
  font-size: 15px;
  font-weight: 600;
  color: white;
}

.official-header span {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.official-desc {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  line-height: 1.6;
  margin-bottom: 16px;
}

.follow-btn {
  width: 100%;
  padding: 10px;
  background: transparent;
  border: 1px solid rgba(255, 107, 107, 0.5);
  border-radius: 12px;
  color: #ff6b6b;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.follow-btn:hover {
  background: rgba(255, 107, 107, 0.2);
}

.search-modal {
  position: fixed;
  inset: 0;
  z-index: 1000;
  background: rgba(0, 0, 0, 0.8);
  backdrop-filter: blur(10px);
  display: flex;
  justify-content: center;
  padding-top: 15vh;
}

.search-container {
  width: 100%;
  max-width: 640px;
  background: rgba(20, 20, 30, 0.98);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.5);
}

.search-input-wrapper {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.search-input-wrapper .search-icon {
  width: 24px;
  height: 24px;
  color: rgba(255, 255, 255, 0.5);
}

.search-input {
  flex: 1;
  background: transparent;
  border: none;
  font-size: 18px;
  color: white;
  outline: none;
}

.search-input::placeholder { color: rgba(255, 255, 255, 0.4); }

.search-close kbd {
  padding: 6px 10px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
}

.search-results, .search-suggestions {
  max-height: 400px;
  overflow-y: auto;
  padding: 16px 24px;
}

.result-section { margin-bottom: 20px; }
.result-section h4 {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
  text-transform: uppercase;
  margin-bottom: 12px;
}

.result-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 12px;
  cursor: pointer;
  transition: background 0.2s;
}

.result-item:hover { background: rgba(255, 255, 255, 0.05); }

.result-thumb {
  width: 56px;
  height: 56px;
  border-radius: 10px;
  object-fit: cover;
}

.result-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
}

.result-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.result-title {
  font-size: 14px;
  font-weight: 500;
  color: white;
}

.result-meta {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
}

.search-empty {
  text-align: center;
  padding: 48px 0;
  color: rgba(255, 255, 255, 0.4);
}

.search-empty svg {
  width: 64px;
  height: 64px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.suggestion-section { margin-bottom: 20px; }
.suggestion-section h4 {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
  text-transform: uppercase;
  margin-bottom: 12px;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.history-header h4 { margin-bottom: 0; }
.history-header button {
  background: transparent;
  border: none;
  color: rgba(255, 255, 255, 0.4);
  font-size: 12px;
  cursor: pointer;
}

.suggestion-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.suggestion-tag {
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
  transition: all 0.2s;
}

.suggestion-tag:hover {
  background: rgba(255, 107, 107, 0.2);
  border-color: #ff6b6b;
  color: #ff6b6b;
}

.suggestion-tag.history {
  background: transparent;
  border-color: rgba(255, 255, 255, 0.05);
  color: rgba(255, 255, 255, 0.5);
}

.notification-panel {
  position: fixed;
  top: 0;
  right: 0;
  bottom: 0;
  width: 400px;
  background: rgba(15, 15, 25, 0.98);
  backdrop-filter: blur(20px);
  border-left: 1px solid rgba(255, 255, 255, 0.1);
  z-index: 1001;
  display: flex;
  flex-direction: column;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.panel-header h3 {
  font-size: 18px;
  font-weight: 700;
  color: white;
}

.panel-header button {
  background: transparent;
  border: none;
  color: #ff6b6b;
  font-size: 13px;
  cursor: pointer;
}

.notification-list {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px;
  border-radius: 16px;
  cursor: pointer;
  transition: background 0.2s;
  position: relative;
}

.notification-item:hover { background: rgba(255, 255, 255, 0.03); }

.notification-item.unread { background: rgba(255, 107, 107, 0.05); }

.notif-avatar {
  width: 44px;
  height: 44px;
  border-radius: 12px;
}

.notif-content {
  flex: 1;
}

.notif-content p {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.5;
  margin-bottom: 4px;
}

.notif-content strong { font-weight: 600; color: white; }

.notif-time {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
}

.unread-dot {
  width: 8px;
  height: 8px;
  background: #ff6b6b;
  border-radius: 50%;
  flex-shrink: 0;
}

.empty-notif {
  text-align: center;
  padding: 60px 0;
  color: rgba(255, 255, 255, 0.3);
}

.empty-notif svg {
  width: 64px;
  height: 64px;
  margin-bottom: 16px;
}

.panel-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 1000;
}

.search-modal-enter-active, .search-modal-leave-active {
  transition: all 0.3s ease;
}

.search-modal-enter-from, .search-modal-leave-to {
  opacity: 0;
}

.search-modal-enter-from .search-container, .search-modal-leave-to .search-container {
  transform: scale(0.95) translateY(-20px);
}

.notification-drawer-enter-active, .notification-drawer-leave-active {
  transition: all 0.3s ease;
}

.notification-drawer-enter-from, .notification-drawer-leave-to {
  transform: translateX(100%);
}

@media (max-width: 1200px) {
  .content-layout {
    grid-template-columns: 1fr;
  }
  .sidebar { display: none; }
  .masonry-grid { grid-template-columns: repeat(2, 1fr); }
}

@media (max-width: 768px) {
  .header-inner { padding: 12px 16px; gap: 16px; }
  .logo-text { display: none; }
  .search-wrapper { max-width: none; }
  .masonry-grid { grid-template-columns: 1fr; }
  .notification-panel { width: 100%; }
}

/* Minimal page-level overrides */
.home {
  background: transparent !important;
}

.header-inner,
.category-scroll,
.main-content {
  max-width: 1200px;
}

.header-inner {
  padding-top: 12px;
  padding-bottom: 12px;
}

.search-box,
.nav-btn,
.category-btn,
.feed-tab,
.load-more-btn {
  border-radius: 12px !important;
}

.feed-tabs {
  gap: 10px;
  margin-bottom: 18px;
}

.masonry-grid {
  gap: 14px;
}

.note-card {
  border-radius: 16px !important;
}

.note-card:hover {
  transform: translateY(-4px) !important;
}

.card-body {
  padding: 14px;
}

.card-title {
  font-size: 14px;
  margin-bottom: 8px;
}

.sidebar {
  gap: 14px;
}

.sidebar-card {
  border-radius: 16px !important;
  padding: 16px;
}

.search-container {
  border-radius: 16px !important;
}

.notification-panel {
  width: 360px;
}
</style>
