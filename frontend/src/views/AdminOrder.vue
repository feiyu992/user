<template>
  <div class="admin-order">
    <h2 class="page-title">订单管理</h2>

    <div class="toolbar">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="订单状态">
          <el-select v-model="queryForm.status" placeholder="全部" clearable>
            <el-option label="待支付" value="PENDING" />
            <el-option label="已支付" value="PAID" />
            <el-option label="已发货" value="SHIPPED" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="orders" stripe style="width: 100%">
      <el-table-column prop="orderNo" label="订单号" min-width="160" />
      <el-table-column prop="userId" label="用户ID" width="80" />
      <el-table-column prop="createdAt" label="下单时间" min-width="160" />
      <el-table-column prop="totalAmount" label="金额" width="100">
        <template #default="{ row }">¥{{ row.totalAmount.toFixed(2) }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ row.statusText }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="receiverName" label="收货人" width="100" />
      <el-table-column prop="receiverPhone" label="电话" width="120" />
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <div class="operation-buttons">
            <el-button type="primary" size="small" @click="viewDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'PAID'" type="success" size="small" @click="handleShip(row)">发货</el-button>
            <el-button v-if="['PENDING', 'PAID', 'SHIPPED'].includes(row.status)" type="danger" size="small" @click="handleCancel(row)">取消</el-button>
            <span v-if="row.status === 'SHIPPED'" class="status-hint">等待收货</span>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllOrders, shipOrder, cancelOrder } from '../api/order'
import { useRouter } from 'vue-router'

const router = useRouter()
const orders = ref([])
const queryForm = ref({ status: '' })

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
    const res = await getAllOrders(queryForm.value.status || null)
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

const handleQuery = () => {
  fetchOrders()
}

const viewDetail = (row) => {
  router.push(`/orders/${row.id}`)
}

const handleShip = async (row) => {
  try {
    await ElMessageBox.confirm('确认发货?', '提示', { type: 'success' })
    const res = await shipOrder(row.id)
    if (res.code === 200) {
      ElMessage.success('发货成功')
      fetchOrders()
    } else {
      ElMessage.error(res.message || '发货失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('发货失败')
    }
  }
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确认取消此订单?', '提示', { type: 'warning' })
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    const res = await cancelOrder(row.id, userInfo.id, true)
    if (res.code === 200) {
      ElMessage.success('订单已取消')
      fetchOrders()
    } else {
      ElMessage.error(res.message || '取消失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败')
    }
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.admin-order {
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

:deep(.el-form-item) {
  margin-bottom: 0;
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
