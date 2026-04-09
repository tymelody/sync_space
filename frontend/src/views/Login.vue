<template>
  <div class="login-page">
    <div class="bg-gradient-orbs">
      <div class="orb orb-1"></div>
      <div class="orb orb-2"></div>
      <div class="orb orb-3"></div>
    </div>
    <div class="particles" ref="particlesRef"></div>

    <div class="floating-shapes">
      <div class="shape shape-1"></div>
      <div class="shape shape-2"></div>
      <div class="shape shape-3"></div>
    </div>

    <div class="login-container">
      <div class="login-card glass-card">
        <div class="card-header">
          <div class="logo-area">
            <div class="logo-icon">
              <svg width="48" height="48" viewBox="0 0 48 48" fill="none">
                <circle cx="24" cy="24" r="20" stroke="url(#logoGradient)" stroke-width="3"/>
                <circle cx="24" cy="24" r="12" stroke="url(#logoGradient)" stroke-width="2"/>
                <circle cx="24" cy="24" r="4" fill="url(#logoGradient)"/>
                <defs>
                  <linearGradient id="logoGradient" x1="0" y1="0" x2="48" y2="48">
                    <stop offset="0%" stop-color="#ff6b6b"/>
                    <stop offset="100%" stop-color="#ff8e53"/>
                  </linearGradient>
                </defs>
              </svg>
            </div>
            <h1 class="brand-name">同频</h1>
          </div>
          <p class="subtitle">与志同道合的人一起共鸣</p>
        </div>

        <form @submit.prevent="handleLogin" class="login-form">
          <div class="input-group">
            <div class="input-wrapper" :class="{ focused: usernameFocused, error: usernameError }">
              <div class="input-icon">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                  <path d="M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <circle cx="12" cy="7" r="4" stroke="currentColor" stroke-width="2"/>
                </svg>
              </div>
              <input
                type="text"
                v-model="form.username"
                placeholder="请输入用户名"
                @focus="usernameFocused = true"
                @blur="usernameFocused = false"
                class="input-field"
              />
              <div class="input-glow"></div>
            </div>
            <span class="error-text" v-if="usernameError">{{ usernameError }}</span>
          </div>

          <div class="input-group">
            <div class="input-wrapper" :class="{ focused: passwordFocused, error: passwordError }">
              <div class="input-icon">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2" stroke="currentColor" stroke-width="2"/>
                  <path d="M7 11V7C7 4.23858 9.23858 2 12 2C14.7614 2 17 4.23858 17 7V11" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                </svg>
              </div>
              <input
                :type="showPassword ? 'text' : 'password'"
                v-model="form.password"
                placeholder="请输入密码"
                @focus="passwordFocused = true"
                @blur="passwordFocused = false"
                class="input-field"
              />
              <button type="button" class="toggle-password" @click="showPassword = !showPassword">
                <svg v-if="!showPassword" width="20" height="20" viewBox="0 0 24 24" fill="none">
                  <path d="M1 12S5 4 12 4S23 12 23 12S19 20 12 20S1 12 1 12Z" stroke="currentColor" stroke-width="2"/>
                  <circle cx="12" cy="12" r="3" stroke="currentColor" stroke-width="2"/>
                </svg>
                <svg v-else width="20" height="20" viewBox="0 0 24 24" fill="none">
                  <path d="M17.94 17.94C16.23 19.24 14.16 20 12 20C5 20 1 12 1 12C2.24 9.68 4.03 7.68 6.06 6.06M9.9 4.24C10.59 4.08 11.29 4 12 4C19 4 23 12 23 12C22.39 13.13 21.66 14.18 20.83 15.12" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                  <path d="M1 1L23 23" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                </svg>
              </button>
              <div class="input-glow"></div>
            </div>
            <span class="error-text" v-if="passwordError">{{ passwordError }}</span>
          </div>

          <div class="form-options">
            <label class="remember-me">
              <input type="checkbox" v-model="form.remember" />
              <span class="checkmark"></span>
              <span>记住我</span>
            </label>
            <a href="#" class="forgot-link">忘记密码？</a>
          </div>

          <button type="submit" class="login-btn" :class="{ loading: loading }" :disabled="loading">
            <span class="btn-text" v-if="!loading">登录</span>
            <span class="btn-loader" v-else>
              <span class="dot"></span>
              <span class="dot"></span>
              <span class="dot"></span>
            </span>
          </button>
        </form>

        <div class="divider">
          <span class="divider-text">其他登录方式</span>
        </div>

        <div class="social-login">
          <button class="social-btn" title="微信登录">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
              <path d="M8.5 12.5C9.5 14.5 11 15.5 12 15.5M12 2C6.48 2 2 6.48 2 12C2 17.52 6.48 22 12 22C12.83 22 13.5 21.33 13.5 20.5C13.5 20.1 13.35 19.74 13.11 19.47C12.88 19.19 12.78 19.07 12.78 18.85C12.78 17.97 13.45 17.3 14.5 17.3C15.55 17.3 16.22 17.97 16.22 19.02C16.22 19.65 15.97 20.2 15.6 20.59C15.23 20.97 14.65 21.15 14.04 21.15C13.93 21.15 13.83 21.14 13.73 21.13C13.51 21.11 13.3 21.08 13.08 21.03C11.59 20.66 10.66 19.7 10.66 18.55C10.66 17.07 11.84 15.84 13.37 15.84C14.36 15.84 15.11 16.4 15.41 17.03C15.53 17.24 15.52 17.51 15.4 17.72L14.47 19.43C14.43 19.51 14.39 19.59 14.36 19.67C14.17 20.15 13.72 20.84 13.02 20.84C12.82 20.84 12.64 20.8 12.47 20.72C12.3 20.64 12.15 20.53 12 20.39C11.72 20.16 11.5 19.85 11.34 19.5C11.18 19.15 11.08 18.78 11.03 18.4C10.98 18.03 10.99 17.66 11.04 17.3C11.09 16.94 11.18 16.59 11.31 16.27C11.44 15.94 11.61 15.65 11.8 15.39C11.99 15.13 12.21 14.91 12.44 14.74C12.68 14.56 12.93 14.44 13.18 14.37C13.43 14.3 13.68 14.29 13.92 14.32C14.16 14.35 14.39 14.44 14.59 14.56C14.79 14.68 14.95 14.84 15.08 15.02L15.5 14.19C15.63 13.97 15.62 13.69 15.48 13.48C14.99 12.69 14.21 12.5 13.5 12.5C11.57 12.5 9.5 14.16 8.5 16.5C7.5 18.84 8.5 21 10.5 21.5" stroke="#07C160" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </button>
          <button class="social-btn" title="QQ登录">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
              <path d="M12 12C14.21 12 16 10.21 16 8C16 5.79 14.21 4 12 4C9.79 4 8 5.79 8 8C8 10.21 9.79 12 12 12Z" stroke="#12B7F5" stroke-width="2"/>
              <path d="M19.5 16C19.5 16 20 18 20 20C20 20 19 21 18 21C17 21 17 20 17 20C17 20 17.5 20.5 18.5 20.5C19.5 20.5 21 19.5 21 18C21 16.5 19.5 16 19.5 16Z" stroke="#12B7F5" stroke-width="2"/>
              <path d="M4.5 16C4.5 16 4 18 4 20C4 20 5 21 6 21C7 21 7 20 7 20C7 20 6.5 20.5 5.5 20.5C4.5 20.5 3 19.5 3 18C3 16.5 4.5 16 4.5 16Z" stroke="#12B7F5" stroke-width="2"/>
              <path d="M12 12C12 12 12 15 8 15C4 15 2 17 2 19.5C2 20 2.5 20.5 3 20.5H21C21.5 20.5 22 20 22 19.5C22 17 20 15 16 15C12 15 12 12 12 12Z" stroke="#12B7F5" stroke-width="2"/>
            </svg>
          </button>
          <button class="social-btn" title="微博登录">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
              <path d="M16.5 8C18.26 8 20 6.21 20 4C20 1.79 18.26 0 16.5 0C14.74 0 13 1.79 13 4C13 6.21 14.74 8 16.5 8Z" stroke="#E6162D" stroke-width="2"/>
              <path d="M20.5 9.5C21.33 10.86 21.33 13.14 20.5 14.5C19.67 15.86 18.19 16.88 16.5 17.11C14.81 17.34 13.16 16.97 11.83 16C10.5 15.03 9.66 13.5 9.5 11.83C9.34 10.16 9.87 8.5 10.97 7.23C12.07 5.96 13.66 5.18 15.38 5.06C17.1 4.94 18.81 5.5 20.09 6.59" stroke="#E6162D" stroke-width="2" stroke-linecap="round"/>
              <path d="M9 19C9.83 19.83 10.83 20.5 12 20.5" stroke="#E6162D" stroke-width="2" stroke-linecap="round"/>
            </svg>
          </button>
        </div>

        <div class="card-footer">
          <span class="footer-text">还没有账号？</span>
          <router-link to="/register" class="register-link">
            立即注册
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
              <path d="M5 12H19M12 5L19 12L12 19" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </router-link>
        </div>
      </div>

      <div class="feature-showcase">
        <div class="feature-card glass-card">
          <div class="feature-icon">
            <svg width="32" height="32" viewBox="0 0 24 24" fill="none">
              <path d="M17 21V19C17 17.9391 16.5786 16.9217 15.8284 16.1716C15.0783 15.4214 14.0609 15 13 15H5C3.93913 15 2.92172 15.4214 2.17157 16.1716C1.42143 16.9217 1 17.9391 1 19V21" stroke="#ff6b6b" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <circle cx="9" cy="7" r="4" stroke="#ff6b6b" stroke-width="2"/>
              <path d="M23 21V19C22.9993 18.1137 22.7044 17.2528 22.1614 16.5523C21.6184 15.8519 20.8581 15.3516 20 15.13" stroke="#ff6b6b" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M16 3.13C16.8604 3.35031 17.623 3.85071 18.1676 4.55232C18.7122 5.25392 19.0078 6.11683 19.0078 7.005C19.0078 7.89318 18.7122 8.75608 18.1676 9.45769C17.623 10.1593 16.8604 10.6597 16 10.88" stroke="#ff6b6b" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </div>
          <h3>兴趣共鸣</h3>
          <p>找到志同道合的伙伴</p>
        </div>
        <div class="feature-card glass-card">
          <div class="feature-icon">
            <svg width="32" height="32" viewBox="0 0 24 24" fill="none">
              <path d="M14.752 11.168L7.5 4.71601V21.284L14.752 14.832H21.5V4.71601L14.752 11.168Z" stroke="#f093fb" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </div>
          <h3>同步影院</h3>
          <p>与朋友一起观影</p>
        </div>
        <div class="feature-card glass-card">
          <div class="feature-icon">
            <svg width="32" height="32" viewBox="0 0 24 24" fill="none">
              <path d="M4 19.5C4 18.837 4.26339 18.2011 4.73223 17.7322C5.20107 17.2634 5.83696 17 6.5 17H20" stroke="#4facfe" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M6.5 2H20V22H6.5C5.83696 22 5.20107 21.7366 4.73223 21.2678C4.26339 20.7989 4 20.163 4 19.5V4.5C4 3.83696 4.26339 3.20107 4.73223 2.73223C5.20107 2.26339 5.83696 2 6.5 2Z" stroke="#4facfe" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </div>
          <h3>精彩笔记</h3>
          <p>分享你的生活点滴</p>
        </div>
      </div>
    </div>

    <div class="demo-hint glass-card">
      <span class="demo-label">演示账号</span>
      <span class="demo-value">demo / 123456</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

