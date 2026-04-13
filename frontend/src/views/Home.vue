<template>
  <div class="page-container">
    <div class="home-layout">
      <aside class="tag-sidebar">
        <h2 class="section-title">发现</h2>
        <div class="sidebar-list">
          <button
            v-for="t in tags"
            :key="t"
            type="button"
            class="sidebar-item"
            :class="{ active: (t === '全部' && currentTag === '') || currentTag === t }"
            @click="selectTag(t)"
          >
            <span class="dot"></span>
            <span>{{ t }}</span>
          </button>
        </div>
      </aside>

      <main class="home-main">
        <div class="waterfall" v-loading="loading">
          <NoteCard v-for="note in notes" :key="note.id" :note="note" @click="goDetail(note.id)" />
        </div>

        <div class="load-more" v-if="hasMore">
          <el-button @click="loadMore" :loading="loadingMore" round>加载更多</el-button>
        </div>

        <el-empty v-if="!loading && notes.length === 0" description="暂无笔记，快去发布第一篇吧~" />
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { noteApi } from '../api/note'
import NoteCard from '../components/NoteCard.vue'

const router = useRouter()
const notes = ref([])
const loading = ref(true)
const loadingMore = ref(false)
const currentTag = ref('')
const page = ref(1)
const hasMore = ref(true)

const tags = ['全部', '电影', '音乐', '学习', '美食', '旅行', '摄影', '校园', '游戏']

async function fetchNotes(reset = false) {
  if (reset) {
    page.value = 1
    notes.value = []
    hasMore.value = true
  }

  const tag = currentTag.value === '全部' ? '' : currentTag.value
  const res = await noteApi.getFeed({ page: page.value, size: 12, tag })
  const newNotes = res.data.records || []

  if (reset) {
    notes.value = newNotes
  } else {
    notes.value = [...notes.value, ...newNotes]
  }

  hasMore.value = notes.value.length < (res.data.total || 0)
}

function selectTag(t) {
  currentTag.value = t === '全部' ? '' : t
  loading.value = true
  fetchNotes(true).finally(() => { loading.value = false })
}

async function loadMore() {
  loadingMore.value = true
  page.value++
  await fetchNotes()
  loadingMore.value = false
}

function goDetail(id) {
  router.push(`/note/${id}`)
}

onMounted(async () => {
  await fetchNotes(true)
  loading.value = false
})
</script>

<style scoped>
.home-layout {
  display: grid;
  grid-template-columns: 220px 1fr;
  gap: 20px;
  align-items: start;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 14px;
  color: var(--text-primary);
}

.tag-sidebar {
  position: sticky;
  top: 76px;
  background: var(--card-bg);
  border-radius: var(--radius);
  border: 1px solid var(--border);
  padding: 16px 12px;
  box-shadow: var(--shadow);
}

.sidebar-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.sidebar-item {
  width: 100%;
  border: 0;
  background: transparent;
  padding: 10px 12px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.2s;
}

.sidebar-item:hover {
  color: var(--text-primary);
  background: #f4f6fb;
}

.sidebar-item.active {
  color: var(--text-primary);
  background: #f1f4ff;
  font-weight: 600;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #c3cad8;
}

.sidebar-item.active .dot {
  background: var(--primary);
}

.home-main {
  min-width: 0;
}

.waterfall {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
  min-height: 200px;
}

.load-more {
  text-align: center;
  padding: 32px 0;
}

@media (max-width: 900px) {
  .home-layout {
    grid-template-columns: 1fr;
  }

  .tag-sidebar {
    position: static;
  }

  .sidebar-list {
    flex-direction: row;
    overflow-x: auto;
    padding-bottom: 6px;
  }

  .sidebar-item {
    flex: 0 0 auto;
  }
}
</style>
