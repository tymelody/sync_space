<template>
  <div class="page-container" v-loading="loading">
    <div class="profile-header" v-if="profile">
      <div class="profile-info">
        <el-avatar :src="profile.avatar" :size="80" />
        <div class="profile-detail">
          <h2>{{ profile.nickname || profile.username }}</h2>
          <p class="profile-bio">{{ profile.bio || '这个人很懒，什么都没写~' }}</p>
          <div class="profile-stats">
            <span><strong>{{ profile.noteCount }}</strong> 笔记</span>
            <span><strong>{{ profile.followerCount }}</strong> 粉丝</span>
            <span><strong>{{ profile.followingCount }}</strong> 关注</span>
          </div>
        </div>
        <div class="profile-actions" v-if="!isSelf">
          <el-button :type="profile.isFollowed ? '' : 'primary'" @click="handleFollow" round>
            {{ profile.isFollowed ? '已关注' : '关注' }}
          </el-button>
        </div>
        <div class="profile-actions" v-else>
          <el-button @click="showEdit = true" round>编辑资料</el-button>
          <el-button @click="handleLogout" round>退出登录</el-button>
        </div>
      </div>

      <div class="profile-tags" v-if="tagList.length">
        <el-tag v-for="t in tagList" :key="t" effect="plain" round size="small">{{ t }}</el-tag>
      </div>
    </div>

    <el-tabs v-model="activeTab" @tab-change="onTabChange">
      <el-tab-pane label="笔记" name="notes">
        <div class="waterfall">
          <NoteCard v-for="note in notes" :key="note.id" :note="note"
                    @click="$router.push(`/note/${note.id}`)" />
        </div>
        <el-empty v-if="notes.length === 0" description="暂无笔记" />
      </el-tab-pane>
      <el-tab-pane v-if="isSelf" label="收藏" name="collections">
        <div class="waterfall">
          <NoteCard v-for="note in collections" :key="note.id" :note="note"
                    @click="$router.push(`/note/${note.id}`)" />
        </div>
        <el-empty v-if="collections.length === 0" description="暂无收藏" />
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="showEdit" title="编辑资料" width="480px">
      <el-form :model="editForm" label-position="top">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="editForm.bio" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="兴趣标签 (JSON)">
          <el-input v-model="editForm.tags" placeholder='["电影","音乐"]' />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEdit = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { userApi } from '../api/user'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import NoteCard from '../components/NoteCard.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const profile = ref(null)
const loading = ref(true)
const notes = ref([])
const collections = ref([])
const activeTab = ref('notes')
const showEdit = ref(false)
const editForm = ref({ nickname: '', bio: '', tags: '' })

const userId = computed(() => route.params.id || userStore.user?.id)
const isSelf = computed(() => {
  return userStore.user && String(userId.value) === String(userStore.user.id)
})

const tagList = computed(() => {
  if (!profile.value?.tags) return []
  try { return JSON.parse(profile.value.tags) } catch { return [] }
})

async function fetchProfile() {
  loading.value = true
  try {
    if (userId.value) {
      const res = await userApi.getProfile(userId.value)
      profile.value = res.data
      editForm.value = {
        nickname: res.data.nickname || '',
        bio: res.data.bio || '',
        tags: res.data.tags || ''
      }
    }
    await fetchNotes()
  } finally {
    loading.value = false
  }
}

async function fetchNotes() {
  if (!userId.value) return
  const res = await userApi.getUserNotes(userId.value, { page: 1, size: 50 })
  notes.value = res.data.records || []
}

async function fetchCollections() {
  if (!isSelf.value) return
  const res = await userApi.getMyCollections({ page: 1, size: 50 })
  collections.value = res.data.records || []
}

function onTabChange(tab) {
  if (tab === 'collections' && collections.value.length === 0) {
    fetchCollections()
  }
}

async function handleFollow() {
  const res = await userApi.toggleFollow(userId.value)
  profile.value.isFollowed = res.data
  profile.value.followerCount += res.data ? 1 : -1
}

async function handleSave() {
  const res = await userApi.updateMe(editForm.value)
  profile.value = res.data
  userStore.updateUser(res.data)
  showEdit.value = false
  ElMessage.success('保存成功')
}

function handleLogout() {
  userStore.logout()
  router.push('/login')
}

watch(() => route.params.id, () => {
  fetchProfile()
})

onMounted(() => {
  if (!userId.value && !userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  fetchProfile()
})
</script>

<style scoped>
.profile-header {
  background: var(--card-bg);
  border-radius: var(--radius);
  padding: 28px;
  margin-bottom: 24px;
  box-shadow: var(--shadow);
}

.profile-info {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 16px;
}

.profile-detail h2 {
  font-size: 22px;
  margin-bottom: 4px;
}

.profile-bio {
  color: var(--text-secondary);
  font-size: 14px;
  margin-bottom: 12px;
}

.profile-stats {
  display: flex;
  gap: 24px;
  font-size: 14px;
  color: var(--text-secondary);
}

.profile-stats strong {
  color: var(--text-primary);
  font-size: 16px;
}

.profile-actions {
  margin-left: auto;
  display: flex;
  gap: 8px;
}

.profile-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.waterfall {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
  margin-top: 16px;
}
</style>
