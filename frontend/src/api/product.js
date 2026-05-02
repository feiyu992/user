/**
 * 商品模块 API
 */
import request from '../utils/request'

/** 获取所有商品 */
export const getProductList = () => request.get('/products')

/** 根据 ID 获取商品 */
export const getProductById = (id) => request.get(`/products/${id}`)

/** 创建商品 */
export const createProduct = (data) => request.post('/products', data)

/** 更新商品 */
export const updateProduct = (id, data) => request.put(`/products/${id}`, data)

/** 删除商品 */
export const deleteProduct = (id) => request.delete(`/products/${id}`)

/** 根据分类获取商品 */
export const getProductsByCategory = (category) => request.get(`/products/category/${category}`)

/** 获取相关商品 */
export const getRelatedProducts = (id) => request.get('/products/related', { params: { id } })

/** 上传图片 */
export const uploadImage = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/products/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
