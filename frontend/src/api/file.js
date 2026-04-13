import api from './index'

export const fileApi = {
  upload: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    // Do not set Content-Type: browser/axios must add multipart boundary automatically.
    return api.post('/files/upload', formData)
  },
  batchUpload: (files) => {
    const formData = new FormData()
    files.forEach(f => formData.append('files', f))
    return api.post('/files/upload/batch', formData)
  }
}