const form = ref({
  username: '',
  password: '',
  remember: false
})

const loading = ref(false)
const showPassword = ref(false)
const usernameFocused = ref(false)
const passwordFocused = ref(false)
const usernameError = ref('')
const passwordError = ref('')
const particlesRef = ref(null)

function createParticles() {
  if (!particlesRef.value) return
  const container = particlesRef.value
  for (let i = 0; i < 20; i++) {
    const particle = document.createElement('div')
    particle.className = 'particle'
    particle.style.left = Math.random() * 100 + '%'
    particle.style.animationDelay = Math.random() * 5 + 's'
    particle.style.animationDuration = (Math.random() * 10 + 10) + 's'
    container.appendChild(particle)
  }
}

async function handleLogin() {
  usernameError.value = ''
  passwordError.value = ''

  if (!form.value.username) {
    usernameError.value = '请输入用户名'
    return
  }
  if (!form.value.password) {
    passwordError.value = '请输入密码'
    return
  }

  loading.value = true
  try {
    await authStore.login(form.value.username, form.value.password)
    ElMessage.success('登录成功，欢迎回来！')
    router.push('/')
  } catch (error) {
    ElMessage.error(error.message || '登录失败，请检查账号密码')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  createParticles()
})
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #0a0a0f 0%, #1a1a2e 50%, #16213e 100%);
  position: relative;
  overflow-x: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
}

