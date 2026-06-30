import axios from 'axios'
import { ElMessage } from 'element-plus'

const http = axios.create({
  baseURL: '/api',
  timeout: 60000
})

// 请求拦截：附带 token
http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截：统一处理
http.interceptors.response.use(
  (resp) => {
    const data = resp.data
    if (data && typeof data === 'object' && 'code' in data) {
      if (data.code !== 0) {
        ElMessage.error(data.message || '请求失败')
        return Promise.reject(new Error(data.message || 'error'))
      }
      return data.data
    }
    return data
  },
  (err) => {
    if (err.response && err.response.status === 401) {
      localStorage.removeItem('token')
      ElMessage.error('登录已过期，请重新登录')
      location.href = '/login'
    } else {
      ElMessage.error(err.message || '网络错误')
    }
    return Promise.reject(err)
  }
)

export default http

// ---- 业务 API 封装 ----
export const auth = {
  login: (username, password) => http.post('/auth/login', { username, password })
}

export const analysis = {
  orders: (days = 30) => http.get('/analysis/orders', { params: { days } }),
  traffic: (days = 30) => http.get('/analysis/traffic', { params: { days } }),
  reviews: () => http.get('/analysis/reviews')
}

export const ai = {
  copy: (body) => http.post('/ai/copy', body),
  marketing: (body) => http.post('/ai/marketing', body),
  sentiment: (text) => http.post('/ai/sentiment', { text }),
  chat: (question, history = []) => http.post('/ai/chat', { question, history }),
  chatHistory: () => http.get('/ai/chat/history'),
  clearChatHistory: () => http.delete('/ai/chat/history')
}

export const shop = {
  info: () => http.get('/shop/info'),
  products: () => http.get('/shop/products'),
  knowledge: () => http.get('/shop/knowledge'),
  addKnowledge: (body) => http.post('/shop/knowledge', body)
}
