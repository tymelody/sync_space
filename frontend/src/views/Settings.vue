<template>
  <div class="settings-page">
    <div class="bg-gradient-orbs">
      <div class="orb orb-1"></div>
      <div class="orb orb-2"></div>
      <div class="orb orb-3"></div>
    </div>

    <header class="glass-header">
      <div class="header-content">
        <button class="back-button" @click="$router.push('/profile')">
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
            <path d="M19 12H5M5 12L12 19M5 12L12 5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          <span>返回</span>
        </button>
        <h1 class="header-title">设置</h1>
        <div class="header-spacer"></div>
      </div>
    </header>

    <main class="main-content">
      <div class="settings-container">
        <nav class="settings-nav glass-card">
          <button
            v-for="section in sections"
            :key="section.key"
            class="nav-item"
            :class="{ active: activeSection === section.key }"
            @click="activeSection = section.key"
          >
            <component :is="section.icon" />
            {{ section.label }}
          </button>
        </nav>

        <div class="settings-content glass-card">
          <div v-if="activeSection === 'profile'" class="section">
            <h2 class="section-title">个人资料</h2>
            <div class="avatar-upload">
              <img :src="form.avatar || defaultAvatar" alt="avatar" class="avatar-preview"/>
              <label class="upload-btn">
                <input type="file" accept="image/*" @change="handleAvatarChange" hidden />
                更换头像
              </label>
            </div>
            <div class="form-group">
              <label>用户名</label>
              <input type="text" v-model="form.username" placeholder="输入用户名" />
            </div>
            <div class="form-group">
              <label>个人简介</label>
              <textarea v-model="form.bio" placeholder="介绍一下自己" rows="3"></textarea>
            </div>
            <div class="form-group">
              <label>兴趣标签</label>
              <div class="tags-input">
                <span v-for="(tag, index) in form.tags" :key="tag" class="tag">
                  {{ tag }}
                  <button @click="removeTag(index)">
                    <svg width="12" height="12" viewBox="0 0 24 24" fill="none">
                      <path d="M18 6L6 18M6 6L18 18" stroke="currentColor" stroke-width="2"/>
                    </svg>
                  </button>
                </span>
                <input
                  v-if="form.tags.length < 5"
                  type="text"
                  v-model="newTag"
                  placeholder="添加标签"
                  @keydown.enter="addTag"
                />
              </div>
            </div>
            <button class="save-btn" @click="saveProfile">保存修改</button>
          </div>

          <div v-if="activeSection === 'account'" class="section">
            <h2 class="section-title">账号安全</h2>
            <div class="form-group">
              <label>绑定邮箱</label>
              <input type="email" v-model="form.email" placeholder="输入邮箱" />
            </div>
            <div class="form-group">
              <label>修改密码</label>
              <input type="password" v-model="form.newPassword" placeholder="输入新密码" />
            </div>
            <div class="form-group">
              <label>确认密码</label>
              <input type="password" v-model="form.confirmPassword" placeholder="确认新密码" />
            </div>
            <button class="save-btn" @click="savePassword">修改密码</button>
          </div>

          <div v-if="activeSection === 'privacy'" class="section">
            <h2 class="section-title">隐私设置</h2>
            <div class="toggle-group">
              <div class="toggle-item">
                <div class="toggle-info">
                  <span class="toggle-label">允许他人查看我的笔记</span>
                  <span class="toggle-desc">关闭后你的笔记仅自己可见</span>
                </div>
                <button class="toggle-btn" :class="{ active: settings.publicNotes }" @click="settings.publicNotes = !settings.publicNotes">
                  <span class="toggle-ball"></span>
                </button>
              </div>
              <div class="toggle-item">
                <div class="toggle-info">
                  <span class="toggle-label">允许他人关注</span>
                  <span class="toggle-desc">关闭后他人无法关注你</span>
                </div>
                <button class="toggle-btn" :class="{ active: settings.allowFollow }" @click="settings.allowFollow = !settings.allowFollow">
                  <span class="toggle-ball"></span>
                </button>
              </div>
              <div class="toggle-item">
                <div class="toggle-info">
                  <span class="toggle-label">显示在线状态</span>
                  <span class="toggle-desc">关闭后你的在线状态将被隐藏</span>
                </div>
                <button class="toggle-btn" :class="{ active: settings.showOnline }" @click="settings.showOnline = !settings.showOnline">
                  <span class="toggle-ball"></span>
                </button>
              </div>
            </div>
          </div>

          <div v-if="activeSection === 'notifications'" class="section">
            <h2 class="section-title">通知设置</h2>
            <div class="toggle-group">
              <div class="toggle-item">
                <div class="toggle-info">
                  <span class="toggle-label">新粉丝通知</span>
                  <span class="toggle-desc">有人关注你时接收通知</span>
                </div>
                <button class="toggle-btn" :class="{ active: notifications.newFollower }" @click="notifications.newFollower = !notifications.newFollower">
                  <span class="toggle-ball"></span>
                </button>
              </div>
              <div class="toggle-item">
                <div class="toggle-info">
                  <span class="toggle-label">点赞通知</span>
                  <span class="toggle-desc">有人点赞你的笔记时接收通知</span>
                </div>
                <button class="toggle-btn" :class="{ active: notifications.like }" @click="notifications.like = !notifications.like">
                  <span class="toggle-ball"></span>
                </button>
              </div>
              <div class="toggle-item">
                <div class="toggle-info">
                  <span class="toggle-label">评论通知</span>
                  <span class="toggle-desc">有人评论你的笔记时接收通知</span>
                </div>
                <button class="toggle-btn" :class="{ active: notifications.comment }" @click="notifications.comment = !notifications.comment">
                  <span class="toggle-ball"></span>
                </button>
              </div>
              <div class="toggle-item">
                <div class="toggle-info">
                  <span class="toggle-label">房间邀请</span>
                  <span class="toggle-desc">有人邀请你加入房间时接收通知</span>
                </div>
                <button class="toggle-btn" :class="{ active: notifications.roomInvite }" @click="notifications.roomInvite = !notifications.roomInvite">
                  <span class="toggle-ball"></span>
                </button>
              </div>
            </div>
          </div>

          <div v-if="activeSection === 'about'" class="section">
            <h2 class="section-title">关于同频</h2>
            <div class="about-info">
              <div class="app-logo">
                <svg width="64" height="64" viewBox="0 0 48 48" fill="none">
                  <circle cx="24" cy="24" r="20" stroke="url(#aboutGradient)" stroke-width="3"/>
                  <circle cx="24" cy="24" r="12" stroke="url(#aboutGradient)" stroke-width="2"/>
                  <circle cx="24" cy="24" r="4" fill="url(#aboutGradient)"/>
                  <defs>
                    <linearGradient id="aboutGradient" x1="0" y1="0" x2="48" y2="48">
                      <stop offset="0%" stop-color="#667eea"/>
                      <stop offset="100%" stop-color="#764ba2"/>
                    </linearGradient>
                  </defs>
                </svg>
                <h3>同频 SyncSpace</h3>
                <p>基于实时互动的校园兴趣共鸣社区</p>
              </div>
              <div class="version-info">
                <span class="version-label">版本</span>
                <span class="version-value">1.0.0</span>
              </div>
            </div>
            <div class="about-links">
              <a href="#" class="about-link">用户协议</a>
              <a href="#" class="about-link">隐私政策</a>
              <a href="#" class="about-link">帮助中心</a>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, h } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { userApi } from '@/api'
