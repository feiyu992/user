/**
 * 购物车模块 API
 */
import request from '../utils/request'

/** 获取当前用户购物车 */
export const getCart = () => request.get('/cart')

/** 添加商品到购物车 */
export const addToCart = (data) => request.post('/cart', data)

/** 更新购物车商品数量 */
export const updateCartItem = (id, quantity) => request.put(`/cart/${id}`, null, { params: { quantity } })

/** 删除购物车商品 */
export const removeFromCart = (id) => request.delete(`/cart/${id}`)

/** 清空购物车 */
export const clearCart = () => request.delete('/cart')

/** 购物车结算 */
export const checkout = (data) => request.post('/cart/checkout', data)
