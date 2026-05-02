<template>
  <div class="user-manage">
    <h2 class="page-title">用户管理</h2>

    <!-- 操作栏 -->
    <div class="toolbar">
      <div class="search-box">
        <el-input v-model="searchKeyword" placeholder="搜索用户名或邮箱" style="width: 280px" clearable
          @clear="fetchUsers" @keyup.enter="fetchUsers">
          <template #append>
            <el-button @click="fetchUsers">搜索</el-button>
          </template>
        </el-input>
        <el-button @click="resetSearch" style="margin-left: 10px">重置</el-button>
      </div>
      <div class="action-buttons">
        <el-button v-if="isAdmin" type="primary" @click="openDialog('add')">新增用户</el-button>
        <el-button v-if="isAdmin && selectedUsers.length > 0" type="danger" @click="handleBatchDelete">批量删除</el-button>
      </div>
    </div>

    <!-- 用户表格 -->
    <el-table :data="userList" stripe border style="width: 100%" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column prop="id" label="ID" width="80" align="center" />
      <el-table-column prop="username" label="用户名" min-width="120" />
      <el-table-column prop="email" label="邮箱" min-width="180" />
      <el-table-column prop="createdAt" label="创建时间" min-width="180" align="center">
        <template #default="{ row }">
          {{ '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag type="success" size="small">
            启用
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240" align="center">
        <template #default="{ row }">
          <el-button size="small" @click="viewDetail(row)">查看详情</el-button>
          <el-button v-if="isAdmin || row.id === currentUser.userId" size="small" type="primary"
            @click="openDialog('edit', row)">编辑</el-button>
          <el-button v-if="isAdmin && row.id !== currentUser.userId" size="small" type="danger"
            @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页组件 -->
    <div class="pagination" style="margin-top: 16px; text-align: right;">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 新增/编辑弹窗 -->

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="用户详情" width="480px" :close-on-click-modal="false">
      <el-form :model="detailForm" label-width="80px">
        <el-form-item label="ID">
          <el-input v-model="detailForm.id" disabled />
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="detailForm.username" disabled />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="detailForm.email" disabled />
        </el-form-item>
        <el-form-item label="创建时间">
          <el-input v-model="detailForm.createdAt" disabled />
        </el-form-item>
        <el-form-item label="状态">
          <el-tag :type="detailForm.status === 'ENABLED' ? 'success' : 'danger'" size="small">
            {{ detailForm.status === 'ENABLED' ? '启用' : '禁用' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="角色">
          <el-tag :type="detailForm.role === 'ADMIN' ? 'danger' : 'success'" size="small">
            {{ detailForm.role === 'ADMIN' ? '管理员' : '普通用户' }}
          </el-tag>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="dialogVisible" :title="dialogType === 'add' ? '新增用户' : '编辑用户'" width="480px"
      :close-on-click-modal="false">
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item v-if="dialogType === 'add'" label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item v-if="isAdmin" label="角色" prop="role">
          <el-select v-model="form.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="普通用户" value="USER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserList, createUser, updateUser, deleteUser } from '../api/user'
import { getUserId, isAdmin as checkIsAdmin } from '../utils/auth'

const router = useRouter()
const userList = ref([])
const searchKeyword = ref('')
const dialogVisible = ref(false)
const detailVisible = ref(false)
const dialogType = ref('add')
const submitLoading = ref(false)
const formRef = ref(null)
const editingId = ref(null)

// 批量选择相关
const selectedUsers = ref([])

// 分页相关
const page = ref(1)
const size = ref(10)
const total = ref(0)

// 详情表单
const detailForm = reactive({
  id: '',
  username: '',
  email: '',
  createdAt: '',
  status: '',
  role: ''
})

const currentUser = computed(() => {
  const userId = getUserId()
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  return {
    userId,
    username: userInfo.username || '',
    role: userInfo.role || ''
  }
})

const isAdmin = computed(() => checkIsAdmin())

const form = reactive({
  username: '',
  password: '',
  email: '',
  role: 'USER'
})

const formRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' },
             { min: 6, message: '密码长度不少于6位', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }]
}

async function fetchUsers() {
  try {
    const res = await getUserList({
      keyword: searchKeyword.value || undefined,
      page: page.value,
      size: size.value
    })
    userList.value = res.data.list
    total.value = res.data.total
    selectedUsers.value = []
  } catch {
    // handled by interceptor
  }
}

// 重置搜索
function resetSearch() {
  searchKeyword.value = ''
  page.value = 1
  selectedUsers.value = []
  fetchUsers()
}

// 处理选择变化
function handleSelectionChange(selection) {
  selectedUsers.value = selection
}

// 批量删除
async function handleBatchDelete() {
  if (selectedUsers.value.length === 0) {
    ElMessage.warning('请选择要删除的用户')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedUsers.value.length} 个用户吗？`, '批量删除确认', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    
    // 过滤掉当前用户
    const usersToDelete = selectedUsers.value.filter(user => user.id !== currentUser.value.userId)
    
    if (usersToDelete.length === 0) {
      ElMessage.warning('不能删除当前登录用户')
      return
    }
    
    // 批量删除用户
    for (const user of usersToDelete) {
      await deleteUser(user.id)
    }
    
    ElMessage.success(`成功删除 ${usersToDelete.length} 个用户`)
    selectedUsers.value = []
    fetchUsers()
  } catch {
    // cancelled
  }
}

// 查看详情
function viewDetail(row) {
  detailForm.id = row.id
  detailForm.username = row.username
  detailForm.email = row.email || ''
  detailForm.createdAt = ''
  detailForm.status = 'ENABLED'
  detailForm.role = row.role
  detailVisible.value = true
}

// 分页大小变化
function handleSizeChange(newSize) {
  size.value = newSize
  page.value = 1
  fetchUsers()
}

// 当前页码变化
function handleCurrentChange(newPage) {
  page.value = newPage
  fetchUsers()
}

function openDialog(type, row) {
  dialogType.value = type
  dialogVisible.value = true
  if (type === 'edit' && row) {
    editingId.value = row.id
    form.username = row.username
    form.email = row.email || ''
    form.role = row.role
    form.password = ''
  } else {
    editingId.value = null
    form.username = ''
    form.password = ''
    form.email = ''
    form.role = 'USER'
  }
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (dialogType.value === 'add') {
      await createUser(form)
      ElMessage.success('创建成功')
    } else {
      await updateUser(editingId.value, form)
      ElMessage.success('更新成功')
    }
    dialogVisible.value = false
    fetchUsers()
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定要删除用户 "${row.username}" 吗？`, '删除确认', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    fetchUsers()
  } catch {
    // cancelled
  }
}

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.user-manage {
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

.search-box {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.action-buttons {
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

.pagination {
  margin-top: var(--spacing-lg);
  padding: var(--spacing-base) var(--spacing-xl);
  background: var(--card-bg);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-base);
}
</style>
