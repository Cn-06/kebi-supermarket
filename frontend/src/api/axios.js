import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const instance = axios.create({
  baseURL: '/',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  },
  withCredentials: true
})

instance.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    ElMessage.error('请求配置错误')
    return Promise.reject(error)
  }
)

instance.interceptors.response.use(
  response => {
    const data = response.data
    
    if (data.code === 200) {
      return data
    } else if (data.code === 401) {
      console.warn('401错误:', data)
      ElMessage.warning('登录验证失败，请检查登录状态')
      return Promise.reject(new Error('登录已过期'))
    } else {
      ElMessage.error(data.message || '操作失败')
      return Promise.reject(new Error(data.message || '操作失败'))
    }
  },
  error => {
    if (error.response) {
      const status = error.response.status
      console.error('请求错误:', status, error.response.config?.url, error.response.data)
      
      const url = error.response.config?.url || ''
      const isPublicApi = url.includes('/promotions') || url.includes('/products') || url.includes('/categories')
      
      if (status === 401 && !isPublicApi) {
        ElMessage.warning('登录验证失败，请检查登录状态')
      } else if (status === 403) {
        ElMessage.error('没有权限进行此操作')
      } else if (status === 404) {
        ElMessage.error('请求的资源不存在')
      } else if (status === 500) {
        ElMessage.error('服务器内部错误')
      } else if (status !== 401 || !isPublicApi) {
        ElMessage.error(`请求失败，状态码：${status}`)
      }
    } else if (error.request) {
      ElMessage.error('请求超时，请稍后重试')
    } else {
      ElMessage.error('请求配置错误')
    }
    return Promise.reject(error)
  }
)

export default instance
