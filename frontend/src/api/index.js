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

export const noteApi = {
  getFeed(page = 1, size = 20, tag = null) {
    const params = { page, size }
    if (tag) params.tag = tag
    return api.get('/notes/feed', { params })
  },

  getNoteById(id) {
    return api.get(`/notes/${id}`)
  },

  createNote(data) {
    return api.post('/notes', data)
  },

  getUserNotes(userId, page = 1, size = 20) {
    return api.get(`/notes/user/${userId}`, { params: { page, size } })
  },

  getUserCollections(userId, page = 1, size = 20) {
    return api.get(`/notes/collections/${userId}`, { params: { page, size } })
  },

  likeNote(noteId) {
    return api.post(`/notes/${noteId}/like`)
  },

  collectNote(noteId) {
    return api.post(`/notes/${noteId}/collect`)
  },

  getComments(noteId) {
    return api.get(`/notes/${noteId}/comments`)
  },

  addComment(noteId, content, parentId = null) {
    return api.post(`/notes/${noteId}/comments`, { content, parentId })
  }
}

export const roomApi = {
  getRoomList(page = 1, size = 12, status = 1) {
    return api.get('/rooms', { params: { page, size, status } })
  },

  getRoomById(id) {
    return api.get(`/rooms/${id}`)
  },

  getRoomByCode(code) {
    return api.get(`/rooms/code/${code}`)
  },

  createRoom(data) {
    return api.post('/rooms', data)
  },

  joinRoom(roomId, password = null) {
    return api.post(`/rooms/${roomId}/join`, { password })
  },

  leaveRoom(roomId) {
    return api.post(`/rooms/${roomId}/leave`)
  },

  getRoomState(roomId) {
    return api.get(`/rooms/${roomId}/state`)
  },

  closeRoom(roomId) {
    return api.post(`/rooms/${roomId}/close`)
  },

  getUserRooms(userId, page = 1, size = 10) {
    return api.get(`/rooms/user/${userId}`, { params: { page, size } })
  }
}

export const danmakuApi = {
  sendDanmaku(roomId, content, color = '#FFFFFF', position = 0) {
    return api.post(`/danmaku/${roomId}`, { content, color, position })
  },

  getRecentDanmaku(roomId, limit = 100) {
    return api.get(`/danmaku/${roomId}`, { params: { limit } })
  }
}

export const userApi = {
  getUser(userId) {
    return api.get(`/users/${userId}`)
  },

  follow(userId) {
    return api.post(`/users/${userId}/follow`)
  },

  getFollowers(userId) {
    return api.get(`/users/${userId}/followers`)
  },

  getFollowing(userId) {
    return api.get(`/users/${userId}/following`)
  },

  getFollowerCount(userId) {
    return api.get(`/users/${userId}/followers/count`)
  },

  getFollowingCount(userId) {
    return api.get(`/users/${userId}/following/count`)
  },

  isFollowing(userId) {
    return api.get(`/users/${userId}/isfollowing`)
  }
}

export const searchApi = {
  searchNotes(keyword, page = 1, size = 20) {
    return api.get('/search/notes', { params: { keyword, page, size } })
  },

  searchUsers(keyword) {
    return api.get('/search/users', { params: { keyword } })
  },

  searchByTag(tag, page = 1, size = 20) {
    return api.get('/search/tags', { params: { tag, page, size } })
  }
}

export const notificationApi = {
  getNotifications(page = 1, size = 20) {
    return api.get('/notifications', { params: { page, size } })
  },

  getUnreadCount() {
    return api.get('/notifications/unread-count')
  },

  markAsRead(id) {
    return api.post(`/notifications/${id}/read`)
  },

  markAllAsRead() {
    return api.post('/notifications/read-all')
  }
}
