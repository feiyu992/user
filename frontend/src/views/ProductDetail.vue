<template>
  <div class="product-detail">
    <!-- 面包屑导航 -->
    <div class="breadcrumb">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item @click="navigateTo('/')">首页</el-breadcrumb-item>
        <el-breadcrumb-item @click="navigateTo('/category/' + productData.category)">{{ productData.category }}</el-breadcrumb-item>
        <el-breadcrumb-item>{{ productData.name }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 加载中骨架屏 -->
    <div v-if="loading" class="skeleton-container">
      <el-skeleton :rows="10" animated />
    </div>

    <!-- 商品详情内容 -->
    <div v-else class="product-content">
      <!-- 左侧商品图片轮播 -->
      <div class="product-images">
        <el-carousel :interval="3000" type="card" height="400px" indicator-position="outside">
          <el-carousel-item v-for="(image, index) in productData.images" :key="index">
            <div class="image-container">
              <el-image
              :src="getImageUrl(image)"
              fit="cover"
              lazy
              :alt="productData.name"
              @click="previewImage(getImageUrl(image))"
            >
                <template #error>
                  <div class="image-error">
                    <el-icon><picture /></el-icon>
                    <span>图片加载失败</span>
                  </div>
                </template>
              </el-image>
            </div>
          </el-carousel-item>
        </el-carousel>
        
        <!-- 图片缩略图 -->
        <div class="image-thumbnails">
          <div
            v-for="(image, index) in productData.images"
            :key="index"
            class="thumbnail"
            :class="{ active: activeImageIndex === index }"
            @click="setActiveImage(index)"
          >
            <el-image
              :src="getImageUrl(image)"
              fit="cover"
              lazy
              :alt="productData.name"
            >
              <template #error>
                <div class="image-error thumbnail-error">
                  <el-icon><picture /></el-icon>
                </div>
              </template>
            </el-image>
          </div>
        </div>
      </div>

      <!-- 右侧商品信息 -->
      <div class="product-info">
        <h1 class="product-name">{{ productData.name }}</h1>
        <div class="product-price">¥{{ productData.price.toFixed(2) }}</div>
        <div class="product-category">
          <span class="label">分类：</span>
          <span class="value">{{ productData.category }}</span>
        </div>
        <div class="product-description">
          <h3>商品描述</h3>
          <p>{{ productData.description }}</p>
        </div>
        <div class="product-actions">
          <el-button type="primary" size="large" @click="addToCart">
            <el-icon><shopping-cart /></el-icon>
            加入购物车
          </el-button>
        </div>
      </div>
    </div>

    <!-- 相关商品推荐 -->
    <div v-if="!loading && relatedProducts.length > 0" class="related-products">
      <h2>相关商品推荐</h2>
      <div class="related-products-list">
        <div
          v-for="product in relatedProducts"
          :key="product.id"
          class="related-product-item"
          @click="navigateTo(`/products/${product.id}`)"
        >
          <el-image
            :src="getImageUrl(product.images[0])"
            fit="cover"
            lazy
            :alt="product.name"
          >
            <template #error>
              <div class="image-error">
                <el-icon><picture /></el-icon>
                <span>图片加载失败</span>
              </div>
            </template>
          </el-image>
          <div class="related-product-info">
            <h3 class="related-product-name">{{ product.name }}</h3>
            <div class="related-product-price">¥{{ product.price.toFixed(2) }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 图片预览对话框 -->
    <el-dialog
      v-model="previewDialogVisible"
      title="图片预览"
      width="80%"
      append-to-body
    >
      <el-image
        :src="previewImageUrl"
        fit="contain"
        class="preview-image"
      >
        <template #error>
          <div class="image-error">
            <el-icon><picture /></el-icon>
            <span>图片加载失败</span>
          </div>
        </template>
      </el-image>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProductById, getRelatedProducts } from '../api/product'
import { addToCart as addToCartApi } from '../api/cart'
import { ShoppingCart, Picture } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const API_BASE_URL = 'http://localhost:8080'

const getImageUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return API_BASE_URL + path
}

const loading = ref(true)
const productData = ref({
  id: '',
  name: '',
  price: 0,
  description: '',
  images: [],
  category: ''
})
const relatedProducts = ref([])
const activeImageIndex = ref(0)
const previewDialogVisible = ref(false)
const previewImageUrl = ref('')

// 计算属性
const productId = computed(() => route.params.id)

// 方法
const fetchProductData = async () => {
  try {
    loading.value = true
    const [productRes, relatedRes] = await Promise.all([
      getProductById(productId.value),
      getRelatedProducts(productId.value)
    ])
    productData.value = productRes.data
    relatedProducts.value = relatedRes.data
  } catch (error) {
    ElMessage.error('获取商品信息失败')
    console.error('Error fetching product data:', error)
  } finally {
    loading.value = false
  }
}

const addToCart = async () => {
  try {
    await addToCartApi({
      productId: productData.value.id,
      quantity: 1
    })
    ElMessage.success('已加入购物车')
  } catch (error) {
    ElMessage.error('添加购物车失败')
    console.error('Error adding to cart:', error)
  }
}

