import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import axios from 'axios'

const api = axios.create({
  baseURL: '/api'
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userId = ref(localStorage.getItem('userId') || null)
  const username = ref(localStorage.getItem('username') || '')
  const avatar = ref(localStorage.getItem('avatar') || '')

  const isLoggedIn = computed(() => !!token.value)

  async function login(username, password) {
    const response = await api.post('/auth/login', { username, password })
    if (response.data.code === 200) {
      const data = response.data.data
      token.value = data.token
      userId.value = data.userId
      username.value = data.username
      avatar.value = data.avatar
      localStorage.setItem('token', data.token)
      localStorage.setItem('userId', data.userId)
      localStorage.setItem('username', data.username)
      localStorage.setItem('avatar', data.avatar)
      return true
    }
    throw new Error(response.data.message)
  }

  async function register(username, password, tags) {
    const response = await api.post('/auth/register', { username, password, tags })
    if (response.data.code === 200) {
      const data = response.data.data
      token.value = data.token
      userId.value = data.userId
      username.value = data.username
      avatar.value = data.avatar
      localStorage.setItem('token', data.token)
      localStorage.setItem('userId', data.userId)
      localStorage.setItem('username', data.username)
      localStorage.setItem('avatar', data.avatar)
      return true
    }
    throw new Error(response.data.message)
  }

  function logout() {
    token.value = ''
    userId.value = null
    username.value = ''
    avatar.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
    localStorage.removeItem('avatar')
  }

  return {
    token,
    userId,
    username,
    avatar,
    isLoggedIn,
    login,
    register,
    logout
  }
})

export default api