.bg-gradient-orbs {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
  z-index: 0;
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.4;
  animation: float 20s ease-in-out infinite;
}

.orb-1 {
  width: 600px;
  height: 600px;
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%);
  top: -200px;
  right: -200px;
  animation-delay: 0s;
}

.orb-2 {
  width: 500px;
  height: 500px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  bottom: -150px;
  left: -150px;
  animation-delay: -5s;
}

.orb-3 {
  width: 400px;
  height: 400px;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: -10s;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  25% { transform: translate(50px, -50px) scale(1.1); }
  50% { transform: translate(-30px, 30px) scale(0.95); }
  75% { transform: translate(-50px, -30px) scale(1.05); }
}

.particles {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;
}

:global(.particle) {
  position: absolute;
  width: 4px;
  height: 4px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 50%;
  animation: particleFall linear infinite;
}

@keyframes particleFall {
  0% { transform: translateY(-100vh) rotate(0deg); opacity: 0; }
  10% { opacity: 1; }
  90% { opacity: 1; }
  100% { transform: translateY(100vh) rotate(720deg); opacity: 0; }
}

.floating-shapes {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;
  overflow: hidden;
}

.shape {
  position: absolute;
  border: 2px solid rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  animation: shapeFloat 15s ease-in-out infinite;
}

