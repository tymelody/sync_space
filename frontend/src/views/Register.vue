<template>
  <div class="register-page">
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

    <div class="register-container">
      <div class="register-card glass-card">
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
          <p class="subtitle">开启你的兴趣共鸣之旅</p>
        </div>

        <form @submit.prevent="handleRegister" class="register-form">
          <div class="input-group">
            <label class="input-label">用户名</label>
            <div class="input-wrapper" :class="{ focused: usernameFocused, error: usernameError, success: usernameSuccess }">
              <div class="input-icon">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                  <path d="M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <circle cx="12" cy="7" r="4" stroke="currentColor" stroke-width="2"/>
                </svg>
              </div>
              <input
                type="text"
                v-model="form.username"
                placeholder="3-20个字符"
                @focus="usernameFocused = true"
                @blur="usernameFocused = false"
                class="input-field"
              />
              <div class="input-status" v-if="usernameSuccess">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
                  <path d="M20 6L9 17L4 12" stroke="#4ade80" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
              </div>
              <div class="input-glow"></div>
            </div>
            <span class="error-text" v-if="usernameError">{{ usernameError }}</span>
          </div>

          <div class="input-group">
            <label class="input-label">密码</label>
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
                placeholder="6-50个字符"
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
            <div class="password-strength" v-if="form.password">
              <div class="strength-bar">
                <div class="strength-fill" :class="passwordStrengthClass" :style="{ width: passwordStrengthWidth }"></div>
              </div>
              <span class="strength-text" :class="passwordStrengthClass">{{ passwordStrengthText }}</span>
            </div>
            <span class="error-text" v-if="passwordError">{{ passwordError }}</span>
          </div>

          <div class="input-group">
            <label class="input-label">兴趣标签</label>
            <div class="tags-selector">
              <button
                v-for="tag in availableTags"
                :key="tag.name"
                type="button"
                class="tag-option"
                :class="{ selected: form.tags.includes(tag.name) }"
                @click="toggleTag(tag.name)"
              >
                <span class="tag-icon">{{ tag.icon }}</span>
                <span class="tag-name">{{ tag.name }}</span>
              </button>
            </div>
            <span class="hint-text">选择1-5个你感兴趣的标签</span>
          </div>

          <div class="agreement-section">
            <label class="agreement-checkbox">
              <input type="checkbox" v-model="form.agreed" />
              <span class="checkmark"></span>
              <span>我已阅读并同意<a href="#" class="agreement-link">《用户协议》</a>和<a href="#" class="agreement-link">《隐私政策》</a></span>
            </label>
          </div>

          <button type="submit" class="register-btn" :class="{ loading: loading }" :disabled="loading || !form.agreed">
            <span class="btn-text" v-if="!loading">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                <path d="M12 5V19M12 5L5 12M12 5L19 12" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
              注册
            </span>
            <span class="btn-loader" v-else>
              <span class="dot"></span>
              <span class="dot"></span>
              <span class="dot"></span>
            </span>
          </button>
        </form>

        <div class="card-footer">
          <span class="footer-text">已有账号？</span>
          <router-link to="/login" class="login-link">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none">
              <path d="M19 12H5M12 19L5 12L12 5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            立即登录
          </router-link>
        </div>
      </div>

      <div class="features-panel">
        <div class="features-header">
          <h2>加入同频</h2>
          <p>发现精彩，与志同道合的人一起</p>
        </div>
        <div class="feature-list">
          <div class="feature-item">
            <div class="feature-number">01</div>
            <div class="feature-content">
              <h3>发现兴趣</h3>
              <p>浏览海量笔记，找到你感兴趣的领域</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-number">02</div>
            <div class="feature-content">
              <h3>结交朋友</h3>
              <p>关注志同道合的伙伴，一起交流分享</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-number">03</div>
            <div class="feature-content">
              <h3>同步观影</h3>
              <p>创建或加入房间，与朋友一起实时观影</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-number">04</div>
            <div class="feature-content">
              <h3>分享生活</h3>
              <p>发布笔记，记录并分享你的精彩瞬间</p>
            </div>
          </div>
        </div>

        <div class="stats-grid">
          <div class="stat-item">
            <span class="stat-value">10K+</span>
            <span class="stat-label">活跃用户</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">50K+</span>
            <span class="stat-label">精彩笔记</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">100+</span>
            <span class="stat-label">兴趣话题</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()

const form = ref({
  username: '',
  password: '',
  tags: [],
  agreed: false
})

const loading = ref(false)
const showPassword = ref(false)
const usernameFocused = ref(false)
const passwordFocused = ref(false)
const usernameError = ref('')
const usernameSuccess = ref(false)
const passwordError = ref('')
const particlesRef = ref(null)

