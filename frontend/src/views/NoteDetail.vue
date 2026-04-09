<template>
  <div class="note-detail-page">
    <div class="bg-gradient-orbs">
      <div class="orb orb-1"></div>
      <div class="orb orb-2"></div>
      <div class="orb orb-3"></div>
    </div>
    <div class="particles" ref="particlesRef"></div>

    <header class="glass-header">
      <div class="header-content">
        <button class="back-button" @click="goBack">
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
            <path d="M19 12H5M5 12L12 19M5 12L12 5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          <span>返回</span>
        </button>
        <div class="header-actions">
          <button class="action-btn" title="分享">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
              <circle cx="18" cy="5" r="3" stroke="currentColor" stroke-width="2"/>
              <circle cx="6" cy="12" r="3" stroke="currentColor" stroke-width="2"/>
              <circle cx="18" cy="19" r="3" stroke="currentColor" stroke-width="2"/>
              <path d="M8.59 13.51L15.42 17.49M15.41 6.51L8.59 10.49" stroke="currentColor" stroke-width="2"/>
            </svg>
          </button>
          <button class="action-btn" title="收藏">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
              <path d="M19 21L12 16L5 21V5C5 4.46957 5.21071 3.96086 5.58579 3.58579C5.96086 3.21071 6.46957 3 7 3H17C17.5304 3 18.0391 3.21071 18.4142 3.58579C18.7893 3.96086 19 4.46957 19 5V21Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </button>
        </div>
      </div>
    </header>

    <main class="main-content" v-if="note">
      <div class="content-wrapper">
        <article class="note-article glass-card">
          <div class="article-header">
            <h1 class="note-title">{{ note.title }}</h1>
            <div class="author-card">
              <div class="author-avatar-wrapper" @click="goToProfile">
                <img :src="note.author?.avatar || defaultAvatar" alt="avatar" class="author-avatar"/>
                <div class="avatar-glow"></div>
              </div>
              <div class="author-info">
                <span class="author-name">{{ note.author?.username || '匿名用户' }}</span>
                <span class="publish-time">{{ formatTime(note.createTime) }}</span>
              </div>
              <button
                v-if="authStore.userId !== note.userId"
                class="follow-btn"
                :class="{ following: note.isFollowing }"
                @click="handleFollow"
              >
                <span v-if="!note.isFollowing">关注</span>
                <span v-else>已关注</span>
              </button>
            </div>
          </div>

          <div class="media-gallery" v-if="note.mediaUrls && parsedMediaUrls.length > 0">
            <div class="gallery-grid" :class="`gallery-${Math.min(parsedMediaUrls.length, 4)}`">
              <div
                v-for="(url, index) in parsedMediaUrls.slice(0, 4)"
                :key="index"
                class="media-item"
                :class="{ 'media-large': index === 0 && parsedMediaUrls.length > 1 }"
                @click="previewImage(index)"
              >
                <img :src="url" :alt="`media-${index}`" />
                <div class="media-overlay">
                  <svg width="32" height="32" viewBox="0 0 24 24" fill="none">
                    <path d="M15 3L21 9M21 9L15 15M21 9H9C6.79086 9 5 10.7909 5 13V19C5 21.2091 6.79086 23 9 23H15C17.2091 23 19 21.2091 19 19V13" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                    <circle cx="11" cy="11" r="7" stroke="white" stroke-width="2"/>
                    <path d="M16 16L21 21" stroke="white" stroke-width="2" stroke-linecap="round"/>
                  </svg>
                </div>
                <div v-if="index === 3 && parsedMediaUrls.length > 4" class="media-more">
                  +{{ parsedMediaUrls.length - 4 }}
                </div>
              </div>
            </div>
          </div>

          <div class="note-content" ref="contentRef">
            <div v-html="renderedContent"></div>
          </div>

          <div class="tags-section" v-if="note.tags && parsedTags.length > 0">
            <router-link
              v-for="tag in parsedTags"
              :key="tag"
              :to="`/topic/${encodeURIComponent(tag)}`"
              class="tag-item"
            >
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                <path d="M20.59 13.41L13.42 20.58C13.2343 20.766 13.0137 20.9135 12.7709 21.0141C12.5281 21.1148 12.2678 21.1666 12.005 21.1666C11.7422 21.1666 11.4819 21.1148 11.2391 21.0141C10.9963 20.9135 10.7757 20.766 10.59 20.58L2 12V2H12L20.58 10.58C20.766 10.7757 20.9135 10.9963 21.0141 11.2391C21.1148 11.4819 21.1666 11.7422 21.1666 12.005C21.1666 12.2678 21.1148 12.5281 21.0141 12.7709C20.9135 13.0137 20.766 13.2343 20.58 13.43" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <circle cx="7" cy="7" r="1.5" stroke="currentColor" stroke-width="2"/>
              </svg>
              {{ tag }}
            </router-link>
          </div>

          <div class="engagement-bar">
            <div class="engagement-stats">
              <span class="stat-item">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                  <path d="M12 21.35L10.55 20.03C5.4 15.36 2 12.28 2 8.5C2 5.42 4.42 3 7.5 3C9.24 3 10.91 3.81 12 5.09C13.09 3.81 14.76 3 16.5 3C19.58 3 22 5.42 22 8.5C22 12.28 18.6 15.36 13.45 20.04L12 21.35Z" :fill="note.isLiked ? '#ff6b6b' : 'none'" stroke="#ff6b6b" stroke-width="2"/>
                </svg>
                {{ note.likeCount || 0 }}
              </span>
              <span class="stat-item">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                  <path d="M21 15C21 15.5304 20.7893 16.0391 20.4142 16.4142C20.0391 16.7893 19.5304 17 19 17H7L3 21V5C3 4.46957 3.21071 3.96086 3.58579 3.58579C3.96086 3.21071 4.46957 3 5 3H19C19.5304 3 20.0391 3.21071 20.4142 3.58579C20.7893 3.96086 21 4.46957 21 5V15Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
                {{ comments.length }}
              </span>
              <span class="stat-item">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                  <path d="M19 21L12 16L5 21V5C5 4.46957 5.21071 3.96086 5.58579 3.58579C5.96086 3.21071 6.46957 3 7 3H17C17.5304 3 18.0391 3.21071 18.4142 3.58579C18.7893 3.96086 19 4.46957 19 5V21Z" :fill="note.isCollected ? '#ffd93d' : 'none'" stroke="currentColor" stroke-width="2"/>
                </svg>
                {{ note.collectCount || 0 }}
              </span>
            </div>
            <div class="engagement-actions">
              <button
                class="engage-btn"
                :class="{ active: note.isLiked, 'like-anim': likeAnimating }"
                @click="handleLike"
              >
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" class="like-icon">
                  <path d="M12 21.35L10.55 20.03C5.4 15.36 2 12.28 2 8.5C2 5.42 4.42 3 7.5 3C9.24 3 10.91 3.81 12 5.09C13.09 3.81 14.76 3 16.5 3C19.58 3 22 5.42 22 8.5C22 12.28 18.6 15.36 13.45 20.04L12 21.35Z" :fill="note.isLiked ? '#ff6b6b' : 'none'" stroke="#ff6b6b" stroke-width="2"/>
                </svg>
                <span class="btn-label">点赞</span>
              </button>
              <button
                class="engage-btn"
                :class="{ active: note.isCollected, 'collect-anim': collectAnimating }"
                @click="handleCollect"
              >
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" class="collect-icon">
                  <path d="M19 21L12 16L5 21V5C5 4.46957 5.21071 3.96086 5.58579 3.58579C5.96086 3.21071 6.46957 3 7 3H17C17.5304 3 18.0391 3.21071 18.4142 3.58579C18.7893 3.96086 19 4.46957 19 5V21Z" :fill="note.isCollected ? '#ffd93d' : 'none'" stroke="currentColor" stroke-width="2"/>
                </svg>
                <span class="btn-label">收藏</span>
              </button>
            </div>
          </div>
        </article>

        <section class="comments-section glass-card">
          <div class="section-header">
            <h2 class="section-title">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
                <path d="M21 15C21 15.5304 20.7893 16.0391 20.4142 16.4142C20.0391 16.7893 19.5304 17 19 17H7L3 21V5C3 4.46957 3.21071 3.96086 3.58579 3.58579C3.96086 3.21071 4.46957 3 5 3H19C19.5304 3 20.0391 3.21071 20.4142 3.58579C20.7893 3.96086 21 4.46957 21 5V15Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
              评论
              <span class="comment-count">{{ comments.length }}</span>
            </h2>
          </div>

          <div class="comment-input-wrapper" v-if="authStore.isLoggedIn">
            <div class="input-avatar">
              <img :src="authStore.user?.avatar || defaultAvatar" alt="avatar"/>
            </div>
            <div class="input-wrapper">
              <textarea
                v-model="commentContent"
                placeholder="写下你的评论..."
                class="comment-textarea"
                rows="3"
              ></textarea>
              <div class="input-actions">
                <button class="cancel-btn" v-if="replyingTo" @click="cancelReply">取消回复</button>
                <button class="submit-btn" @click="submitComment" :disabled="!commentContent.trim() || commentLoading">
                  <span v-if="commentLoading">发送中...</span>
                  <span v-else>发表评论</span>
                </button>
              </div>
              <div class="replying-to" v-if="replyingToComment">
                回复 @{{ replyingToComment.author?.username }}
              </div>
            </div>
          </div>

          <div class="login-prompt" v-else>
            <p>登录后参与评论</p>
            <button class="login-btn" @click="$router.push('/login')">登录</button>
          </div>

          <div class="comments-list">
            <div
              v-for="comment in comments"
              :key="comment.id"
              class="comment-item"
              :class="{ 'comment-reply': comment.parentId }"
            >
              <div class="comment-avatar" @click="goToCommentUserProfile(comment)">
                <img :src="comment.author?.avatar || defaultAvatar" alt="avatar"/>
              </div>
              <div class="comment-body">
                <div class="comment-header">
                  <span class="comment-author">{{ comment.author?.username }}</span>
                  <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
                </div>
                <div class="comment-text">{{ comment.content }}</div>
                <div class="comment-actions">
                  <button class="reply-btn" @click="replyToComment(comment)">
                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none">
                      <path d="M21 15C21 15.5304 20.7893 16.0391 20.4142 16.4142C20.0391 16.7893 19.5304 17 19 17H7L3 21V5C3 4.46957 3.21071 3.96086 3.58579 3.58579C3.96086 3.21071 4.46957 3 5 3H19C19.5304 3 20.0391 3.21071 20.4142 3.58579C20.7893 3.96086 21 4.46957 21 5V15Z" stroke="currentColor" stroke-width="2"/>
                    </svg>
                    回复
                  </button>
                </div>
                <div v-if="comment.parentAuthorName" class="parent-comment-ref">
                  <svg width="12" height="12" viewBox="0 0 24 24" fill="none">
                    <path d="M9 14L15 8M9 14L9 18M9 14L15 8L9 2" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  </svg>
                  回复 @{{ comment.parentAuthorName }}
                </div>
              </div>
            </div>
            <div v-if="comments.length === 0" class="empty-comments">
              <svg width="64" height="64" viewBox="0 0 24 24" fill="none">
                <path d="M21 15C21 15.5304 20.7893 16.0391 20.4142 16.4142C20.0391 16.7893 19.5304 17 19 17H7L3 21V5C3 4.46957 3.21071 3.96086 3.58579 3.58579C3.96086 3.21071 4.46957 3 5 3H19C19.5304 3 20.0391 3.21071 20.4142 3.58579C20.7893 3.96086 21 4.46957 21 5V15Z" stroke="currentColor" stroke-width="1.5"/>
              </svg>
              <p>暂无评论，来发表第一条评论吧</p>
            </div>
          </div>
        </section>

        <aside class="related-sidebar">
          <div class="sidebar-section glass-card">
            <h3 class="sidebar-title">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                <path d="M17 21V19C17 17.9391 16.5786 16.9217 15.8284 16.1716C15.0783 15.4214 14.0609 15 13 15H5C3.93913 15 2.92172 15.4214 2.17157 16.1716C1.42143 16.9217 1 17.9391 1 19V21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <circle cx="9" cy="7" r="4" stroke="currentColor" stroke-width="2"/>
                <path d="M23 21V19C22.9993 18.1137 22.7044 17.2528 22.1614 16.5523C21.6184 15.8519 20.8581 15.3516 20 15.13" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M16 3.13C16.8604 3.35031 17.623 3.85071 18.1676 4.55232C18.7122 5.25392 19.0078 6.11683 19.0078 7.005C19.0078 7.89318 18.7122 8.75608 18.1676 9.45769C17.623 10.1593 16.8604 10.6597 16 10.88" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
              作者
            </h3>
            <div class="author-card-large" @click="goToProfile">
              <img :src="note.author?.avatar || defaultAvatar" alt="author" class="author-avatar-lg"/>
              <div class="author-details">
                <span class="author-name-lg">{{ note.author?.username }}</span>
                <span class="author-bio">{{ note.author?.bio || '这个人很懒，什么都没写' }}</span>
              </div>
            </div>
          </div>

          <div class="sidebar-section glass-card" v-if="relatedNotes.length > 0">
            <h3 class="sidebar-title">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                <path d="M4 19.5C4 18.837 4.26339 18.2011 4.73223 17.7322C5.20107 17.2634 5.83696 17 6.5 17H20" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M6.5 2H20V22H6.5C5.83696 22 5.20107 21.7366 4.73223 21.2678C4.26339 20.7989 4 20.163 4 19.5V4.5C4 3.83696 4.26339 3.20107 4.73223 2.73223C5.20107 2.26339 5.83696 2 6.5 2Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
              相关笔记
            </h3>
            <div class="related-notes">
              <div
                v-for="related in relatedNotes"
                :key="related.id"
                class="related-note-item"
                @click="goToNote(related.id)"
              >
                <img :src="related.coverUrl || defaultCover" alt="cover" class="related-cover"/>
                <div class="related-info">
                  <span class="related-title">{{ related.title }}</span>
                  <span class="related-author">{{ related.author?.username }}</span>
                </div>
              </div>
            </div>
          </div>
        </aside>
      </div>
    </main>

    <div class="annotation-panel" v-if="selectedCodeBlock !== null">
      <div class="panel-header">
        <h3>代码标注</h3>
        <button class="close-btn" @click="selectedCodeBlock = null">×</button>
      </div>
      <div class="panel-content">
        <div class="annotation-list">
          <div
            v-for="(annotation, index) in annotations.filter(a => a.blockIndex === selectedCodeBlock)"
            :key="index"
            class="annotation-item"
          >
            <div class="annotation-header">
              <span class="annotation-author">{{ annotation.author }}</span>
              <span class="annotation-time">{{ formatTime(annotation.time) }}</span>
              <button class="delete-btn" @click="removeAnnotation(index)">×</button>
            </div>
            <div class="annotation-text">{{ annotation.text }}</div>
          </div>
          <div v-if="annotations.filter(a => a.blockIndex === selectedCodeBlock).length === 0" class="empty-annotations">
            暂无标注
          </div>
        </div>
        <div class="annotation-input">
          <button class="add-annotation-btn" @click="addAnnotation">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
              <path d="M12 5V19M5 12H19" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            添加标注
          </button>
        </div>
      </div>
    </div>

    <div class="image-preview-modal" v-if="previewIndex >= 0" @click="closePreview">
      <button class="preview-close" @click="closePreview">
        <svg width="32" height="32" viewBox="0 0 24 24" fill="none">
          <path d="M18 6L6 18M6 6L18 18" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </button>
      <button class="preview-nav prev" @click.stop="prevImage" v-if="previewIndex > 0">
        <svg width="32" height="32" viewBox="0 0 24 24" fill="none">
          <path d="M15 18L9 12L15 6" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </button>
      <img :src="parsedMediaUrls[previewIndex]" alt="preview" class="preview-image" @click.stop/>
      <button class="preview-nav next" @click.stop="nextImage" v-if="previewIndex < parsedMediaUrls.length - 1">
        <svg width="32" height="32" viewBox="0 0 24 24" fill="none">
          <path d="M9 6L15 12L9 18" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </button>
      <div class="preview-counter">{{ previewIndex + 1 }} / {{ parsedMediaUrls.length }}</div>
    </div>

    <div class="loading-overlay" v-if="loading">
      <div class="loading-spinner"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { noteApi, userApi } from '@/api'
