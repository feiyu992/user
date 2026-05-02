/**
 * 用户模块 API
 */
import request from '../utils/request'

// ==================== 认证 ====================

/** 登录 */
export const login = (data) => request.post('/auth/login', data)

/** 注册 */
export const register = (data) => request.post('/auth/register', data)

/** 退出登录 */
export const logout = () => request.post('/auth/logout')

/** 获取当前用户信息 */
export const getUserInfo = () => request.get('/auth/info')

// ==================== 用户管理 ====================

/** 获取用户列表（支持关键字搜索和分页） */
export const getUserList = (params) => request.get('/users', { params })

/** 根据 ID 获取用户 */
export const getUserById = (id) => request.get(`/users/${id}`)

/** 创建用户 */
export const createUser = (data) => request.post('/users', data)

/** 更新用户 */
export const updateUser = (id, data) => request.put(`/users/${id}`, data)

/** 删除用户 */
export const deleteUser = (id) => request.delete(`/users/${id}`)