const availableTags = [
  { name: '电影', icon: '🎬' },
  { name: '音乐', icon: '🎵' },
  { name: '学习', icon: '📚' },
  { name: '摄影', icon: '📷' },
  { name: '游戏', icon: '🎮' },
  { name: '美食', icon: '🍜' },
  { name: '旅行', icon: '✈️' },
  { name: '科技', icon: '💻' },
  { name: '运动', icon: '🏃' },
  { name: '阅读', icon: '📖' }
]

const passwordStrength = computed(() => {
  const pwd = form.value.password
  if (!pwd) return 0
  let strength = 0
  if (pwd.length >= 6) strength++
  if (pwd.length >= 10) strength++
  if (/[A-Z]/.test(pwd) && /[a-z]/.test(pwd)) strength++
  if (/[0-9]/.test(pwd)) strength++
  if (/[^A-Za-z0-9]/.test(pwd)) strength++
  return Math.min(strength, 4)
})

const passwordStrengthClass = computed(() => {
  const s = passwordStrength.value
  if (s <= 1) return 'weak'
  if (s <= 2) return 'fair'
  if (s <= 3) return 'good'
  return 'strong'
})

const passwordStrengthWidth = computed(() => {
  return (passwordStrength.value / 4) * 100 + '%'
})

const passwordStrengthText = computed(() => {
  const s = passwordStrength.value
  if (s <= 1) return '较弱'
  if (s <= 2) return '一般'
  if (s <= 3) return '良好'
  return '很强'
})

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

function toggleTag(tagName) {
  const index = form.value.tags.indexOf(tagName)
  if (index === -1) {
    if (form.value.tags.length < 5) {
      form.value.tags.push(tagName)
    } else {
      ElMessage.warning('最多只能选择5个标签')
    }
  } else {
    form.value.tags.splice(index, 1)
  }
}