import { ElMessage } from 'element-plus'
import hljs from 'highlight.js'
import 'highlight.js/styles/atom-one-dark.css'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const note = ref(null)
const comments = ref([])
const relatedNotes = ref([])
const commentContent = ref('')
const commentLoading = ref(false)
const replyingTo = ref(null)
const replyingToComment = ref(null)
const previewIndex = ref(-1)
const loading = ref(true)
const likeAnimating = ref(false)
const collectAnimating = ref(false)
const particlesRef = ref(null)
const contentRef = ref(null)
const codeBlocks = ref([])
const selectedCodeBlock = ref(null)
const annotations = ref([])

const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'
const defaultCover = 'https://picsum.photos/400/300?random=cover'

const parsedMediaUrls = computed(() => {
  if (!note.value?.mediaUrls) return []
  try {
    const urls = JSON.parse(note.value.mediaUrls)
    return Array.isArray(urls) ? urls : []
  } catch {
    return []
  }
})

const parsedTags = computed(() => {
  if (!note.value?.tags) return []
  try {
    const tags = JSON.parse(note.value.tags)
    return Array.isArray(tags) ? tags : []
  } catch {
    return []
  }
})

const renderedContent = computed(() => {
  if (!note.value?.content) return ''
  
  let content = note.value.content
  
  content = content.replace(/```(\w+)?\n([\s\S]*?)```/g, (match, lang, code) => {
    const language = lang || 'plaintext'
    try {
      const highlighted = hljs.highlight(code, { language }).value
      return `<pre class="code-block" data-lang="${language}"><code>${highlighted}</code></pre>`
    } catch (error) {
      return `<pre class="code-block" data-lang="plaintext"><code>${code}</code></pre>`
    }
  })
  
  content = content.replace(/\n/g, '<br>')
  
  return content
})