import { ElMessage } from 'element-plus'

const authStore = useAuthStore()

const activeSection = ref('profile')
const defaultAvatar = 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'
const newTag = ref('')

const form = ref({
  username: authStore.user?.username || '',
  bio: authStore.user?.bio || '',
  avatar: authStore.user?.avatar || '',
  email: '',
  newPassword: '',
  confirmPassword: '',
  tags: []
})

const settings = ref({
  publicNotes: true,
  allowFollow: true,
  showOnline: true
})

const notifications = ref({
  newFollower: true,
  like: true,
  comment: true,
  roomInvite: true
})

const ProfileIcon = {
  render() {
    return h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none' }, [
      h('path', { d: 'M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21', stroke: 'currentColor', 'stroke-width': 2 }),
      h('circle', { cx: 12, cy: 7, r: 4, stroke: 'currentColor', 'stroke-width': 2 })
    ])
  }
}

const AccountIcon = {
  render() {
    return h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none' }, [
      h('rect', { x: 3, y: 11, width: 18, height: 11, rx: 2, stroke: 'currentColor', 'stroke-width': 2 }),
      h('path', { d: 'M7 11V7C7 4.23858 9.23858 2 12 2C14.7614 2 17 4.23858 17 7V11', stroke: 'currentColor', 'stroke-width': 2, 'stroke-linecap': 'round' })
    ])
  }
}

