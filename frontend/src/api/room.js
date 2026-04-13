import api from './index'

export const roomApi = {
  list: (params) => api.get('/rooms', { params }),
  getDetail: (id) => api.get(`/rooms/${id}`),
  getByCode: (code) => api.get(`/rooms/code/${code}`),
  create: (data) => api.post('/rooms', data),
  join: (id, password) => api.post(`/rooms/${id}/join`, null, { params: { password } }),
  leave: (id) => api.post(`/rooms/${id}/leave`),
  close: (id) => api.post(`/rooms/${id}/close`)
}
