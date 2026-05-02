<template>
  <div class="order-detail">
    <div class="page-header">
      <el-button @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h2 class="page-title">订单详情</h2>
    </div>
    
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="8" animated />
    </div>
    
    <div v-else-if="order" class="order-content">
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <span class="card-title">订单信息</span>
            <el-tag :type="getStatusType(order.status)" size="large">{{ order.statusText }}</el-tag>
          </div>
        </template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">
            <span class="order-no">{{ order.orderNo }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ order.createdAt }}</el-descriptions-item>
          <el-descriptions-item label="收货人">{{ order.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ order.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ order.receiverAddress }}</el-descriptions-item>
        </el-descriptions>
        
        <div class="total-amount">
          <span class="label">订单总额：</span>
          <span class="amount">¥{{ order.totalAmount.toFixed(2) }}</span>
        </div>
      </el-card>
      
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <span class="card-title">商品清单</span>
          </div>
        </template>
        <el-table :data="order.items" stripe>
          <el-table-column prop="productName" label="商品名称" min-width="200" />
          <el-table-column prop="price" label="单价" width="120" align="center">
            <template #default="{ row }">
              <span class="price-text">¥{{ row.price.toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="100" align="center" />
          <el-table-column label="小计" width="120" align="center">
            <template #default="{ row }">
              <span class="subtotal">¥{{ (row.price * row.quantity).toFixed(2) }}</span>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getOrder } from '../api/order'

const route = useRoute()
const router = useRouter()
const order = ref(null)
const loading = ref(true)

const statusMap = {
  PENDING: { text: '待支付', type: 'warning' },
  PAID: { text: '已支付', type: 'info' },
  SHIPPED: { text: '已发货', type: 'primary' },
  COMPLETED: { text: '已完成', type: 'success' },
  CANCELLED: { text: '已取消', type: 'danger' }
}

const getStatusType = (status) => statusMap[status]?.type || ''

const goBack = () => {
  router.back()
}

const fetchOrder = async () => {
  try {
    loading.value = true
    const res = await getOrder(route.params.id)
    if (res.code === 200) {
      order.value = {
        ...res.data,
        statusText: statusMap[res.data.status]?.text || res.data.status
      }
    } else {
      ElMessage.error(res.message || '获取订单失败')
    }
  } catch (error) {
    ElMessage.error('获取订单失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchOrder()
})
</script>

<style scoped>
.order-detail {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--spacing-xxl);
}

.page-header {
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-lg);
}

.page-title {
  font-size: var(--font-h2);
  font-weight: 600;
  color: var(--text-color-primary);
  margin: 0;
}

.loading-container {
  padding: var(--spacing-xl);
  background: var(--card-bg);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-base);
}

.order-content {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-lg);
}

.info-card {
  border-radius: var(--radius-lg) !important;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: var(--font-large);
  font-weight: 600;
  color: var(--text-color-primary);
}

.order-no {
  font-family: 'Monaco', 'Consolas', monospace;
  color: var(--primary-color);
  font-weight: 500;
}

.total-amount {
  margin-top: var(--spacing-lg);
  padding-top: var(--spacing-lg);
  border-top: 1px dashed var(--border-color);
  text-align: right;
}

.total-amount .label {
  font-size: var(--font-large);
  color: var(--text-color-regular);
}

.total-amount .amount {
  font-size: 24px;
  font-weight: 700;
  color: var(--danger-color);
}

.price-text {
  font-weight: 500;
  color: var(--text-color-regular);
}

.subtotal {
  font-weight: 600;
  color: var(--text-color-primary);
}

:deep(.el-table th) {
  background-color: var(--bg-color-page) !important;
  color: var(--text-color-primary);
  font-weight: 600;
}

:deep(.el-table__row:hover > td) {
  background-color: var(--bg-color-page) !important;
}

:deep(.el-descriptions__label) {
  font-weight: 500;
  color: var(--text-color-regular);
  background-color: var(--bg-color-page) !important;
}

:deep(.el-descriptions__content) {
  color: var(--text-color-primary);
}
</style>
