const TokenKey = 'SRM-Token'
const UserInfoKey = 'SRM-User'

// Token相关
export function getToken() {
  return localStorage.getItem(TokenKey)
}

export function setToken(token: string) {
  return localStorage.setItem(TokenKey, token)
}

export function removeToken() {
  return localStorage.removeItem(TokenKey)
}

// 用户信息相关
export function getUserInfo() {
  const info = localStorage.getItem(UserInfoKey)
  return info ? JSON.parse(info) : null
}

export function setUserInfo(info: unknown) {
  return localStorage.setItem(UserInfoKey, JSON.stringify(info))
}

export function removeUserInfo() {
  return localStorage.removeItem(UserInfoKey)
}

// 清除所有缓存
export function clearAll() {
  removeToken()
  removeUserInfo()
}
