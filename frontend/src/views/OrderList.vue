<template>
  <div class="order-list">
    <h2 class="page-title">我的订单</h2>

    <div class="toolbar">
      <el-tabs v-model="activeStatus" @tab-change="handleStatusChange">
        <el-tab-pane label="全部" name="" />
        <el-tab-pane label="待支付" name="PENDING" />
        <el-tab-pane label="已支付" name="PAID" />
        <el-tab-pane label="已发货" name="SHIPPED" />
        <el-tab-pane label="已完成" name="COMPLETED" />
        <el-tab-pane label="已取消" name="CANCELLED" />
      </el-tabs>
    </div>

    <el-table :data="orders" stripe style="width: 100%">
      <el-table-column prop="orderNo" label="订单号" min-width="180" />
      <el-table-column prop="createdAt" label="下单时间" min-width="160" />
      <el-table-column prop="totalAmount" label="金额" width="100">
        <template #default="{ row }">
          ¥{{ row.totalAmount.toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="receiverName" label="收货人" width="100" />
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <div class="operation-buttons">
            <el-button type="primary" size="small" @click="viewDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'PENDING'" type="success" size="small" @click="handlePay(row)">支付</el-button>
            <el-button v-if="row.status === 'PENDING'" type="danger" size="small" @click="handleCancel(row)">取消</el-button>
            <el-button v-if="row.status === 'SHIPPED'" type="warning" size="small" @click="handleConfirm(row)">确认收货</el-button>
            <span v-if="row.status === 'PAID'" class="status-hint">等待发货</span>
            <span v-if="row.status === 'COMPLETED'" class="status-hint">已完成</span>
            <span v-if="row.status === 'CANCELLED'" class="status-hint">已取消</span>
          </div>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserOrders, payOrder, cancelOrder, completeOrder } from '../api/order'
import { useRouter } from 'vue-router'

const router = useRouter()
const orders = ref([])
const activeStatus = ref('')
const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const currentUserId = userInfo.id

const statusMap = {
  PENDING: { text: '待支付', type: 'warning' },
  PAID: { text: '已支付', type: 'info' },
  SHIPPED: { text: '已发货', type: 'primary' },
  COMPLETED: { text: '已完成', type: 'success' },
  CANCELLED: { text: '已取消', type: 'danger' }
}

const getStatusType = (status) => statusMap[status]?.type || ''
const getStatusText = (status) => statusMap[status]?.text || status

const fetchOrders = async () => {
  try {
    const res = await getUserOrders(currentUserId, activeStatus.value || null)
    if (res.code === 200) {
      orders.value = res.data.map(order => ({
        ...order,
        statusText: getStatusText(order.status)
      }))
    }
  } catch (error) {
    ElMessage.error('获取订单列表失败')
  }
}

const handleStatusChange = () => {
  fetchOrders()
}

const viewDetail = (row) => {
  router.push(`/orders/${row.id}`)
}

const handlePay = async (row) => {
  try {
    const res = await payOrder(row.id, currentUserId)
    if (res.code === 200) {
      ElMessage.success('支付成功')
      fetchOrders()
    } else {
      ElMessage.error(res.message || '支付失败')
    }
  } catch (error) {
    ElMessage.error('支付失败')
  }
}

const handleCancel = async (row) => {
  try {
    const res = await cancelOrder(row.id, currentUserId, false)
    if (res.code === 200) {
      ElMessage.success('订单已取消')
      fetchOrders()
    } else {
      ElMessage.error(res.message || '取消失败')
    }
  } catch (error) {
    ElMessage.error('取消失败')
  }
}

const handleConfirm = async (row) => {
  try {
    const res = await completeOrder(row.id, currentUserId)
    if (res.code === 200) {
      ElMessage.success('已确认收货')
      fetchOrders()
    } else {
      ElMessage.error(res.message || '确认失败')
    }
  } catch (error) {
    ElMessage.error('确认收货失败')
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.order-list {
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
  align-items: center;
  margin-bottom: var(--spacing-lg);
  padding: var(--spacing-base) var(--spacing-xl);
  background: var(--card-bg);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-base);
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

:deep(.el-tabs__item) {
  padding: 0 20px;
  height: 40px;
  line-height: 40px;
}

.operation-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  min-height: 32px;
}

.operation-buttons .el-button {
  margin: 0;
}

.status-hint {
  color: var(--text-color-secondary);
  font-size: var(--font-small);
}
</style>
