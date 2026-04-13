<template>
  <div class="page-container">
    <div class="publish-card">
      <h2 class="page-title">发布笔记</h2>

      <el-form :model="form" label-position="top">
        <el-form-item label="笔记类型">
          <el-radio-group v-model="form.type">
            <el-radio :value="1">图文笔记</el-radio>
            <el-radio :value="2">视频笔记</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="写下你的标题..." maxlength="100" show-word-limit />
        </el-form-item>

        <el-form-item label="上传媒体">
          <el-upload ref="uploadRef" :auto-upload="false" :on-change="handleFileChange"
                     :file-list="fileList" list-type="picture-card"
                     :accept="form.type === 1 ? 'image/*' : 'video/*'" :limit="form.type === 1 ? 9 : 1">
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>

        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="8"
                    placeholder="分享你的想法..." maxlength="5000" show-word-limit />
        </el-form-item>

        <el-form-item label="标签">
          <div class="tag-select">
            <el-tag v-for="t in form.tags" :key="t" closable @close="removeTag(t)"
                    effect="dark" round>{{ t }}</el-tag>
            <el-select v-model="newTag" placeholder="添加标签" filterable allow-create
                       @change="addTag" size="small" style="width: 120px">
              <el-option v-for="t in suggestedTags" :key="t" :label="t" :value="t" />
            </el-select>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" @click="handlePublish" :loading="publishing" round>
            发布笔记
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, shallowRef } from 'vue'
import { useRouter } from 'vue-router'
import { noteApi } from '../api/note'
import { fileApi } from '../api/file'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const router = useRouter()
const uploadRef = ref()
const publishing = ref(false)
const fileList = ref([])
const newTag = ref('')
const rawFiles = shallowRef([])

const form = reactive({
  title: '',
  content: '',
  type: 1,
  tags: [],
  mediaUrls: [],
  coverUrl: ''
})

const suggestedTags = ['电影', '音乐', '学习', '美食', '旅行', '摄影', '校园', '游戏', '运动', '读书']

function handleFileChange(file, list) {
  fileList.value = list
  rawFiles.value = list.map(f => f.raw).filter(Boolean)
}

function addTag(t) {
  if (t && !form.tags.includes(t)) {
    form.tags.push(t)
  }
  newTag.value = ''
}

function removeTag(t) {
  form.tags = form.tags.filter(tag => tag !== t)
}

async function handlePublish() {
  if (!form.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }

  publishing.value = true
  try {
    if (rawFiles.value.length > 0) {
      const res = await fileApi.batchUpload(rawFiles.value)
      form.mediaUrls = res.data
      form.coverUrl = res.data[0]
    }

    await noteApi.create(form)
    ElMessage.success('发布成功！')
    router.push('/')
  } catch (e) {
    // handled by interceptor
  } finally {
    publishing.value = false
  }
}
</script>

<style scoped>
.publish-card {
  max-width: 720px;
  margin: 0 auto;
  background: var(--card-bg);
  border-radius: var(--radius);
  padding: 36px;
  box-shadow: var(--shadow);
}

.page-title {
  font-size: 22px;
  font-weight: 600;
  margin-bottom: 28px;
}

.tag-select {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  align-items: center;
}
</style>
