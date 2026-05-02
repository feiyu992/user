/**
 * 统一状态管理工具
 * - 用户信息存取
 * - Token 管理
 * - 权限检查
 */
import request from './request'

const STORAGE_KEYS = {
  TOKEN: 'token',
  USER_INFO: 'userInfo'
}

/** 保存登录信息 */
export function saveAuth(token, userInfo) {
  localStorage.setItem(STORAGE_KEYS.TOKEN, token)
  localStorage.setItem(STORAGE_KEYS.USER_INFO, JSON.stringify(userInfo))
}

/** 获取 Token */
export function getToken() {
  return localStorage.getItem(STORAGE_KEYS.TOKEN)
}

/** 获取用户信息 */
export function getUserInfo() {
  try {
    const info = localStorage.getItem(STORAGE_KEYS.USER_INFO)
    return info ? JSON.parse(info) : null
  } catch {
    return null
  }
}

/** 检查是否已登录 */
export function isAuthenticated() {
  return !!getToken()
}

/** 检查是否为管理员 */
export function isAdmin() {
  const userInfo = getUserInfo()
  return userInfo && userInfo.role === 'ADMIN'
}

/** 清除登录信息 */
export function clearAuth() {
  localStorage.removeItem(STORAGE_KEYS.TOKEN)
  localStorage.removeItem(STORAGE_KEYS.USER_INFO)
}

/** 退出登录（调用 API 并清除本地数据） */
export async function logout() {
  try {
    await request.post('/auth/logout')
  } catch {
    // 忽略 API 错误
  } finally {
    clearAuth()
  }
}

/** 获取用户 ID（兼容 id 和 userId 字段） */
export function getUserId() {
  const userInfo = getUserInfo()
  return userInfo ? (userInfo.id || userInfo.userId) : null
}

/** 获取用户名 */
export function getUsername() {
  const userInfo = getUserInfo()
  return userInfo ? userInfo.username : ''
}