const PrivacyIcon = {
  render() {
    return h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none' }, [
      h('path', { d: 'M12 22C12 22 20 18 20 12V5L12 2L4 5V12C4 18 12 22 12 22Z', stroke: 'currentColor', 'stroke-width': 2, 'stroke-linecap': 'round', 'stroke-linejoin': 'round' })
    ])
  }
}

const NotificationIcon = {
  render() {
    return h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none' }, [
      h('path', { d: 'M18 8C18 6.4087 17.3679 4.88258 16.2426 3.75736C15.1174 2.63214 13.5913 2 12 2C10.4087 2 8.88258 2.63214 7.75736 3.75736C6.63214 4.88258 6 6.4087 6 8C6 15 3 17 3 17H21C21 17 18 15 18 8Z', stroke: 'currentColor', 'stroke-width': 2, 'stroke-linecap': 'round', 'stroke-linejoin': 'round' }),
      h('path', { d: 'M13.73 21C13.5542 21.3031 13.3019 21.5547 12.9982 21.7295C12.6946 21.9044 12.3504 21.9965 12 21.9965C11.6496 21.9965 11.3054 21.9044 11.0018 21.7295C10.6982 21.5547 10.4458 21.3031 10.27 21', stroke: 'currentColor', 'stroke-width': 2, 'stroke-linecap': 'round', 'stroke-linejoin': 'round' })
    ])
  }
}

const AboutIcon = {
  render() {
    return h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none' }, [
      h('circle', { cx: 12, cy: 12, r: 10, stroke: 'currentColor', 'stroke-width': 2 }),
      h('path', { d: 'M12 16V12M12 8H12.01', stroke: 'currentColor', 'stroke-width': 2, 'stroke-linecap': 'round' })
    ])
  }
}

const sections = [
  { key: 'profile', label: '个人资料', icon: ProfileIcon },
  { key: 'account', label: '账号安全', icon: AccountIcon },
  { key: 'privacy', label: '隐私设置', icon: PrivacyIcon },
  { key: 'notifications', label: '通知设置', icon: NotificationIcon },
  { key: 'about', label: '关于', icon: AboutIcon }
]

function handleAvatarChange(event) {
  const file = event.target.files[0]
  if (file) {
    const reader = new FileReader()
    reader.onload = (e) => {
      form.value.avatar = e.target.result
    }
    reader.readAsDataURL(file)
  }
}

function addTag() {
  const tag = newTag.value.trim()
  if (tag && !form.value.tags.includes(tag) && form.value.tags.length < 5) {
    form.value.tags.push(tag)
    newTag.value = ''
  }
}

function removeTag(index) {
  form.value.tags.splice(index, 1)
}

