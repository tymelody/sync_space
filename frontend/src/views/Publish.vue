<template>
  <div class="publish-page">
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
        <h1 class="header-title">发布笔记</h1>
        <button class="publish-btn" @click="handlePublish" :disabled="loading || !form.content">
          <span v-if="!loading">发布</span>
          <span v-else>发布中...</span>
        </button>
      </div>
    </header>

    <main class="main-content">
      <div class="publish-container">
        <div class="editor-section glass-card">
          <div class="title-input-wrapper">
            <input
              type="text"
              v-model="form.title"
              placeholder="添加标题会有更多赞哦~"
              class="title-input"
              maxlength="100"
            />
            <span class="char-count">{{ form.title.length }}/100</span>
          </div>

          <div class="content-editor">
            <textarea
              v-model="form.content"
              placeholder="分享你的想法..."
              class="content-textarea"
              rows="12"
            ></textarea>
          </div>

          <div class="media-upload-section">
            <div class="upload-header">
              <span class="upload-label">添加图片/视频</span>
              <span class="upload-hint">最多9张</span>
            </div>
            <div class="media-grid">
              <div
                v-for="(media, index) in form.mediaUrls"
                :key="index"
                class="media-preview"
              >
                <img v-if="isImage(media)" :src="media" alt="" />
                <video v-else :src="media"></video>
                <button class="remove-media" @click="removeMedia(index)">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
                    <path d="M18 6L6 18M6 6L18 18" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                  </svg>
                </button>
              </div>
              <label v-if="form.mediaUrls.length < 9" class="upload-trigger">
                <input type="file" multiple accept="image/*,video/*" @change="handleMediaSelect" hidden />
                <svg width="32" height="32" viewBox="0 0 24 24" fill="none">
                  <path d="M12 5V19M5 12H19" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                </svg>
                <span>上传</span>
              </label>
            </div>
          </div>
        </div>

        <div class="options-section glass-card">
          <div class="option-group">
            <label class="option-label">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                <path d="M20.59 13.41L13.42 20.58C13.2343 20.766 13.0137 20.9135 12.7709 21.0141C12.5281 21.1148 12.2678 21.1666 12.005 21.1666C11.7422 21.1666 11.4819 21.1148 11.2391 21.0141C10.9963 20.9135 10.7757 20.766 10.59 20.58L2 12V2H12L20.58 10.58C20.766 10.7757 20.9135 10.9963 21.0141 11.2391C21.1148 11.4819 21.1666 11.7422 21.1666 12.005C21.1666 12.2678 21.1148 12.5281 21.0141 12.7709C20.9135 13.0137 20.766 13.2343 20.58 13.43" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <circle cx="7" cy="7" r="1.5" stroke="currentColor" stroke-width="2"/>
              </svg>
              话题
            </label>
            <div class="tags-input-wrapper">
              <input
                type="text"
                v-model="tagInput"
                placeholder="添加话题"
                class="tag-input"
                @keydown.enter="addTag"
              />
              <button class="add-tag-btn" @click="addTag">添加</button>
            </div>
            <div class="selected-tags">
              <span v-for="(tag, index) in form.tags" :key="tag" class="selected-tag">
                {{ tag }}
                <button @click="removeTag(index)">
                  <svg width="12" height="12" viewBox="0 0 24 24" fill="none">
                    <path d="M18 6L6 18M6 6L18 18" stroke="currentColor" stroke-width="2"/>
                  </svg>
                </button>
              </span>
            </div>
            <div class="popular-tags">
              <span class="popular-label">热门话题</span>
              <div class="popular-list">
                <button
                  v-for="tag in popularTags"
                  :key="tag"
                  class="popular-tag"
                  @click="form.tags.push(tag)"
                  :disabled="form.tags.includes(tag) || form.tags.length >= 5"
                >
                  #{{ tag }}
                </button>
              </div>
            </div>
          </div>

          <div class="option-group">
            <label class="option-label">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                <path d="M21 10C21 17 12 23 12 23C12 23 3 17 3 10C3 7.61305 3.94821 5.32387 5.63604 3.63604C7.32387 1.94821 9.61305 1 12 1C14.3869 1 16.6761 1.94821 18.364 3.63604C20.0518 5.32387 21 7.61305 21 10Z" stroke="currentColor" stroke-width="2"/>
                <circle cx="12" cy="10" r="3" stroke="currentColor" stroke-width="2"/>
              </svg>
              可见性
            </label>
            <div class="visibility-options">
              <button
                v-for="option in visibilityOptions"
                :key="option.value"
                class="visibility-btn"
                :class="{ active: form.visibility === option.value }"
                @click="form.visibility = option.value"
              >
                <component :is="option.icon" />
                {{ option.label }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, h } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { noteApi } from '@/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

const form = ref({
  title: '',
  content: '',
  mediaUrls: [],
  tags: [],
  visibility: 'public'
})

const tagInput = ref('')
const loading = ref(false)

const popularTags = ['学习', '生活', '美食', '旅行', '摄影', '科技', '运动', '阅读', '电影', '音乐']

