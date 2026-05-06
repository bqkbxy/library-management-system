import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'
import { getToken, logout } from '../utils/auth'

const request = axios.create({
  baseURL: '/api',
  timeout: 12000
})

request.interceptors.request.use(config => {
  const token = getToken()
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res?.success === false) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res.data
  },
  error => {
    if ([401, 403].includes(error.response?.status)) {
      logout()
      router.replace('/login')
      ElMessage.error('登录已失效，请重新登录')
    } else {
      ElMessage.error(error.response?.data?.message || error.message || '网络异常')
    }
    return Promise.reject(error)
  }
)

export const authApi = {
  login: data => request.post('/auth/login', data),
  register: data => request.post('/auth/register', data)
}

export const profileApi = {
  me: () => request.get('/me'),
  update: data => request.put('/me/profile', data),
  password: data => request.put('/me/password', data)
}

export const adminApi = {
  stats: () => request.get('/admin/stats'),
  readers: keyword => request.get('/admin/readers', { params: { keyword } }),
  createReader: data => request.post('/admin/readers', data),
  updateReader: (id, data) => request.put(`/admin/readers/${id}`, data),
  deleteReader: id => request.delete(`/admin/readers/${id}`),
  books: keyword => request.get('/admin/books', { params: { keyword } }),
  createBook: data => request.post('/admin/books', data),
  updateBook: (id, data) => request.put(`/admin/books/${id}`, data),
  deleteBook: id => request.delete(`/admin/books/${id}`),
  borrows: () => request.get('/admin/borrows'),
  createBorrow: (readerId, bookId) => request.post('/admin/borrows', null, { params: { readerId, bookId } }),
  returnBook: id => request.put(`/admin/borrows/${id}/return`)
}

export const readerApi = {
  books: keyword => request.get('/reader/books', { params: { keyword } }),
  borrowed: () => request.get('/reader/borrowed'),
  borrow: bookId => request.post(`/reader/borrow/${bookId}`),
  returnBook: recordId => request.put(`/reader/return/${recordId}`)
}
