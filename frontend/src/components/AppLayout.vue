<template>
  <div class="app-layout" :class="`theme-${currentTheme}`">
    <!-- 顶部导航栏 -->
    <header class="app-header" v-if="isLoggedIn">
      <div class="header-container">
        <div class="header-left">
          <router-link to="/" class="logo">
            <el-icon><shop /></el-icon>
            <span>商城系统</span>
          </router-link>
        </div>
        
        <nav class="header-nav">
          <router-link to="/" class="nav-item" active-class="active">
            <el-icon><home-filled /></el-icon>
            <span>首页</span>
          </router-link>
          <router-link to="/products/1" class="nav-item" active-class="active">
            <el-icon><goods /></el-icon>
            <span>商品</span>
          </router-link>
          <router-link to="/cart" class="nav-item" active-class="active">
            <el-icon><shopping-cart /></el-icon>
            <span>购物车</span>
          </router-link>
          <router-link to="/orders" class="nav-item" active-class="active">
            <el-icon><list /></el-icon>
            <span>我的订单</span>
          </router-link>
          <router-link v-if="isAdmin" to="/users" class="nav-item" active-class="active">
            <el-icon><user-filled /></el-icon>
            <span>用户管理</span>
          </router-link>
          <router-link v-if="isAdmin" to="/products" class="nav-item" active-class="active">
            <el-icon><setting /></el-icon>
            <span>商品管理</span>
          </router-link>
          <router-link v-if="isAdmin" to="/admin/orders" class="nav-item" active-class="active">
            <el-icon><document /></el-icon>
            <span>订单管理</span>
          </router-link>
        </nav>

        <div class="header-right">
          <!-- 主题切换 -->
          <el-dropdown @command="handleThemeChange" class="theme-dropdown">
            <span class="header-icon-btn">
              <el-icon><magic-stick /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="default">默认配色</el-dropdown-item>
                <el-dropdown-item command="green">绿色主题</el-dropdown-item>
                <el-dropdown-item command="pink">粉色主题</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <!-- 用户信息下拉菜单 -->
          <el-dropdown @command="handleUserCommand">
            <span class="user-info">
              <el-avatar :size="28" class="user-avatar">
                {{ currentUser.username?.charAt(0)?.toUpperCase() }}
              </el-avatar>
              <span class="username">{{ currentUser.username }}</span>
              <el-tag size="small" :type="isAdmin ? 'danger' : 'success'" class="role-tag">
                {{ isAdmin ? '管理员' : '用户' }}
              </el-tag>
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile" disabled>
                  <el-icon><user /></el-icon>
                  {{ currentUser.username }} ({{ currentUser.role }})
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><switch-button /></el-icon>
                  退出系统
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <!-- 主内容区域 -->
    <main class="app-main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  ArrowDown, Shop, HomeFilled, Goods, ShoppingCart, List, 
  UserFilled, Setting, Document, MagicStick, User, SwitchButton 
} from '@element-plus/icons-vue'
import { logout as logoutApi, getUserInfo, isAuthenticated, isAdmin as checkIsAdmin } from '../utils/auth'

const router = useRouter()
const currentTheme = ref('default')
const currentUser = ref({
  username: '',
  role: ''
})

const isLoggedIn = computed(() => isAuthenticated())

const isAdmin = computed(() => checkIsAdmin())

function handleThemeChange(theme) {
  currentTheme.value = theme
  localStorage.setItem('theme', theme)
  updateTheme()
}

function updateTheme() {
  const theme = currentTheme.value
  document.documentElement.classList.remove('theme-default', 'theme-green', 'theme-pink')
  document.documentElement.classList.add(`theme-${theme}`)
  document.documentElement.setAttribute('data-theme', theme)
}

function handleUserCommand(command) {
  if (command === 'logout') {
    logout()
  }
}

async function logout() {
  try {
    await logoutApi()
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    ElMessage.success('已退出登录')
    router.push('/login')
  } catch (error) {
    ElMessage.error('退出登录失败')
    console.error('Error logging out:', error)
  }
}

function initUserInfo() {
  const userInfo = getUserInfo()
  if (userInfo) {
    currentUser.value = {
      username: userInfo.username || '',
      role: userInfo.role || ''
    }
  }
}

onMounted(() => {
  const savedTheme = localStorage.getItem('theme')
  if (savedTheme) {
    currentTheme.value = savedTheme
  }
  document.documentElement.classList.remove('theme-default', 'theme-green', 'theme-pink')
  document.documentElement.classList.add(`theme-${currentTheme.value}`)
  document.documentElement.setAttribute('data-theme', currentTheme.value)
  updateTheme()
  initUserInfo()
})
</script>

<style scoped>
.app-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.app-header {
  background-color: var(--card-bg);
  box-shadow: var(--shadow-base);
  position: sticky;
  top: 0;
  z-index: 1000;
  border-bottom: 1px solid var(--border-color-lighter);
}

.header-container {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  padding: 0 var(--spacing-xl);
  height: 64px;
  gap: 24px;
}

.header-left {
  flex-shrink: 0;
}

.logo {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-size: 20px;
  font-weight: 600;
  color: var(--primary-color);
  text-decoration: none;
  transition: all var(--transition-base);
  flex-shrink: 0;
}

.logo:hover {
  opacity: 0.85;
  transform: translateY(-1px);
}

.logo .el-icon {
  font-size: 24px;
}

.header-nav {
  display: flex;
  gap: var(--spacing-xs);
  flex: 1;
  overflow-x: auto;
  padding: 4px 0;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 16px;
  color: var(--text-color-regular);
  text-decoration: none;
  font-size: var(--font-body);
  font-weight: 500;
  border-radius: var(--radius-base);
  transition: all var(--transition-fast);
  white-space: nowrap;
  position: relative;
}

.nav-item:hover {
  background-color: var(--bg-color-page);
  color: var(--primary-color);
}

.nav-item.active {
  background-color: var(--primary-color);
  color: #fff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.nav-item:focus {
  outline: 2px solid var(--primary-color);
  outline-offset: 2px;
}

.nav-item .el-icon {
  font-size: 18px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: var(--spacing-base);
  flex-shrink: 0;
}

.theme-dropdown {
  cursor: pointer;
}

.header-icon-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: var(--radius-base);
  transition: all var(--transition-fast);
  color: var(--text-color-secondary);
  font-size: 18px;
}

.header-icon-btn:hover {
  background-color: var(--bg-color-page);
  color: var(--primary-color);
  transform: rotate(15deg);
}

.user-info {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: 6px 12px;
  border-radius: var(--radius-base);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: 1px solid transparent;
}

.user-info:hover {
  background-color: var(--bg-color-page);
  border-color: var(--border-color-lighter);
}

.user-avatar {
  background: linear-gradient(135deg, var(--primary-color), var(--primary-light));
  color: #fff;
  font-weight: 600;
  font-size: 12px;
}

.username {
  font-size: var(--font-body);
  color: var(--text-color-primary);
  font-weight: 500;
}

.role-tag {
  font-size: var(--font-small);
  padding: 2px 8px;
}

.app-main {
  flex: 1;
  background-color: var(--bg-color);
}
</style>

<style>
/* CSS 变量已在 App.vue 中统一管理 */
</style>
