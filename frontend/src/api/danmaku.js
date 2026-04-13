import api from './index'

export const danmakuApi = {
  listByRoom: (roomId, params) => api.get(`/danmaku/room/${roomId}`, { params })
}