.shape-1 {
  width: 100px;
  height: 100px;
  top: 20%;
  left: 10%;
  animation-delay: 0s;
}

.shape-2 {
  width: 150px;
  height: 150px;
  top: 60%;
  right: 15%;
  animation-delay: -3s;
}

.shape-3 {
  width: 80px;
  height: 80px;
  bottom: 20%;
  left: 20%;
  animation-delay: -7s;
}

@keyframes shapeFloat {
  0%, 100% { transform: translate(0, 0) rotate(0deg); }
  25% { transform: translate(20px, -20px) rotate(90deg); }
  50% { transform: translate(-10px, 10px) rotate(180deg); }
  75% { transform: translate(-20px, -10px) rotate(270deg); }
}

.login-container {
  position: relative;
  z-index: 10;
  display: flex;
  gap: 60px;
  align-items: center;
  max-width: 1000px;
}

.glass-card {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 24px;
}

.login-card {
  width: 420px;
  padding: 48px;
}

.card-header {
  text-align: center;
  margin-bottom: 40px;
}

.logo-area {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  margin-bottom: 16px;
}

.logo-icon {
  animation: logoPulse 3s ease-in-out infinite;
}

@keyframes logoPulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

.brand-name {
  font-size: 36px;
  font-weight: 800;
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: 4px;
}

.subtitle {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.6);
  letter-spacing: 2px;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.input-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  padding: 0 16px;
  transition: all 0.3s ease;
}

.input-wrapper.focused {
  border-color: #ff6b6b;
  background: rgba(102, 126, 234, 0.1);
}

.input-wrapper.error {
  border-color: #ff6b6b;
  background: rgba(255, 107, 107, 0.1);
}

.input-icon {
  color: rgba(255, 255, 255, 0.4);
  display: flex;
  align-items: center;
  transition: color 0.3s ease;
}

.input-wrapper.focused .input-icon {
  color: #ff6b6b;
}

.input-field {
  flex: 1;
  background: none;
  border: none;
  padding: 16px 12px;
  color: white;
  font-size: 15px;
  outline: none;
}

.input-field::placeholder {
  color: rgba(255, 255, 255, 0.4);
}

.toggle-password {
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.4);
  cursor: pointer;
  padding: 4px;
  display: flex;
  align-items: center;
  transition: color 0.3s ease;
}

.toggle-password:hover {
  color: white;
}

