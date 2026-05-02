/**
 * 订单模块 API
 */
import request from '../utils/request'

/** 创建订单 */
export const createOrder = (data) => request.post('/orders/create', data)

/** 根据 ID 获取订单 */
export const getOrder = (id) => request.get(`/orders/${id}`)

/** 根据订单号获取订单 */
export const getOrderByNo = (orderNo) => request.get(`/orders/no/${orderNo}`)

/** 获取用户订单列表 */
export const getUserOrders = (userId, status) => request.get(`/orders/user/${userId}`, { params: { status } })

/** 获取所有订单（管理员） */
export const getAllOrders = (status) => request.get('/orders/all', { params: { status } })

/** 支付订单 */
export const payOrder = (id, userId) => request.put(`/orders/${id}/pay`, { userId })

/** 发货 */
export const shipOrder = (id) => request.put(`/orders/${id}/ship`)

/** 完成订单 */
export const completeOrder = (id, userId) => request.put(`/orders/${id}/complete`, { userId })

/** 取消订单 */
export const cancelOrder = (id, userId, isAdmin = false) => request.put(`/orders/${id}/cancel`, { userId, isAdmin })