const navigateTo = (path) => {
  router.push(path)
}

const setActiveImage = (index) => {
  activeImageIndex.value = index
}

const previewImage = (imageUrl) => {
  previewImageUrl.value = imageUrl
  previewDialogVisible.value = true
}

// 生命周期钩子
onMounted(() => {
  fetchProductData()
})
</script>

<style scoped>
.product-detail {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--spacing-xxl);
}

.breadcrumb {
  margin-bottom: var(--spacing-lg);
}

.skeleton-container {
  margin: var(--spacing-lg) 0;
  padding: var(--spacing-xl);
  background: var(--card-bg);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-base);
}

.product-content {
  display: flex;
  gap: var(--spacing-xxl);
  margin-bottom: var(--spacing-xxl);
  padding: var(--spacing-xl);
  background: var(--card-bg);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-base);
}

.product-images {
  flex: 1;
  max-width: 500px;
}

.image-container {
  width: 100%;
  height: 320px;
  cursor: pointer;
  border-radius: var(--radius-base);
  overflow: hidden;
}

:deep(.el-carousel__item) {
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.image-thumbnails {
  display: flex;
  gap: var(--spacing-sm);
  margin-top: var(--spacing-base);
  overflow-x: auto;
  padding-bottom: var(--spacing-sm);
}

.thumbnail {
  width: 80px;
  height: 80px;
  border: 2px solid transparent;
  cursor: pointer;
  transition: all var(--transition-base);
  border-radius: var(--radius-base);
  overflow: hidden;
}

.thumbnail:hover, .thumbnail.active {
  border-color: var(--primary-color);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.thumbnail-error {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--bg-color-page);
  color: var(--text-color-placeholder);
  border-radius: var(--radius-base);
}

.product-info {
  flex: 1;
  min-width: 400px;
  display: flex;
  flex-direction: column;
}

.product-name {
  font-size: var(--font-h2);
  font-weight: 600;
  color: var(--text-color-primary);
  margin: 0 0 var(--spacing-base) 0;
}

.product-price {
  font-size: 28px;
  font-weight: 700;
  color: var(--danger-color);
  margin-bottom: var(--spacing-lg);
  padding-bottom: var(--spacing-lg);
  border-bottom: 1px dashed var(--border-color);
}

.product-category {
  margin-bottom: var(--spacing-lg);
  font-size: var(--font-body);
  color: var(--text-color-regular);
}

.product-category .label {
  font-weight: 600;
  color: var(--text-color-secondary);
}

.product-category .value {
  margin-left: var(--spacing-sm);
  padding: 4px 12px;
  background: var(--bg-color-page);
  border-radius: var(--radius-sm);
}

.product-description {
  margin-bottom: var(--spacing-xl);
  padding: var(--spacing-lg);
  background-color: var(--bg-color-page);
  border-radius: var(--radius-base);
  flex: 1;
}

.product-description h3 {
  font-size: var(--font-body);
  font-weight: 600;
  margin: 0 0 var(--spacing-sm) 0;
  color: var(--text-color-primary);
}

.product-description p {
  font-size: var(--font-body);
  line-height: 1.8;
  color: var(--text-color-regular);
  margin: 0;
}

.product-actions {
  margin-top: auto;
  padding-top: var(--spacing-lg);
}

:deep(.el-button--large) {
  height: 48px;
  font-size: var(--font-large);
  padding: 12px 32px;
}

.related-products {
  margin-top: var(--spacing-xxl);
}

.related-products h2 {
  font-size: var(--font-h3);
  font-weight: 600;
  margin: 0 0 var(--spacing-lg) 0;
  color: var(--text-color-primary);
}

.related-products-list {
  display: flex;
  gap: var(--spacing-lg);
  overflow-x: auto;
  padding-bottom: var(--spacing-base);
}

.related-product-item {
  flex: 0 0 240px;
  background-color: var(--card-bg);
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-base);
  transition: all var(--transition-base);
  cursor: pointer;
  text-decoration: none;
  color: inherit;
}

.related-product-item:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-xl);
}

.related-product-item:active {
  transform: translateY(-3px);
}

.related-product-item img {
  width: 100%;
  height: 160px;
  object-fit: cover;
}

.related-product-info {
  padding: var(--spacing-base);
}

.related-product-name {
  font-size: var(--font-body);
  font-weight: 500;
  margin: 0 0 var(--spacing-sm) 0;
  color: var(--text-color-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.related-product-price {
  font-size: var(--font-large);
  font-weight: 600;
  color: var(--danger-color);
  margin: 0;
}

.image-error {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: var(--bg-color-page);
  color: var(--text-color-placeholder);
}

.preview-image {
  width: 100%;
  height: 600px;
}

@media (max-width: 768px) {
  .product-content {
    flex-direction: column;
    padding: var(--spacing-lg);
  }
  
  .product-images {
    max-width: 100%;
  }
  
  .product-info {
    min-width: 100%;
  }
  
  .related-product-item {
    flex: 0 0 200px;
  }
}
</style>