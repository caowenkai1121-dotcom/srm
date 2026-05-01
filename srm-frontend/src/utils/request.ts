import axios, { type InternalAxiosRequestConfig } from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getToken, clearAll } from '@/utils/auth'
import router from '@/router'

// 扩展 axios 配置，添加 silent 属性
declare module 'axios' {
  interface InternalAxiosRequestConfig {
    silent?: boolean
  }
}

// 创建axios实例
const service = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    const token = getToken()
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  error => {
    console.error('请求错误：', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data

    // 如果是文件下载
    if (response.config.responseType === 'blob') {
      return response
    }

    // 业务状态码判断
    if (res.code !== 200) {
      // 静默模式不显示错误提示
      if (!response.config.silent) {
        ElMessage({
          message: res.message || '请求失败',
          type: 'error',
          duration: 3000
        })
      }

      // 401: Token过期或被强制下线
      if (res.code === 401) {
        ElMessageBox.confirm(res.message || '登录状态已过期，请重新登录', '系统提示', {
          confirmButtonText: '重新登录',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          clearAll()
          router.push('/login')
        }).catch(() => {
          clearAll()
          router.push('/login')
        })
      }

      return Promise.reject(new Error(res.message || '请求失败'))
    }

    return res
  },
  error => {
    console.error('响应错误：', error)

    // 静默模式不显示错误提示
    if (!error.config?.silent) {
      let message = '请求失败'
      if (error.response) {
        switch (error.response.status) {
          case 400:
            message = '请求参数错误'
            break
          case 401:
            message = '未授权，请重新登录'
            clearAll()
            router.push('/login')
            break
          case 403:
            message = '拒绝访问'
            break
          case 404:
            message = '请求资源不存在'
            break
          case 500:
            message = '服务器内部错误'
            break
          default:
            message = error.response.data?.message || '请求失败'
        }
      } else if (error.message.includes('timeout')) {
        message = '请求超时'
      } else if (error.message.includes('Network')) {
        message = '网络错误'
      }
      ElMessage({
        message,
        type: 'error',
        duration: 3000
      })
    }
    return Promise.reject(error)
  }
)

export default service
