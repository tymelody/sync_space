<template>
  <div class="note-card" @click="$emit('click')">
    <div class="card-cover" v-if="coverUrl">
      <img :src="coverUrl" :alt="note.title" loading="lazy" />
      <div class="card-type" v-if="note.type === 2">📹 视频</div>
    </div>
    <div class="card-cover placeholder" v-else>
      <span>{{ note.title?.charAt(0) || '📝' }}</span>
    </div>
    <div class="card-body">
      <h3 class="card-title">{{ note.title }}</h3>
      <p class="card-text" v-if="note.content">{{ truncate(note.content, 60) }}</p>
      <div class="card-tags" v-if="tagList.length">
        <span v-for="t in tagList.slice(0, 3)" :key="t" class="mini-tag">{{ t }}</span>
      </div>
      <div class="card-footer">
        <div class="card-author">
          <el-avatar :src="note.userAvatar" :size="20" />
          <span>{{ note.nickname || note.username }}</span>
        </div>
        <div class="card-stats">
          <span>❤️ {{ note.likeCount }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  note: { type: Object, required: true }
})

defineEmits(['click'])

const coverUrl = computed(() => {
  if (props.note.coverUrl) return props.note.coverUrl
  if (props.note.mediaUrls) {
    try {
      const urls = JSON.parse(props.note.mediaUrls)
      return urls[0] || ''
    } catch { return '' }
  }
  return ''
})

const tagList = computed(() => {
  if (!props.note.tags) return []
  try { return JSON.parse(props.note.tags) } catch { return [] }
})

function truncate(str, len) {
  return str.length > len ? str.substring(0, len) + '...' : str
}
</script>

<style scoped>
.note-card {
  background: var(--card-bg);
  border-radius: var(--radius);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: var(--shadow);
}

.note-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-hover);
}

.card-cover {
  position: relative;
  height: 180px;
  overflow: hidden;
}

.card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.note-card:hover .card-cover img {
  transform: scale(1.05);
}

.card-cover.placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #e8ecff 0%, #f0e6ff 100%);
  font-size: 36px;
}

.card-type {
  position: absolute;
  top: 8px;
  right: 8px;
  padding: 2px 10px;
  background: rgba(0, 0, 0, 0.5);
  color: white;
  font-size: 11px;
  border-radius: 12px;
}

.card-body {
  padding: 14px;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  margin-bottom: 6px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
}

.card-text {
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-tags {
  display: flex;
  gap: 4px;
  margin-bottom: 10px;
  flex-wrap: wrap;
}

.mini-tag {
  font-size: 11px;
  padding: 2px 8px;
  background: var(--primary-bg);
  color: var(--primary);
  border-radius: 10px;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-author {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--text-secondary);
}

.card-stats {
  font-size: 12px;
  color: var(--text-light);
}
</style>
