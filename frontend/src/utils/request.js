// src/utils/request.js
import axios from 'axios'

// 生产环境（服务器上）用服务器公网IP，开发环境用本地地址
const service = axios.create({
  // 关键：这里要改成你的服务器地址，打包后生效
  baseURL: import.meta.env.PROD 
    ? 'http://121.196.155.119/api'  // 你的服务器公网IP
    : '/api',  // 开发环境用代理，和你vite.config.js里的一致
  timeout: 10000
})

// 请求拦截器（保持你原来的逻辑不变）
service.interceptors.request.use(
  config => {
    // 比如你之前的token配置可以直接复制过来
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器（保持你原来的逻辑不变）
service.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    console.error('请求错误：', error)
    return Promise.reject(error)
  }
)

export default service