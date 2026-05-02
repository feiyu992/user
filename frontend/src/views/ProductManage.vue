<template>
  <div class="product-manage">
    <h2 class="page-title">商品管理</h2>

    <div class="toolbar">
      <div class="toolbar-left">
        <el-button type="primary" @click="openDialog('add')">
          <el-icon><Plus /></el-icon>
          新增商品
        </el-button>
      </div>
      <div class="toolbar-right">
        <el-button @click="fetchProducts">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <el-table :data="productList" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" align="center" />
      <el-table-column label="图片" width="100" align="center">
        <template #default="{ row }">
          <el-image v-if="row.images && row.images.length > 0"
            :src="getImageUrl(row.images[0])" fit="cover" :preview-src-list="row.images.map(img => getImageUrl(img))"
            style="width: 60px; height: 60px; border-radius: var(--radius-base); cursor: pointer;" />
          <div v-else class="image-placeholder">
            <el-icon><Picture /></el-icon>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="商品名称" min-width="180" />
      <el-table-column prop="price" label="价格" width="120" align="center">
        <template #default="{ row }">
          <span class="price-text">¥{{ row.price.toFixed(2) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="category" label="分类" width="120" align="center">
        <template #default="{ row }">
          <el-tag type="info" size="small">{{ row.category || '-' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="quantity" label="库存" width="100" align="center">
        <template #default="{ row }">
          <span :class="row.quantity < 10 ? 'low-stock' : ''">{{ row.quantity }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" text @click="openDialog('edit', row)">编辑</el-button>
          <el-button type="danger" size="small" text @click="deleteProduct(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="dialogType === 'add' ? '新增商品' : '编辑商品'" width="600px" destroy-on-close>
      <el-form :model="form" ref="formRef" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="商品名称" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" :controls="false" style="width: 100%">
            <template #prefix>¥</template>
          </el-input-number>
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="选择分类" style="width: 100%">
            <el-option label="电子产品" value="电子产品" />
            <el-option label="服装" value="服装" />
            <el-option label="食品" value="食品" />
            <el-option label="图书" value="图书" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="库存" prop="quantity">
          <el-input-number v-model="form.quantity" :min="0" :controls="false" style="width: 100%" />
        </el-form-item>
        <el-form-item label="图片" prop="images">
          <el-upload
            :action="uploadUrl"
            :headers="{ Authorization: 'Bearer ' + token }"
            list-type="picture-card"
            :file-list="imageFileList"
            :on-success="handleUploadSuccess"
            :on-remove="handleUploadRemove"
            :before-upload="beforeUpload"
            :limit="5"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入商品描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Picture } from '@element-plus/icons-vue'
import { getProductList, createProduct, updateProduct, deleteProduct as deleteProductApi } from '../api/product'

const token = computed(() => localStorage.getItem('token') || '')
const loading = ref(false)
const submitLoading = ref(false)
const productList = ref([])
const dialogVisible = ref(false)
const dialogType = ref('add')
const formRef = ref(null)
const imageFileList = ref([])

const form = reactive({ id: null, name: '', price: 0, category: '', quantity: 0, description: '', images: [] })

const API_BASE_URL = 'http://localhost:8080'
const uploadUrl = '/api/products/upload'

const getImageUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return API_BASE_URL + path
}

const fetchProducts = async () => {
  loading.value = true
  try {
    const res = await getProductList()
    productList.value = res.data || []
  } catch { ElMessage.error('获取失败') }
  finally { loading.value = false }
}

const openDialog = (type, product = null) => {
  dialogType.value = type
  if (type === 'add') {
    Object.assign(form, { id: null, name: '', price: 0, category: '', quantity: 0, description: '', images: [] })
    imageFileList.value = []
  } else if (product) {
    Object.assign(form, { ...product, images: product.images || [] })
    imageFileList.value = (product.images || []).map((url, index) => ({
      name: 'image-' + index,
      url: url
    }))
  }
  dialogVisible.value = true
}

const beforeUpload = (file) => {
  const isJPG = ['image/jpeg', 'image/png', 'image/gif'].includes(file.type)
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isJPG) { ElMessage.error('只支持 JPG、PNG、GIF 格式') }
  if (!isLt5M) { ElMessage.error('图片大小不能超过 5MB') }
  return isJPG && isLt5M
}

const handleUploadSuccess = (res) => {
  if (res.code === 200) {
    form.images.push(res.data)
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

const handleUploadRemove = (file) => {
  const url = file.url || (file.response && file.response.data)
  const index = form.images.indexOf(url)
  if (index > -1) {
    form.images.splice(index, 1)
  }
}

const submitForm = async () => {
  if (!form.name) { ElMessage.warning('请输入商品名称'); return }
  if (!form.category) { ElMessage.warning('请选择分类'); return }
  submitLoading.value = true
  try {
    const payload = { ...form }
    if (dialogType.value === 'add') {
      await createProduct(payload)
      ElMessage.success('新增成功')
    } else {
      await updateProduct(form.id, payload)
      ElMessage.success('更新成功')
    }
    dialogVisible.value = false
    fetchProducts()
  } catch { ElMessage.error('操作失败') }
  finally { submitLoading.value = false }
}

const deleteProduct = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除？', '提示', { type: 'warning' })
    await deleteProductApi(id)
    ElMessage.success('删除成功')
    fetchProducts()
  } catch {}
}

onMounted(fetchProducts)
</script>

<style scoped>
.product-manage {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--spacing-xxl);
}

.page-title {
  font-size: var(--font-h2);
  font-weight: 600;
  color: var(--text-color-primary);
  margin: 0 0 var(--spacing-lg) 0;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-lg);
  padding: var(--spacing-base) var(--spacing-xl);
  background: var(--card-bg);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-base);
}

.toolbar-left,
.toolbar-right {
  display: flex;
  gap: var(--spacing-sm);
}

.el-table {
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-base);
  background: var(--card-bg);
}

:deep(.el-table th) {
  background-color: var(--bg-color-page) !important;
  color: var(--text-color-primary);
  font-weight: 600;
}

:deep(.el-table__row:hover > td) {
  background-color: var(--bg-color-page) !important;
}

:deep(.el-table td) {
  border-bottom: 1px solid var(--border-color-lighter);
}

.image-placeholder {
  width: 60px;
  height: 60px;
  border-radius: var(--radius-base);
  background: var(--bg-color-page);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-color-placeholder);
}

.price-text {
  font-weight: 600;
  color: var(--danger-color);
}

.low-stock {
  color: var(--warning-color);
  font-weight: 600;
}
</style>