function highlightCodeBlocks() {
  nextTick(() => {
    if (!contentRef.value) return
    
    const blocks = contentRef.value.querySelectorAll('pre.code-block')
    codeBlocks.value = Array.from(blocks)
    
    blocks.forEach((block, index) => {
      block.setAttribute('data-index', index)
      block.addEventListener('click', () => handleCodeBlockClick(block, index))
    })
  })
}

function handleCodeBlockClick(block, index) {
  selectedCodeBlock.value = index
  
  codeBlocks.value.forEach((b, i) => {
    b.classList.toggle('selected', i === index)
  })
}

function addAnnotation() {
  if (selectedCodeBlock.value === null) {
    ElMessage.warning('请先选择代码块')
    return
  }
  
  const annotationText = prompt('请输入标注内容：')
  if (annotationText) {
    annotations.value.push({
      blockIndex: selectedCodeBlock.value,
      text: annotationText,
      author: authStore.username,
      time: new Date().toISOString()
    })
    ElMessage.success('标注添加成功')
  }
}

function removeAnnotation(index) {
  annotations.value.splice(index, 1)
  ElMessage.success('标注已删除')
}

let particleInterval = null

function createParticles() {
  if (!particlesRef.value) return
  const container = particlesRef.value
  for (let i = 0; i < 15; i++) {
    const particle = document.createElement('div')
    particle.className = 'particle'
    particle.style.left = Math.random() * 100 + '%'
    particle.style.animationDelay = Math.random() * 5 + 's'
    particle.style.animationDuration = (Math.random() * 10 + 10) + 's'
    container.appendChild(particle)
  }
}

