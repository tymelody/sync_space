<template>
  <header class="navbar">
    <div class="nav-inner">
      <router-link to="/" class="nav-logo">
        <span class="logo-text">同频</span>
        <span class="logo-sub">SyncSpace</span>
      </router-link>

      <nav class="nav-links">
        <router-link to="/" class="nav-link" active-class="active">
          <span>发现</span>
        </router-link>
        <router-link to="/cinema" class="nav-link" active-class="active">
          <span>同步影院</span>
        </router-link>
        <router-link to="/search" class="nav-link" active-class="active">
          <span>搜索</span>
        </router-link>
      </nav>

      <div class="nav-actions">
        <template v-if="userStore.isLoggedIn">
          <el-button type="primary" round size="small" @click="$router.push('/publish')">
            + 发布
          </el-button>
          <el-dropdown trigger="click">
            <el-avatar :src="userStore.user?.avatar" :size="32" class="nav-avatar" />
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push(`/profile/${userStore.user?.id}`)">
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button round size="small" @click="$router.push('/login')">登录</el-button>
          <el-button type="primary" round size="small" @click="$router.push('/register')">注册</el-button>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.navbar {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--border);
  height: 60px;
}

.nav-inner {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 20px;
  gap: 32px;
}

.nav-logo {
  display: flex;
  align-items: baseline;
  gap: 6px;
  text-decoration: none;
}

.logo-text {
  font-size: 22px;
  font-weight: 700;
  color: var(--primary);
  letter-spacing: 2px;
}

.logo-sub {
  font-size: 11px;
  color: var(--text-light);
  font-weight: 400;
}

.nav-links {
  display: flex;
  gap: 4px;
}

.nav-link {
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
  transition: all 0.2s;
  text-decoration: none;
}

.nav-link:hover {
  color: var(--primary);
  background: var(--primary-bg);
}

.nav-link.active {
  color: var(--primary);
  background: var(--primary-bg);
}

.nav-actions {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 12px;
}

.nav-avatar {
  cursor: pointer;
  transition: transform 0.2s;
}

.nav-avatar:hover {
  transform: scale(1.05);
}
</style>