const PublicIcon = {
  render() {
    return h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none' }, [
      h('circle', { cx: 12, cy: 12, r: 10, stroke: 'currentColor', 'stroke-width': 2 }),
      h('path', { d: 'M2 12H22M12 2C15.3137 5.33333 15.3137 18.6667 12 22C8.68629 18.6667 8.68629 5.33333 12 2', stroke: 'currentColor', 'stroke-width': 2 })
    ])
  }
}

const PrivateIcon = {
  render() {
    return h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none' }, [
      h('rect', { x: 3, y: 11, width: 18, height: 11, rx: 2, stroke: 'currentColor', 'stroke-width': 2 }),
      h('path', { d: 'M7 11V7C7 4.23858 9.23858 2 12 2C14.7614 2 17 4.23858 17 7V11', stroke: 'currentColor', 'stroke-width': 2, 'stroke-linecap': 'round' })
    ])
  }
}

const visibilityOptions = [
  { value: 'public', label: '公开', icon: PublicIcon },
  { value: 'private', label: '私密', icon: PrivateIcon }
]

function isImage(url) {
  return /\.(jpg|jpeg|png|gif|webp)$/i.test(url)
}

function handleMediaSelect(event) {
  const files = event.target.files
  for (let file of files) {
    if (form.value.mediaUrls.length >= 9) break
    const reader = new FileReader()
    reader.onload = (e) => {
      form.value.mediaUrls.push(e.target.result)
    }
    reader.readAsDataURL(file)
  }
}

function removeMedia(index) {
  form.value.mediaUrls.splice(index, 1)
}

function addTag() {
  const tag = tagInput.value.trim().replace(/^#/, '')
  if (tag && !form.value.tags.includes(tag) && form.value.tags.length < 5) {
    form.value.tags.push(tag)
    tagInput.value = ''
  }
}

function removeTag(index) {
  form.value.tags.splice(index, 1)
}

async function handlePublish() {
  if (!authStore.isLoggedIn) {
    router.push('/login')
    return
  }

  if (!form.value.content.trim()) {
    ElMessage.warning('请输入内容')
    return
  }

  loading.value = true
  try {
    const data = {
      title: form.value.title,
      content: form.value.content,
      mediaUrls: JSON.stringify(form.value.mediaUrls),
      tags: JSON.stringify(form.value.tags),
      visibility: form.value.visibility
    }
    await noteApi.createNote(data)
    ElMessage.success('发布成功！')
    router.push('/')
  } catch (error) {
    ElMessage.error('发布失败，请重试')
  } finally {
    loading.value = false
  }
}

function goBack() {
  router.back()
}
</script>

<style scoped>
* { margin: 0; padding: 0; box-sizing: border-box; }

.publish-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #0a0a0f 0%, #1a1a2e 50%, #16213e 100%);
  position: relative;
}

.bg-gradient-orbs { position: fixed; top: 0; left: 0; width: 100%; height: 100%; pointer-events: none; overflow: hidden; z-index: 0; }
.orb { position: absolute; border-radius: 50%; filter: blur(80px); opacity: 0.3; animation: float 20s ease-in-out infinite; }
.orb-1 { width: 600px; height: 600px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); top: -200px; right: -200px; }
.orb-2 { width: 500px; height: 500px; background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); bottom: -150px; left: -150px; animation-delay: -5s; }
.orb-3 { width: 400px; height: 400px; background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); top: 50%; left: 50%; transform: translate(-50%, -50%); animation-delay: -10s; }
@keyframes float { 0%, 100% { transform: translate(0, 0) scale(1); } 25% { transform: translate(50px, -50px) scale(1.1); } 50% { transform: translate(-30px, 30px) scale(0.95); } 75% { transform: translate(-50px, -30px) scale(1.05); } }

.glass-header { position: sticky; top: 0; z-index: 100; background: rgba(10, 10, 15, 0.8); backdrop-filter: blur(20px); border-bottom: 1px solid rgba(255, 255, 255, 0.1); }
.header-content { max-width: 1000px; margin: 0 auto; padding: 16px 24px; display: flex; align-items: center; justify-content: space-between; }
.back-button { display: flex; align-items: center; gap: 8px; background: rgba(255, 255, 255, 0.1); border: 1px solid rgba(255, 255, 255, 0.1); color: white; padding: 10px 20px; border-radius: 12px; cursor: pointer; transition: all 0.3s ease; font-size: 14px; }
.back-button:hover { background: rgba(255, 255, 255, 0.2); transform: translateX(-4px); }
.header-title { font-size: 18px; font-weight: 600; color: white; }
.publish-btn { padding: 10px 28px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border: none; border-radius: 12px; color: white; font-size: 15px; font-weight: 600; cursor: pointer; transition: all 0.3s ease; }
.publish-btn:hover:not(:disabled) { transform: scale(1.05); box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4); }
.publish-btn:disabled { opacity: 0.5; cursor: not-allowed; }

.main-content { position: relative; z-index: 2; max-width: 1000px; margin: 0 auto; padding: 32px 24px; }
.glass-card { background: rgba(255, 255, 255, 0.05); backdrop-filter: blur(20px); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 24px; padding: 24px; margin-bottom: 20px; }
.publish-container { display: grid; grid-template-columns: 1fr 300px; gap: 20px; }

