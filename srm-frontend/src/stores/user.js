import { defineStore } from 'pinia'
import { login, getUserInfo as fetchUserInfo, logout } from '@/api/auth'
import { getToken, setToken, removeToken, getUserInfo, setUserInfo, removeUserInfo, clearAll } from '@/utils/auth'
import router from '@/router'

export const useUserStore = defineStore('user', {
  state: () => {
    const userInfo = getUserInfo()
    return {
      token: getToken() || '',
      userInfo: userInfo,
      permissions: userInfo?.permissions || [],
      roles: userInfo?.roles || []
    }
  },

  actions: {
    // 登录
    async login(loginForm) {
      try {
        const res = await login(loginForm)
        this.token = res.data.token
        setToken(res.data.token)
        // 登录后立即获取最新用户信息，避免使用 localStorage 中的过期数据
        await this.getUserInfo()
        return res
      } catch (error) {
        return Promise.reject(error)
      }
    },

    // 获取用户信息
    async getUserInfo() {
      try {
        const res = await fetchUserInfo()
        this.userInfo = res.data
        this.permissions = res.data.permissions || []
        this.roles = res.data.roles || []
        setUserInfo(res.data)
        return res
      } catch (error) {
        return Promise.reject(error)
      }
    },

    // 登出
    async logout() {
      try {
        await logout()
      } finally {
        this.resetState()
        router.push('/login')
      }
    },

    // 重置状态
    resetState() {
      this.token = ''
      this.userInfo = null
      this.permissions = []
      this.roles = []
      clearAll()
    },

    // 判断是否有权限
    hasPermission(permission) {
      return this.permissions.includes(permission)
    },

    // 判断是否有角色
    hasRole(role) {
      return this.roles.includes(role)
    }
  }
})
