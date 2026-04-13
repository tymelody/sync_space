<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索笔记..." size="large" class="note-search-input"
                @keyup.enter="doSearch" clearable>
        <template #prefix>
          <el-icon @click="doSearch"><Search /></el-icon>
        </template>
      </el-input>
    </div>

    <div class="waterfall" v-loading="loading">
      <NoteCard v-for="note in results" :key="note.id" :note="note"
                @click="$router.push(`/note/${note.id}`)" />
    </div>

    <el-empty v-if="searched && results.length === 0" description="没有找到相关笔记" />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { noteApi } from '../api/note'
import NoteCard from '../components/NoteCard.vue'

const keyword = ref('')
const results = ref([])
const loading = ref(false)
const searched = ref(false)

async function doSearch() {
  if (!keyword.value.trim()) return
  loading.value = true
  searched.value = true
  try {
    const res = await noteApi.getFeed({ page: 1, size: 30, tag: keyword.value.trim() })
    results.value = res.data.records || []
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.search-bar {
  max-width: 600px;
  margin: 0 auto 32px;
}

.note-search-input :deep(.el-input__wrapper) {
  min-height: 40px;
  border-radius: 8px;
  background: #ffffff;
  box-shadow: 0 0 0 1px #d8dee7 inset;
}

.note-search-input :deep(.el-input__wrapper:hover),
.note-search-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px var(--primary) inset;
}

.note-search-input :deep(.el-input__prefix-inner),
.note-search-input :deep(.el-input__suffix-inner) {
  color: #9ca3af;
}

.note-search-input :deep(.el-input__inner) {
  color: #374151;
  font-size: 16px;
}

.note-search-input :deep(.el-input__inner::placeholder) {
  color: #9ca3af;
}

.waterfall {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
}
</style>