.editor-section {}
.title-input-wrapper { position: relative; margin-bottom: 16px; }
.title-input { width: 100%; padding: 16px; background: rgba(255, 255, 255, 0.05); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 12px; color: white; font-size: 18px; font-weight: 600; outline: none; transition: all 0.3s ease; }
.title-input:focus { border-color: #667eea; background: rgba(102, 126, 234, 0.1); }
.title-input::placeholder { color: rgba(255, 255, 255, 0.4); }
.char-count { position: absolute; right: 16px; bottom: 16px; font-size: 12px; color: rgba(255, 255, 255, 0.4); }

.content-editor {}
.content-textarea { width: 100%; padding: 16px; background: rgba(255, 255, 255, 0.05); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 12px; color: white; font-size: 15px; line-height: 1.8; resize: none; outline: none; transition: all 0.3s ease; font-family: inherit; }
.content-textarea:focus { border-color: #667eea; background: rgba(102, 126, 234, 0.1); }
.content-textarea::placeholder { color: rgba(255, 255, 255, 0.4); }

.media-upload-section { margin-top: 20px; }
.upload-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.upload-label { font-size: 14px; font-weight: 500; color: white; }
.upload-hint { font-size: 12px; color: rgba(255, 255, 255, 0.4); }
.media-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; }
.media-preview { aspect-ratio: 1; border-radius: 12px; overflow: hidden; position: relative; }
.media-preview img, .media-preview video { width: 100%; height: 100%; object-fit: cover; }
.remove-media { position: absolute; top: 8px; right: 8px; width: 28px; height: 28px; display: flex; align-items: center; justify-content: center; background: rgba(0, 0, 0, 0.6); border: none; border-radius: 50%; color: white; cursor: pointer; transition: all 0.3s ease; }
.remove-media:hover { background: rgba(255, 107, 107, 0.8); transform: scale(1.1); }
.upload-trigger { aspect-ratio: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 8px; background: rgba(255, 255, 255, 0.03); border: 2px dashed rgba(255, 255, 255, 0.2); border-radius: 12px; color: rgba(255, 255, 255, 0.5); cursor: pointer; transition: all 0.3s ease; }
.upload-trigger:hover { background: rgba(255, 255, 255, 0.08); border-color: #667eea; color: #667eea; }
.upload-trigger span { font-size: 12px; }

.option-group { margin-bottom: 24px; }
.option-group:last-child { margin-bottom: 0; }
.option-label { display: flex; align-items: center; gap: 10px; font-size: 14px; font-weight: 500; color: white; margin-bottom: 12px; }
.tags-input-wrapper { display: flex; gap: 8px; margin-bottom: 12px; }
.tag-input { flex: 1; padding: 12px 16px; background: rgba(255, 255, 255, 0.05); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 10px; color: white; font-size: 14px; outline: none; transition: all 0.3s ease; }
.tag-input:focus { border-color: #667eea; }
.tag-input::placeholder { color: rgba(255, 255, 255, 0.4); }
.add-tag-btn { padding: 12px 20px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border: none; border-radius: 10px; color: white; font-size: 14px; cursor: pointer; transition: all 0.3s ease; }
.add-tag-btn:hover { transform: scale(1.05); }
.selected-tags { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 12px; }
.selected-tag { display: flex; align-items: center; gap: 6px; padding: 8px 12px; background: rgba(102, 126, 234, 0.2); border: 1px solid rgba(102, 126, 234, 0.4); border-radius: 20px; color: #667eea; font-size: 13px; }
.selected-tag button { background: none; border: none; color: inherit; cursor: pointer; padding: 0; display: flex; }
.popular-tags {}
.popular-label { font-size: 12px; color: rgba(255, 255, 255, 0.4); margin-bottom: 8px; display: block; }
.popular-list { display: flex; flex-wrap: wrap; gap: 8px; }
.popular-tag { padding: 8px 14px; background: rgba(255, 255, 255, 0.05); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 20px; color: rgba(255, 255, 255, 0.7); font-size: 13px; cursor: pointer; transition: all 0.3s ease; }
.popular-tag:hover:not(:disabled) { background: rgba(102, 126, 234, 0.2); border-color: #667eea; color: #667eea; }
.popular-tag:disabled { opacity: 0.4; cursor: not-allowed; }

.visibility-options { display: flex; gap: 12px; }
.visibility-btn { flex: 1; display: flex; align-items: center; justify-content: center; gap: 8px; padding: 14px; background: rgba(255, 255, 255, 0.05); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 12px; color: rgba(255, 255, 255, 0.7); font-size: 14px; cursor: pointer; transition: all 0.3s ease; }
.visibility-btn:hover { background: rgba(255, 255, 255, 0.1); }
.visibility-btn.active { background: rgba(102, 126, 234, 0.2); border-color: #667eea; color: #667eea; }

@media (max-width: 768px) {
  .publish-container { grid-template-columns: 1fr; }
  .media-grid { grid-template-columns: repeat(2, 1fr); }
}
</style>
