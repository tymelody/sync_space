<template>
  <div class="comment-section">
    <h3 class="section-title">评论 ({{ comments.length }})</h3>

    <div class="comment-input" v-if="userStore.isLoggedIn">
      <el-input v-model="newComment" type="textarea" :rows="2" placeholder="写下你的评论..."
                maxlength="500" />
      <el-button type="primary" size="small" @click="submitComment" :loading="submitting"
                 :disabled="!newComment.trim()" round style="margin-top: 8px">
        发表评论
      </el-button>
    </div>
    <div class="login-hint" v-else>
      <router-link to="/login">登录后评论</router-link>
    </div>

    <div class="comment-list">
      <div v-for="comment in comments" :key="comment.id" class="comment-item">
        <el-avatar :src="comment.avatar" :size="32" />
        <div class="comment-content">
          <div class="comment-header">
            <span class="comment-name">{{ comment.nickname }}</span>
            <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
          </div>
          <p class="comment-text">{{ comment.content }}</p>
        </div>
      </div>
    </div>

    <el-empty v-if="comments.length === 0" description="暂无评论" :image-size="60" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { noteApi } from '../api/note'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'

const props = defineProps({ noteId: { type: [Number, String], required: true } })
const userStore = useUserStore()

const comments = ref([])
const newComment = ref('')
const submitting = ref(false)

function formatTime(t) {
  if (!t) return ''
  const d = new Date(t)
  const now = new Date()
  const diff = (now - d) / 1000
  if (diff < 60) return '刚刚'
  if (diff < 3600) return Math.floor(diff / 60) + '分钟前'
  if (diff < 86400) return Math.floor(diff / 3600) + '小时前'
  return d.toLocaleDateString('zh-CN')
}

async function fetchComments() {
  const res = await noteApi.getComments(props.noteId)
  comments.value = res.data || []
}

async function submitComment() {
  if (!newComment.value.trim()) return
  submitting.value = true
  try {
    await noteApi.addComment(props.noteId, { content: newComment.value.trim() })
    newComment.value = ''
    await fetchComments()
    ElMessage.success('评论成功')
  } finally {
    submitting.value = false
  }
}

onMounted(fetchComments)
</script>

<style scoped>
.comment-section {
  background: var(--card-bg);
  border-radius: var(--radius);
  padding: 20px;
  box-shadow: var(--shadow);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
}

.comment-input {
  margin-bottom: 20px;
}

.login-hint {
  margin-bottom: 16px;
  font-size: 14px;
  color: var(--text-secondary);
}

.login-hint a {
  color: var(--primary);
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.comment-item {
  display: flex;
  gap: 12px;
}

.comment-content {
  flex: 1;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.comment-name {
  font-size: 13px;
  font-weight: 500;
}

.comment-time {
  font-size: 11px;
  color: var(--text-light);
}

.comment-text {
  font-size: 14px;
  line-height: 1.5;
  color: var(--text-primary);
}
</style>
