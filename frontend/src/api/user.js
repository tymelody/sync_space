import api from './index'

export const userApi = {
  getMe: () => api.get('/users/me'),
  getProfile: (id) => api.get(`/users/${id}/profile`),
  updateMe: (data) => api.put('/users/me', data),
  toggleFollow: (id) => api.post(`/users/${id}/follow`),
  getUserNotes: (id, params) => api.get(`/users/${id}/notes`, { params }),
  getMyCollections: (params) => api.get('/users/me/collections', { params })
}