async function loadNote() {
  try {
    loading.value = true
    const response = await noteApi.getNoteById(route.params.id)
    if (response.data.code === 200) {
      note.value = response.data.data
    }
  } catch (error) {
    ElMessage.error('加载笔记失败')
  } finally {
    loading.value = false
  }
}

async function loadComments() {
  try {
    const response = await noteApi.getComments(route.params.id)
    if (response.data.code === 200) {
      comments.value = response.data.data
    }
  } catch (error) {
    console.error('加载评论失败', error)
  }
}

async function loadRelatedNotes() {
  try {
    const response = await noteApi.getFeed()
    if (response.data.code === 200) {
      relatedNotes.value = response.data.data
        .filter(n => n.id !== note.value?.id)
        .slice(0, 5)
    }
  } catch (error) {
    console.error('加载相关笔记失败', error)
  }
}

async function handleLike() {
  if (!authStore.isLoggedIn) {
    router.push('/login')
    return
  }
  try {
    await noteApi.likeNote(note.value.id)
    note.value.isLiked = !note.value.isLiked
    note.value.likeCount += note.value.isLiked ? 1 : -1
    if (note.value.isLiked) {
      likeAnimating.value = true
      setTimeout(() => likeAnimating.value = false, 500)
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

async function handleCollect() {
  if (!authStore.isLoggedIn) {
    router.push('/login')
    return
  }
  try {
    await noteApi.collectNote(note.value.id)
    note.value.isCollected = !note.value.isCollected
    note.value.collectCount += note.value.isCollected ? 1 : -1
    if (note.value.isCollected) {
      collectAnimating.value = true
      setTimeout(() => collectAnimating.value = false, 500)
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

async function handleFollow() {
  if (!authStore.isLoggedIn) {
    router.push('/login')
    return
  }
  try {
    await userApi.follow(note.value.userId)
    note.value.isFollowing = !note.value.isFollowing
    ElMessage.success(note.value.isFollowing ? '关注成功' : '取消关注')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

async function submitComment() {
  if (!commentContent.value.trim()) return

  commentLoading.value = true
  try {
    await noteApi.addComment(note.value.id, commentContent.value, replyingTo.value)
    commentContent.value = ''
    replyingTo.value = null
    replyingToComment.value = null
    await loadComments()
    ElMessage.success('评论成功')
  } catch (error) {
    ElMessage.error('评论失败')
  } finally {
    commentLoading.value = false
  }
}

function replyToComment(comment) {
  replyingTo.value = comment.id
  replyingToComment.value = comment
  commentContent.value = `@${comment.author?.username} `
}

function cancelReply() {
  replyingTo.value = null
  replyingToComment.value = null
  commentContent.value = ''
}

function previewImage(index) {
  previewIndex.value = index
}

function closePreview() {
  previewIndex.value = -1
}

function prevImage() {
  if (previewIndex.value > 0) {
    previewIndex.value--
  }
}

function nextImage() {
  if (previewIndex.value < parsedMediaUrls.value.length - 1) {
    previewIndex.value++
  }
}

function goBack() {
  router.back()
}

function goToProfile() {
  router.push(`/profile/${note.value?.userId}`)
}

function goToCommentUserProfile(comment) {
  router.push(`/profile/${comment.userId}`)
}

function goToNote(id) {
  router.push(`/note/${id}`)
}

function formatTime(time) {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  if (diff < 604800000) return Math.floor(diff / 86400000) + '天前'
  return date.toLocaleDateString('zh-CN')
}

onMounted(async () => {
  await loadNote()
  highlightCodeBlocks()
  loadComments()
  loadRelatedNotes()
  createParticles()
})

onUnmounted(() => {
  if (particleInterval) {
    clearInterval(particleInterval)
  }
})
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.note-detail-page {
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
  opacity: 0.4;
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

.particles {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;
}

:global(.particle) {
  position: absolute;
  width: 4px;
  height: 4px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 50%;
  animation: particleFall linear infinite;
}

@keyframes particleFall {
  0% { transform: translateY(-100vh) rotate(0deg); opacity: 0; }
  10% { opacity: 1; }
  90% { opacity: 1; }
  100% { transform: translateY(100vh) rotate(720deg); opacity: 0; }
}

.glass-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(10, 10, 15, 0.7);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 16px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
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
  padding: 32px 24px;
}

.content-wrapper {
  max-width: 1200px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 32px;
}

.glass-card {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 24px;
  padding: 32px;
}

.note-article {
  margin-bottom: 32px;
}

.article-header {
  margin-bottom: 32px;
}

.note-title {
  font-size: 36px;
  font-weight: 800;
  color: white;
  line-height: 1.3;
  margin-bottom: 24px;
  letter-spacing: -0.5px;
}

.author-card {
  display: flex;
  align-items: center;
  gap: 16px;
}

.author-avatar-wrapper {
  position: relative;
  cursor: pointer;
}

.author-avatar {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
}

.author-avatar:hover {
  transform: scale(1.1);
  border-color: #667eea;
}

.avatar-glow {
  position: absolute;
  inset: -4px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  opacity: 0;
  z-index: -1;
  transition: opacity 0.3s ease;
  filter: blur(8px);
}

.author-avatar-wrapper:hover .avatar-glow {
  opacity: 0.5;
}

.author-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.author-name {
  font-size: 16px;
  font-weight: 600;
  color: white;
}

.publish-time {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
}

.follow-btn {
  padding: 10px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 12px;
  color: white;
  font-size: 14px;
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

.follow-btn.following:hover {
  background: rgba(255, 107, 107, 0.2);
  border-color: #ff6b6b;
}

.media-gallery {
  margin-bottom: 32px;
}

.gallery-grid {
  display: grid;
  gap: 12px;
  border-radius: 16px;
  overflow: hidden;
}

.gallery-1 { grid-template-columns: 1fr; }
.gallery-2 { grid-template-columns: repeat(2, 1fr); }
.gallery-3 { grid-template-columns: repeat(2, 1fr); grid-template-rows: auto auto; }
.gallery-4 { grid-template-columns: repeat(2, 1fr); grid-template-rows: repeat(2, 200px); }

.media-item {
  position: relative;
  overflow: hidden;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.media-item:hover {
  transform: scale(1.02);
}

.media-item:hover .media-overlay {
  opacity: 1;
}

.media-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.media-item:hover img {
  transform: scale(1.1);
}

.media-large {
  grid-row: span 2;
}

.media-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.media-more {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  font-weight: bold;
  color: white;
}

.note-content {
  margin-bottom: 32px;
  font-size: 17px;
  line-height: 1.9;
  color: rgba(255, 255, 255, 0.85);
}

.note-content p {
  margin-bottom: 16px;
}

.note-content pre.code-block {
  background: rgba(0, 0, 0, 0.5);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 20px;
  margin: 20px 0;
  overflow-x: auto;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
}

.note-content pre.code-block:hover {
  border-color: #667eea;
  box-shadow: 0 0 20px rgba(102, 126, 234, 0.2);
}

.note-content pre.code-block.selected {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.1);
  box-shadow: 0 0 20px rgba(102, 126, 234, 0.3);
}

.note-content pre.code-block::before {
  content: attr(data-lang);
  position: absolute;
  top: 8px;
  right: 12px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
  background: rgba(255, 255, 255, 0.1);
  padding: 4px 8px;
  border-radius: 6px;
}

.note-content code {
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 14px;
  line-height: 1.6;
}

.note-content code.hljs {
  background: transparent;
  padding: 0;
}

.annotation-panel {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 500px;
  max-height: 70vh;
  background: rgba(20, 20, 30, 0.95);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  z-index: 1000;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.panel-header h3 {
  font-size: 18px;
  font-weight: 700;
  color: white;
  margin: 0;
}

.close-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.1);
  border: none;
  border-radius: 8px;
  color: white;
  font-size: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.close-btn:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: rotate(90deg);
}

.panel-content {
  padding: 24px;
  overflow-y: auto;
  max-height: calc(70vh - 80px);
}

.annotation-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 20px;
}

.annotation-item {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 16px;
  position: relative;
}

.annotation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.annotation-author {
  font-weight: 600;
  color: #667eea;
  font-size: 14px;
}

.annotation-time {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
}

.delete-btn {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 107, 107, 0.2);
  border: none;
  border-radius: 6px;
  color: #ff6b6b;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.delete-btn:hover {
  background: rgba(255, 107, 107, 0.3);
  transform: scale(1.1);
}

.annotation-text {
  font-size: 14px;
  line-height: 1.6;
  color: rgba(255, 255, 255, 0.8);
}

.empty-annotations {
  text-align: center;
  padding: 32px;
  color: rgba(255, 255, 255, 0.4);
  font-size: 14px;
}

.annotation-input {
  display: flex;
  justify-content: center;
}

.add-annotation-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 12px;
  color: white;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.add-annotation-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4);
}

.tags-section {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 32px;
}

.tag-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: rgba(102, 126, 234, 0.15);
  border: 1px solid rgba(102, 126, 234, 0.3);
  border-radius: 20px;
  color: #667eea;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s ease;
}

.tag-item:hover {
  background: rgba(102, 126, 234, 0.3);
  transform: translateY(-2px);
}

.engagement-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.engagement-stats {
  display: flex;
  gap: 24px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 15px;
}

.engagement-actions {
  display: flex;
  gap: 16px;
}

.engage-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  color: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.engage-btn:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
}

.engage-btn.active {
  background: rgba(255, 107, 107, 0.2);
  border-color: rgba(255, 107, 107, 0.5);
}

.engage-btn.active .collect-icon {
  color: #ffd93d;
}

.btn-label {
  font-size: 14px;
  font-weight: 500;
}

.like-anim {
  animation: likePulse 0.5s ease;
}

.collect-anim {
  animation: collectBounce 0.5s ease;
}

@keyframes likePulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.2); }
}