async function handleRegister() {
  usernameError.value = ''
  passwordError.value = ''

  if (!form.value.username || form.value.username.length < 3 || form.value.username.length > 20) {
    usernameError.value = '用户名长度需在3-20个字符之间'
    return
  }

  if (!form.value.password || form.value.password.length < 6 || form.value.password.length > 50) {
    passwordError.value = '密码长度需在6-50个字符之间'
    return
  }

  if (form.value.tags.length === 0) {
    ElMessage.warning('请至少选择一个兴趣标签')
    return
  }

  if (!form.value.agreed) {
    ElMessage.warning('请阅读并同意用户协议和隐私政策')
    return
  }

  loading.value = true
  try {
    const tags = JSON.stringify(form.value.tags)
    await authStore.register(form.value.username, form.value.password, tags)
    ElMessage.success('注册成功，欢迎加入同频！')
    router.push('/')
  } catch (error) {
    ElMessage.error(error.message || '注册失败，请重试')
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

.register-page {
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
  left: -200px;
  animation-delay: 0s;
}

.orb-2 {
  width: 500px;
  height: 500px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  bottom: -150px;
  right: -150px;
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
  right: 10%;
  animation-delay: 0s;
}

.shape-2 {
  width: 150px;
  height: 150px;
  bottom: 60%;
  left: 15%;
  animation-delay: -3s;
}

.shape-3 {
  width: 80px;
  height: 80px;
  top: 20%;
  left: 20%;
  animation-delay: -7s;
}

@keyframes shapeFloat {
  0%, 100% { transform: translate(0, 0) rotate(0deg); }
  25% { transform: translate(20px, -20px) rotate(90deg); }
  50% { transform: translate(-10px, 10px) rotate(180deg); }
  75% { transform: translate(-20px, -10px) rotate(270deg); }
}

.register-container {
  position: relative;
  z-index: 10;
  display: flex;
  gap: 60px;
  align-items: flex-start;
  max-width: 1100px;
}

.glass-card {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 24px;
}

.register-card {
  width: 480px;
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

.register-form {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.input-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.input-label {
  font-size: 14px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.8);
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

.input-wrapper.success {
  border-color: #4ade80;
  background: rgba(74, 222, 128, 0.1);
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

.input-status {
  display: flex;
  align-items: center;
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

.password-strength {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 12px;
}

.strength-bar {
  flex: 1;
  height: 4px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 2px;
  overflow: hidden;
}

.strength-fill {
  height: 100%;
  transition: all 0.3s ease;
  border-radius: 2px;
}

.strength-fill.weak { background: #ff6b6b; }
.strength-fill.fair { background: #ffd93d; }
.strength-fill.good { background: #4facfe; }
.strength-fill.strong { background: #4ade80; }

.strength-text {
  font-size: 12px;
  font-weight: 500;
}

.strength-text.weak { color: #ff6b6b; }
.strength-text.fair { color: #ffd93d; }
.strength-text.good { color: #4facfe; }
.strength-text.strong { color: #4ade80; }

.tags-selector {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.tag-option {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.tag-option:hover {
  background: rgba(255, 255, 255, 0.1);
  border-color: rgba(255, 255, 255, 0.2);
}

.tag-option.selected {
  background: rgba(102, 126, 234, 0.2);
  border-color: #ff6b6b;
  color: white;
}

.tag-icon {
  font-size: 16px;
}

.hint-text {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
  padding-left: 4px;
}

.agreement-section {
  margin-top: 8px;
}

.agreement-checkbox {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  cursor: pointer;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
}

.agreement-checkbox input {
  display: none;
}

.checkmark {
  width: 18px;
  height: 18px;
  min-width: 18px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-radius: 4px;
  position: relative;
  transition: all 0.3s ease;
  margin-top: 2px;
}

.agreement-checkbox input:checked + .checkmark {
  background: linear-gradient(135deg, #ff6b6b, #ff8e53);
  border-color: #ff6b6b;
}

.agreement-checkbox input:checked + .checkmark::after {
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

.agreement-link {
  color: #ff6b6b;
  text-decoration: none;
  transition: color 0.3s ease;
}

.agreement-link:hover {
  color: #ff8e53;
}

.register-btn {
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
  margin-top: 8px;
}

.register-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 12px 32px rgba(102, 126, 234, 0.4);
}

.register-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.register-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

.register-btn:hover::before {
  left: 100%;
}

.btn-text {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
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

.login-link {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #ff6b6b;
  font-size: 14px;
  font-weight: 600;
  text-decoration: none;
  transition: all 0.3s ease;
}

.login-link:hover {
  color: #ff8e53;
  gap: 8px;
}

.features-panel {
  flex: 1;
  max-width: 400px;
  padding: 40px;
}

.features-header {
  margin-bottom: 48px;
}

.features-header h2 {
  font-size: 36px;
  font-weight: 800;
  color: white;
  margin-bottom: 12px;
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.features-header p {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.6);
}

.feature-list {
  display: flex;
  flex-direction: column;
  gap: 32px;
  margin-bottom: 48px;
}

.feature-item {
  display: flex;
  gap: 24px;
  align-items: flex-start;
}

.feature-number {
  font-size: 32px;
  font-weight: 800;
  color: rgba(102, 126, 234, 0.5);
  min-width: 48px;
}

.feature-content h3 {
  font-size: 18px;
  font-weight: 700;
  color: white;
  margin-bottom: 8px;
}

.feature-content p {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
  line-height: 1.6;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.stat-item {
  text-align: center;
  padding: 24px 16px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.05);
  transition: all 0.3s ease;
}

.stat-item:hover {
  background: rgba(255, 255, 255, 0.06);
  transform: translateY(-4px);
}

.stat-value {
  display: block;
  font-size: 28px;
  font-weight: 800;
  background: linear-gradient(135deg, #ff6b6b 0%, #ff8e53 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
}

@media (max-width: 1000px) {
  .register-container {
    flex-direction: column;
    align-items: center;
    gap: 40px;
  }

  .features-panel {
    max-width: 100%;
    width: 100%;
  }

  .stats-grid {
    max-width: 400px;
    margin: 0 auto;
  }
}

@media (max-width: 550px) {
  .register-card {
    width: 100%;
    padding: 32px 24px;
  }

  .features-panel {
    padding: 24px;
  }

  .feature-list {
    gap: 24px;
  }

  .feature-number {
    font-size: 24px;
    min-width: 36px;
  }

  .stats-grid {
    grid-template-columns: 1fr;
    max-width: 200px;
  }
}

/* Minimal page-level overrides */
.register-page {
  background: transparent !important;
}

.bg-gradient-orbs,
.floating-shapes,
.particles {
  display: none !important;
}

.register-container {
  gap: 28px;
  max-width: 980px;
}

.register-card {
  width: 460px;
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

.register-form {
  gap: 16px;
}

.input-wrapper,
.tag-option,
.register-btn {
  border-radius: 12px;
}

.input-field {
  padding-top: 14px;
  padding-bottom: 14px;
}

.features-panel {
  max-width: 360px;
  padding: 24px;
}

.features-header {
  margin-bottom: 24px;
}

.features-header h2 {
  font-size: 28px;
}

.feature-list {
  gap: 18px;
  margin-bottom: 24px;
}

.feature-number {
  font-size: 24px;
  min-width: 36px;
}

.feature-content h3 {
  font-size: 16px;
}

.stats-grid {
  gap: 12px;
}

.stat-item {
  padding: 14px 10px;
  border-radius: 12px;
}

.stat-item:hover {
  transform: none;
}

.stat-value {
  font-size: 22px;
}
</style>
