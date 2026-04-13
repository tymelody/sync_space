import api from './index'

export const noteApi = {
  getFeed: (params) => api.get('/notes/feed', { params }),
  getDetail: (id) => api.get(`/notes/${id}`),
  create: (data) => api.post('/notes', data),
  delete: (id) => api.delete(`/notes/${id}`),
  toggleLike: (id) => api.post(`/notes/${id}/like`),
  toggleCollect: (id) => api.post(`/notes/${id}/collect`),
  getComments: (id) => api.get(`/notes/${id}/comments`),
  addComment: (id, data) => api.post(`/notes/${id}/comments`, data)
}