@keyframes collectBounce {
  0%, 100% { transform: scale(1); }
  30% { transform: scale(0.9); }
  60% { transform: scale(1.1); }
}

.comments-section {
  grid-column: 1;
}

.section-header {
  margin-bottom: 24px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 20px;
  font-weight: 700;
  color: white;
}

.comment-count {
  padding: 4px 12px;
  background: rgba(102, 126, 234, 0.2);
  border-radius: 20px;
  font-size: 14px;
  font-weight: normal;
}

.comment-input-wrapper {
  display: flex;
  gap: 16px;
  margin-bottom: 32px;
  padding-bottom: 32px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.input-avatar img {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
}

.input-wrapper {
  flex: 1;
}

.comment-textarea {
  width: 100%;
  padding: 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  color: white;
  font-size: 15px;
  resize: none;
  transition: all 0.3s ease;
  font-family: inherit;
}

.comment-textarea:focus {
  outline: none;
  border-color: #667eea;
  background: rgba(255, 255, 255, 0.08);
}

.comment-textarea::placeholder {
  color: rgba(255, 255, 255, 0.4);
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 12px;
}

.cancel-btn {
  padding: 10px 20px;
  background: transparent;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
  transition: all 0.3s ease;
}

.cancel-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: white;
}

.submit-btn {
  padding: 10px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 8px;
  color: white;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4);
}

.submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.replying-to {
  margin-top: 8px;
  padding: 8px 12px;
  background: rgba(102, 126, 234, 0.1);
  border-radius: 8px;
  font-size: 13px;
  color: #667eea;
}

.login-prompt {
  text-align: center;
  padding: 32px;
  margin-bottom: 24px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 16px;
}

.login-prompt p {
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 16px;
}

.login-prompt .login-btn {
  padding: 12px 32px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 12px;
  color: white;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.login-prompt .login-btn:hover {
  transform: scale(1.05);
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.comment-item {
  display: flex;
  gap: 16px;
}

.comment-reply {
  margin-left: 48px;
  padding-left: 24px;
  border-left: 2px solid rgba(255, 255, 255, 0.1);
}

.comment-avatar {
  cursor: pointer;
}

.comment-avatar img {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  object-fit: cover;
  transition: all 0.3s ease;
}

.comment-avatar img:hover {
  transform: scale(1.1);
}

.comment-body {
  flex: 1;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.comment-author {
  font-weight: 600;
  color: white;
  font-size: 15px;
}

.comment-time {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
}

.comment-text {
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.6;
  margin-bottom: 12px;
}

.comment-actions {
  display: flex;
  gap: 16px;
}

.reply-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.5);
  font-size: 13px;
  cursor: pointer;
  transition: color 0.3s ease;
}

.reply-btn:hover {
  color: #667eea;
}

.parent-comment-ref {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 8px;
  padding: 8px 12px;
  background: rgba(102, 126, 234, 0.1);
  border-radius: 8px;
  font-size: 13px;
  color: #667eea;
}

.empty-comments {
  text-align: center;
  padding: 48px;
  color: rgba(255, 255, 255, 0.4);
}

.empty-comments svg {
  margin-bottom: 16px;
  opacity: 0.5;
}

.related-sidebar {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.sidebar-section {
  padding: 24px;
}

.sidebar-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 700;
  color: white;
  margin-bottom: 20px;
}

.author-card-large {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 24px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.author-card-large:hover {
  background: rgba(255, 255, 255, 0.08);
  transform: translateY(-4px);
}

.author-avatar-lg {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid rgba(255, 255, 255, 0.1);
}

.author-details {
  text-align: center;
}

.author-name-lg {
  display: block;
  font-size: 18px;
  font-weight: 700;
  color: white;
  margin-bottom: 6px;
}

.author-bio {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
  display: block;
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.related-notes {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.related-note-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.related-note-item:hover {
  background: rgba(255, 255, 255, 0.08);
  transform: translateX(4px);
}

.related-cover {
  width: 64px;
  height: 64px;
  border-radius: 8px;
  object-fit: cover;
}

.related-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 4px;
}

.related-title {
  font-size: 14px;
  font-weight: 600;
  color: white;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.related-author {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.image-preview-modal {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.95);
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
}

.preview-close {
  position: absolute;
  top: 24px;
  right: 24px;
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.1);
  border: none;
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.3s ease;
}

.preview-close:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: rotate(90deg);
}

.preview-nav {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.1);
  border: none;
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.3s ease;
}

.preview-nav:hover {
  background: rgba(255, 255, 255, 0.2);
}

.preview-nav.prev { left: 24px; }
.preview-nav.next { right: 24px; }

.preview-image {
  max-width: 90vw;
  max-height: 90vh;
  object-fit: contain;
  border-radius: 12px;
}

.preview-counter {
  position: absolute;
  bottom: 24px;
  left: 50%;
  transform: translateX(-50%);
  padding: 8px 20px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  color: white;
  font-size: 14px;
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

@media (max-width: 1024px) {
  .content-wrapper {
    grid-template-columns: 1fr;
  }

  .related-sidebar {
    flex-direction: row;
    overflow-x: auto;
  }

  .sidebar-section {
    min-width: 280px;
  }
}

@media (max-width: 768px) {
  .note-title {
    font-size: 28px;
  }

  .engagement-bar {
    flex-direction: column;
    gap: 16px;
  }

  .engagement-actions {
    width: 100%;
    justify-content: center;
  }

  .comment-reply {
    margin-left: 24px;
  }
}
</style>