.input-glow {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 0;
  height: 2px;
  background: linear-gradient(90deg, #ff6b6b, #ff8e53);
  transition: width 0.3s ease;
  border-radius: 2px;
}

.input-wrapper.focused .input-glow {
  width: 100%;
}

.error-text {
  font-size: 12px;
  color: #ff6b6b;
  padding-left: 12px;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.remember-me {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(255, 255, 255, 0.6);
  font-size: 14px;
  cursor: pointer;
}

.remember-me input {
  display: none;
}

.checkmark {
  width: 18px;
  height: 18px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-radius: 4px;
  position: relative;
  transition: all 0.3s ease;
}

.remember-me input:checked + .checkmark {
  background: linear-gradient(135deg, #ff6b6b, #ff8e53);
  border-color: #ff6b6b;
}

.remember-me input:checked + .checkmark::after {
  content: '';
  position: absolute;
  left: 5px;
  top: 2px;
  width: 4px;
  height: 8px;
  border: solid white;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
}

.forgot-link {
  color: #ff6b6b;
  font-size: 14px;
  text-decoration: none;
  transition: color 0.3s ease;
}

.forgot-link:hover {
  color: #ff8e53;
}

.login-btn {
  width: 100%;
  padding: 16px;
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%);
  border: none;
  border-radius: 16px;
  color: white;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.login-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 12px 32px rgba(102, 126, 234, 0.4);
}

.login-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.login-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

.login-btn:hover::before {
  left: 100%;
}

.btn-loader {
  display: flex;
  justify-content: center;
  gap: 4px;
}

.btn-loader .dot {
  width: 8px;
  height: 8px;
  background: white;
  border-radius: 50%;
  animation: dotBounce 1.4s ease-in-out infinite;
}

.btn-loader .dot:nth-child(1) { animation-delay: 0s; }
.btn-loader .dot:nth-child(2) { animation-delay: 0.2s; }
.btn-loader .dot:nth-child(3) { animation-delay: 0.4s; }

@keyframes dotBounce {
  0%, 80%, 100% { transform: scale(0.6); opacity: 0.5; }
  40% { transform: scale(1); opacity: 1; }
}

.divider {
  display: flex;
  align-items: center;
  margin: 32px 0;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: rgba(255, 255, 255, 0.1);
}

.divider-text {
  padding: 0 16px;
  color: rgba(255, 255, 255, 0.4);
  font-size: 13px;
}

.social-login {
  display: flex;
  justify-content: center;
  gap: 16px;
}

.social-btn {
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.3s ease;
}

.social-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  transform: translateY(-4px);
  border-color: rgba(255, 255, 255, 0.2);
}

.card-footer {
  margin-top: 32px;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.footer-text {
  color: rgba(255, 255, 255, 0.6);
  font-size: 14px;
}

.register-link {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #ff6b6b;
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
  transition: all 0.3s ease;
}

.register-link:hover {
  color: #ff8e53;
  gap: 8px;
}

.feature-showcase {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.feature-card {
  padding: 24px;
  width: 260px;
  transition: all 0.3s ease;
  cursor: default;
}

.feature-card:hover {
  transform: translateX(8px);
  background: rgba(255, 255, 255, 0.08);
}

.feature-icon {
  margin-bottom: 16px;
}

.feature-card h3 {
  font-size: 18px;
  font-weight: 700;
  color: white;
  margin-bottom: 8px;
}

.feature-card p {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
}

.demo-hint {
  position: fixed;
  bottom: 32px;
  left: 50%;
  transform: translateX(-50%);
  padding: 12px 24px;
  display: flex;
  align-items: center;
  gap: 12px;
  z-index: 10;
}

.demo-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  text-transform: uppercase;
  letter-spacing: 1px;
}

.demo-value {
  font-size: 14px;
  color: #ff6b6b;
  font-weight: 600;
  font-family: monospace;
}

@media (max-width: 900px) {
  .login-container {
    flex-direction: column;
    gap: 40px;
  }

  .feature-showcase {
    flex-direction: row;
    overflow-x: auto;
    width: 100%;
    padding-bottom: 16px;
  }

  .feature-card {
    min-width: 200px;
  }
}

@media (max-width: 500px) {
  .login-card {
    width: 100%;
    padding: 32px 24px;
  }

  .demo-hint {
    width: calc(100% - 40px);
    justify-content: center;
  }
}

/* Minimal page-level overrides */
.login-page {
  background: transparent !important;
}

.bg-gradient-orbs,
.floating-shapes,
.particles {
  display: none !important;
}

.login-container {
  gap: 28px;
  max-width: 920px;
}

.login-card {
  width: 420px;
  padding: 32px;
}

.card-header {
  margin-bottom: 24px;
}

.logo-icon {
  animation: none !important;
}

.brand-name {
  font-size: 30px;
  letter-spacing: 2px;
}

.subtitle {
  letter-spacing: 0;
}

.login-form {
  gap: 16px;
}

.input-wrapper {
  border-radius: 12px;
}

.input-field {
  padding-top: 14px;
  padding-bottom: 14px;
}

.feature-showcase {
  gap: 14px;
}

.feature-card {
  width: 240px;
  padding: 18px;
}

.feature-card:hover {
  transform: none;
}

.social-btn {
  width: 44px;
  height: 44px;
}

.demo-hint {
  border-radius: 12px !important;
  padding: 10px 16px;
}
</style>