async function saveProfile() {
  try {
    await userApi.updateProfile({
      username: form.value.username,
      bio: form.value.bio,
      avatar: form.value.avatar,
      tags: JSON.stringify(form.value.tags)
    })
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

async function savePassword() {
  if (form.value.newPassword !== form.value.confirmPassword) {
    ElMessage.warning('两次密码输入不一致')
    return
  }
  if (form.value.newPassword.length < 6) {
    ElMessage.warning('密码长度不能少于6位')
    return
  }
  try {
    await userApi.updatePassword(form.value.newPassword)
    ElMessage.success('密码修改成功')
    form.value.newPassword = ''
    form.value.confirmPassword = ''
  } catch (error) {
    ElMessage.error('修改失败')
  }
}
</script>

<style scoped>
* { margin: 0; padding: 0; box-sizing: border-box; }
.settings-page { min-height: 100vh; background: linear-gradient(135deg, #0a0a0f 0%, #1a1a2e 50%, #16213e 100%); position: relative; }
.bg-gradient-orbs { position: fixed; top: 0; left: 0; width: 100%; height: 100%; pointer-events: none; overflow: hidden; z-index: 0; }
.orb { position: absolute; border-radius: 50%; filter: blur(80px); opacity: 0.3; animation: float 20s ease-in-out infinite; }
.orb-1 { width: 600px; height: 600px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); top: -200px; right: -200px; }
.orb-2 { width: 500px; height: 500px; background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); bottom: -150px; left: -150px; animation-delay: -5s; }
.orb-3 { width: 400px; height: 400px; background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); top: 50%; left: 50%; transform: translate(-50%, -50%); animation-delay: -10s; }
@keyframes float { 0%, 100% { transform: translate(0, 0) scale(1); } 25% { transform: translate(50px, -50px) scale(1.1); } 50% { transform: translate(-30px, 30px) scale(0.95); } 75% { transform: translate(-50px, -30px) scale(1.05); } }

.glass-header { position: sticky; top: 0; z-index: 100; background: rgba(10, 10, 15, 0.8); backdrop-filter: blur(20px); border-bottom: 1px solid rgba(255, 255, 255, 0.1); }
.header-content { max-width: 900px; margin: 0 auto; padding: 16px 24px; display: flex; align-items: center; justify-content: space-between; }
.back-button { display: flex; align-items: center; gap: 8px; background: rgba(255, 255, 255, 0.1); border: 1px solid rgba(255, 255, 255, 0.1); color: white; padding: 10px 20px; border-radius: 12px; cursor: pointer; transition: all 0.3s ease; font-size: 14px; }
.back-button:hover { background: rgba(255, 255, 255, 0.2); transform: translateX(-4px); }
.header-title { font-size: 18px; font-weight: 600; color: white; }
.header-spacer { width: 100px; }

.main-content { position: relative; z-index: 2; max-width: 900px; margin: 0 auto; padding: 32px 24px; }
.glass-card { background: rgba(255, 255, 255, 0.05); backdrop-filter: blur(20px); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 24px; }

.settings-container { display: grid; grid-template-columns: 220px 1fr; gap: 24px; }

.settings-nav { padding: 16px; display: flex; flex-direction: column; gap: 8px; height: fit-content; }
.nav-item { display: flex; align-items: center; gap: 12px; padding: 14px 16px; background: none; border: none; border-radius: 12px; color: rgba(255, 255, 255, 0.6); font-size: 14px; cursor: pointer; transition: all 0.3s ease; text-align: left; }
.nav-item:hover { background: rgba(255, 255, 255, 0.05); color: rgba(255, 255, 255, 0.9); }
.nav-item.active { background: rgba(102, 126, 234, 0.15); color: #667eea; }

.settings-content { padding: 32px; }
.section-title { font-size: 20px; font-weight: 700; color: white; margin-bottom: 28px; }

.avatar-upload { display: flex; align-items: center; gap: 24px; margin-bottom: 28px; }
.avatar-preview { width: 96px; height: 96px; border-radius: 50%; object-fit: cover; border: 3px solid rgba(255, 255, 255, 0.1); }
.upload-btn { padding: 10px 20px; background: rgba(255, 255, 255, 0.05); border: 1px solid rgba(255, 255, 255, 0.2); border-radius: 10px; color: rgba(255, 255, 255, 0.8); font-size: 14px; cursor: pointer; transition: all 0.3s ease; }
.upload-btn:hover { background: rgba(255, 255, 255, 0.1); }

.form-group { margin-bottom: 20px; }
.form-group label { display: block; font-size: 14px; font-weight: 500; color: rgba(255, 255, 255, 0.8); margin-bottom: 10px; }
.form-group input, .form-group textarea { width: 100%; padding: 14px 16px; background: rgba(255, 255, 255, 0.05); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 12px; color: white; font-size: 14px; outline: none; transition: all 0.3s ease; font-family: inherit; }
.form-group input:focus, .form-group textarea:focus { border-color: #667eea; background: rgba(102, 126, 234, 0.1); }
.form-group input::placeholder, .form-group textarea::placeholder { color: rgba(255, 255, 255, 0.4); }
.form-group textarea { resize: none; }

.tags-input { display: flex; flex-wrap: wrap; gap: 8px; padding: 12px; background: rgba(255, 255, 255, 0.05); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 12px; }
.tag { display: flex; align-items: center; gap: 6px; padding: 8px 12px; background: rgba(102, 126, 234, 0.2); border: 1px solid rgba(102, 126, 234, 0.4); border-radius: 20px; color: #667eea; font-size: 13px; }
.tag button { background: none; border: none; color: inherit; cursor: pointer; padding: 0; display: flex; }
.tags-input input { flex: 1; min-width: 100px; background: none; border: none; padding: 0; }
.tags-input input:focus { outline: none; }

.save-btn { width: 100%; padding: 14px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border: none; border-radius: 12px; color: white; font-size: 15px; font-weight: 600; cursor: pointer; transition: all 0.3s ease; margin-top: 8px; }
.save-btn:hover { transform: scale(1.02); box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4); }

.toggle-group { display: flex; flex-direction: column; gap: 16px; }
.toggle-item { display: flex; justify-content: space-between; align-items: center; padding: 16px 20px; background: rgba(255, 255, 255, 0.03); border-radius: 16px; }
.toggle-info { display: flex; flex-direction: column; gap: 4px; }
.toggle-label { font-size: 15px; font-weight: 500; color: white; }
.toggle-desc { font-size: 13px; color: rgba(255, 255, 255, 0.5); }
.toggle-btn { width: 52px; height: 28px; background: rgba(255, 255, 255, 0.1); border: none; border-radius: 14px; cursor: pointer; position: relative; transition: all 0.3s ease; }
.toggle-btn.active { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.toggle-ball { position: absolute; top: 3px; left: 3px; width: 22px; height: 22px; background: white; border-radius: 50%; transition: all 0.3s ease; }
.toggle-btn.active .toggle-ball { left: 27px; }

.about-info { text-align: center; padding: 32px 0; }
.app-logo h3 { font-size: 24px; font-weight: 700; color: white; margin: 16px 0 8px; }
.app-logo p { font-size: 14px; color: rgba(255, 255, 255, 0.5); }
.version-info { display: flex; justify-content: center; gap: 12px; margin-top: 24px; padding: 16px; background: rgba(255, 255, 255, 0.03); border-radius: 12px; }
.version-label { color: rgba(255, 255, 255, 0.5); }
.version-value { color: #667eea; font-weight: 600; }
.about-links { display: flex; justify-content: center; gap: 24px; margin-top: 32px; }
.about-link { color: rgba(255, 255, 255, 0.5); font-size: 14px; text-decoration: none; transition: color 0.3s ease; }
.about-link:hover { color: #667eea; }

@media (max-width: 768px) {
  .settings-container { grid-template-columns: 1fr; }
  .settings-nav { flex-direction: row; overflow-x: auto; padding: 12px; }
  .nav-item { white-space: nowrap; }
}
</style>
