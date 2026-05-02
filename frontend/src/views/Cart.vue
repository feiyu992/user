<template>
  <div class="cart-page">
    <div class="header">
      <h2>购物车</h2>
    </div>

    <div v-if="loading" class="loading">
      <el-skeleton :rows="5" animated />
    </div>

    <div v-else-if="cartItems.length === 0" class="empty-cart">
      <el-empty description="购物车是空的">
        <el-button type="primary" @click="$router.push('/')">去购物</el-button>
      </el-empty>
    </div>

    <div v-else class="cart-content">
      <el-table :data="cartItems" stripe>
        <el-table-column label="商品" min-width="200">
          <template #default="{ row }">
            <div class="product-info">
              <span class="product-name">{{ row.productName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="120" align="center">
          <template #default="{ row }">¥{{ row.price.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="数量" width="150" align="center">
          <template #default="{ row }">
            <el-input-number v-model="row.quantity" :min="1" :max="99" size="small"
              @change="(val) => updateQuantity(row.id, val)" />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120" align="center">
          <template #default="{ row }">¥{{ (row.price * row.quantity).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-button type="danger" size="small" @click="removeItem(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="cart-footer">
        <div class="total">
          <span>共 {{ totalCount }} 件商品</span>
          <span class="total-price">合计: ¥{{ totalPrice.toFixed(2) }}</span>
        </div>
        <div class="actions">
          <el-button @click="handleClearCart">清空购物车</el-button>
          <el-button type="primary" @click="showCheckoutDialog">去结算</el-button>
        </div>
      </div>
    </div>

    <el-dialog v-model="checkoutVisible" title="确认订单" width="500px">
      <el-form :model="checkoutForm" label-width="80px">
        <el-form-item label="收货人">
          <el-input v-model="checkoutForm.receiverName" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="checkoutForm.receiverPhone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="收货地址">
          <el-input v-model="checkoutForm.receiverAddress" type="textarea" :rows="2" placeholder="请输入详细地址" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="checkoutVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCheckout" :loading="checkoutLoading">提交订单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCart, updateCartItem, removeFromCart, clearCart, checkout } from '../api/cart'

const router = useRouter()
const loading = ref(false)
const checkoutLoading = ref(false)
const cartItems = ref([])
const checkoutVisible = ref(false)
const checkoutForm = reactive({
  receiverName: '',
  receiverPhone: '',
  receiverAddress: ''
})

const totalCount = computed(() => cartItems.value.reduce((sum, item) => sum + item.quantity, 0))
const totalPrice = computed(() => cartItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0))

const fetchCart = async () => {
  loading.value = true
  try {
    const res = await getCart()
    cartItems.value = res.data || []
  } catch {
    ElMessage.error('获取购物车失败')
  } finally {
    loading.value = false
  }
}

const updateQuantity = async (id, quantity) => {
  try {
    await updateCartItem(id, quantity)
  } catch {
    ElMessage.error('更新失败')
    fetchCart()
  }
}

const removeItem = async (id) => {
  try {
    await removeFromCart(id)
    ElMessage.success('已删除')
    fetchCart()
  } catch {
    ElMessage.error('删除失败')
  }
}

const handleClearCart = async () => {
  try {
    await ElMessageBox.confirm('确定清空购物车？', '提示', { type: 'warning' })
    await clearCart()
    ElMessage.success('已清空')
    fetchCart()
  } catch {}
}

const showCheckoutDialog = () => {
  checkoutForm.receiverName = ''
  checkoutForm.receiverPhone = ''
  checkoutForm.receiverAddress = ''
  checkoutVisible.value = true
}

const handleCheckout = async () => {
  if (!checkoutForm.receiverName) { ElMessage.warning('请输入收货人'); return }
  if (!checkoutForm.receiverPhone) { ElMessage.warning('请输入手机号'); return }
  const phoneRegex = /^1[3-9]\d{9}$/
  if (!phoneRegex.test(checkoutForm.receiverPhone)) { ElMessage.warning('手机号格式不正确'); return }
  if (!checkoutForm.receiverAddress) { ElMessage.warning('请输入收货地址'); return }
  
  checkoutLoading.value = true
  try {
    await checkout(checkoutForm)
    ElMessage.success('下单成功')
    checkoutVisible.value = false
    router.push('/orders')
  } catch {
    ElMessage.error('下单失败')
  } finally {
    checkoutLoading.value = false
  }
}

onMounted(fetchCart)
</script>

<style scoped>
.cart-page { 
  max-width: 1200px; 
  margin: 0 auto; 
  padding: var(--spacing-xxl);
}

.header { 
  margin-bottom: var(--spacing-lg);
}

.header h2 { 
  margin: 0; 
  font-size: var(--font-h2);
  font-weight: 600;
  color: var(--text-color-primary);
}

.loading, .empty-cart { 
  padding: var(--spacing-xxl) 0; 
  background: var(--card-bg);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-base);
}

.cart-content {
  background: var(--card-bg);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-base);
  overflow: hidden;
}

.el-table {
  border-radius: var(--radius-lg);
  overflow: hidden;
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

.product-info { 
  display: flex; 
  align-items: center; 
  gap: var(--spacing-md);
}

.product-name { 
  font-weight: 500;
  color: var(--text-color-primary);
}

.cart-footer { 
  display: flex; 
  justify-content: space-between; 
  align-items: center; 
  margin-top: var(--spacing-lg);
  padding: var(--spacing-xl);
  background: var(--card-bg);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-base);
}

.total { 
  display: flex; 
  gap: var(--spacing-xl); 
  align-items: center;
}

.total-price { 
  font-size: var(--font-h3); 
  font-weight: 600; 
  color: var(--danger-color); 
}

.actions { 
  display: flex; 
  gap: var(--spacing-sm); 
}
</style>
