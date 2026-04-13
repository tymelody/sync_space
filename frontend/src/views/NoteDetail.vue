<template>
  <div class="page-container" v-loading="loading">
    <div class="detail-layout" v-if="note">
      <div class="detail-main">
        <div class="note-media" v-if="mediaList.length">
          <el-carousel v-if="note.type === 1 && mediaList.length > 1" height="400px" indicator-position="outside">
            <el-carousel-item v-for="(url, i) in mediaList" :key="i">
              <img :src="url" class="media-img" />
            </el-carousel-item>
          </el-carousel>
          <img v-else-if="note.type === 1" :src="mediaList[0]" class="media-img single" />
          <video v-else-if="note.type === 2" :src="mediaList[0]" controls class="media-video" />
        </div>

        <div class="note-content">
          <h1 class="note-title">{{ note.title }}</h1>

          <div class="note-author" @click="goProfile(note.userId)">
            <el-avatar :src="note.userAvatar" :size="36" />
            <div class="author-info">
              <span class="author-name">{{ note.nickname || note.username }}</span>
              <span class="note-time">{{ formatTime(note.createTime) }}</span>
            </div>
          </div>

          <div class="note-tags" v-if="tagList.length">
            <el-tag v-for="t in tagList" :key="t" size="small" round effect="plain">{{ t }}</el-tag>
          </div>

          <div class="note-text" v-html="note.content"></div>

          <div class="note-actions">
            <el-button :type="note.isLiked ? 'danger' : ''" @click="handleLike" round>
              {{ note.isLiked ? '❤️' : '🤍' }} {{ note.likeCount }}
            </el-button>
            <el-button :type="note.isCollected ? 'warning' : ''" @click="handleCollect" round>
              {{ note.isCollected ? '⭐' : '☆' }} {{ note.collectCount }}
            </el-button>
            <el-button round>💬 {{ note.commentCount }}</el-button>
          </div>
        </div>
      </div>

      <div class="detail-sidebar">
        <CommentSection :noteId="note.id" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { noteApi } from '../api/note'
import CommentSection from '../components/CommentSection.vue'

const route = useRoute()
const router = useRouter()
const note = ref(null)
const loading = ref(true)

const mediaList = computed(() => {
  if (!note.value?.mediaUrls) return []
  try {
    return JSON.parse(note.value.mediaUrls)
  } catch {
    return []
  }
})

const tagList = computed(() => {
  if (!note.value?.tags) return []
  try {
    return JSON.parse(note.value.tags)
  } catch {
    return []
  }
})

function formatTime(t) {
  if (!t) return ''
  return new Date(t).toLocaleDateString('zh-CN')
}

async function handleLike() {
  const res = await noteApi.toggleLike(note.value.id)
  note.value.isLiked = res.data
  note.value.likeCount += res.data ? 1 : -1
}

async function handleCollect() {
  const res = await noteApi.toggleCollect(note.value.id)
  note.value.isCollected = res.data
  note.value.collectCount += res.data ? 1 : -1
}

function goProfile(id) {
  router.push(`/profile/${id}`)
}

onMounted(async () => {
  const res = await noteApi.getDetail(route.params.id)
  note.value = res.data
  loading.value = false
})
</script>

<style scoped>
.detail-layout {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 24px;
  align-items: start;
}

.detail-main {
  background: var(--card-bg);
  border-radius: var(--radius);
  overflow: hidden;
  box-shadow: var(--shadow);
}

.media-img {
  width: 100%;
  height: 400px;
  object-fit: cover;
}

.media-img.single {
  border-radius: var(--radius) var(--radius) 0 0;
}

.media-video {
  width: 100%;
  max-height: 500px;
  background: #000;
}

.note-content {
  padding: 24px;
}

.note-title {
  font-size: 22px;
  font-weight: 600;
  margin-bottom: 16px;
  line-height: 1.4;
}

.note-author {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  cursor: pointer;
}

.author-info {
  display: flex;
  flex-direction: column;
}

.author-name {
  font-weight: 500;
  font-size: 15px;
}

.note-time {
  font-size: 12px;
  color: var(--text-light);
}

.note-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.note-text {
  font-size: 15px;
  line-height: 1.8;
  color: var(--text-primary);
  margin-bottom: 24px;
  white-space: pre-wrap;
}

.note-actions {
  display: flex;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid var(--border);
}

.detail-sidebar {
  position: sticky;
  top: 80px;
}

@media (max-width: 768px) {
  .detail-layout {
    grid-template-columns: 1fr;
  }
}
</style>
