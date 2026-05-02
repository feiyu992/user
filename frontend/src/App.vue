<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script setup>
import { onMounted } from 'vue'

function updateTheme() {
  const savedTheme = localStorage.getItem('theme') || 'default'
  document.documentElement.classList.remove('theme-default', 'theme-green', 'theme-pink')
  document.documentElement.classList.add(`theme-${savedTheme}`)
  document.documentElement.setAttribute('data-theme', savedTheme)
}

onMounted(() => {
  updateTheme()
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'PingFang SC', 'Microsoft YaHei', sans-serif;
  background-color: var(--bg-color);
  min-height: 100vh;
  color: var(--text-color);
  line-height: 1.6;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

/* 全局链接样式 */
a {
  color: var(--primary-color);
  text-decoration: none;
  transition: color var(--transition-fast);
}

a:hover {
  color: var(--primary-light);
}

html {
  font-size: 14px;
}

/* vue-pure-admin 风格 CSS 变量 */
:root {
  /* 字体层级 */
  --font-h1: 32px;
  --font-h2: 24px;
  --font-h3: 20px;
  --font-body: 14px;
  --font-small: 12px;
  --font-large: 16px;
  
  /* 主题颜色 - 主色系 */
  --primary-color: #409eff;
  --primary-light: #66b1ff;
  --primary-dark: #337ecc;
  --success-color: #67c23a;
  --warning-color: #e6a23c;
  --danger-color: #f56c6c;
  --info-color: #909399;
  
  /* 文字颜色 */
  --text-color: #303133;
  --text-color-primary: #303133;
  --text-color-regular: #606266;
  --text-color-secondary: #909399;
  --text-color-placeholder: #c0c4cc;
  
  /* 边框和分割 */
  --border-color: #dcdfe6;
  --border-color-light: #e4e7ed;
  --border-color-lighter: #ebeef5;
  --border-color-extra-light: #f2f6fc;
  
  /* 背景颜色 */
  --bg-color: #e6f7ff;
  --bg-color-page: #e6f7ff;
  --bg-color-light: #f0f9ff;
  --card-bg: #ffffff;
  
  /* 间距系统 */
  --spacing-xs: 4px;
  --spacing-sm: 8px;
  --spacing-md: 12px;
  --spacing-base: 16px;
  --spacing-lg: 20px;
  --spacing-xl: 24px;
  --spacing-xxl: 32px;
  
  /* 圆角系统 */
  --radius-sm: 4px;
  --radius-base: 8px;
  --radius-lg: 12px;
  --radius-xl: 16px;
  --radius-round: 50%;
  
  /* 阴影系统 */
  --shadow-sm: 0 2px 4px rgba(0, 0, 0, 0.06);
  --shadow-base: 0 2px 12px rgba(0, 0, 0, 0.08);
  --shadow-lg: 0 4px 16px rgba(0, 0, 0, 0.1);
  --shadow-xl: 0 8px 24px rgba(0, 0, 0, 0.12);
  
  /* 动画 */
  --transition-fast: 0.15s ease;
  --transition-base: 0.3s ease;
  --transition-slow: 0.5s ease;
}

/* 全局滚动条样式 - vue-pure-admin 风格 */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-track {
  background: var(--bg-color-page);
  border-radius: 3px;
}

::-webkit-scrollbar-thumb {
  background: var(--border-color);
  border-radius: 3px;
  transition: background var(--transition-fast);
}

::-webkit-scrollbar-thumb:hover {
  background: var(--text-color-secondary);
}

/* Element Plus 全局覆盖样式 */
.el-button {
  border-radius: var(--radius-base) !important;
  font-weight: 500 !important;
  transition: all var(--transition-fast) !important;
}

.el-button:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-sm);
}

.el-input__wrapper {
  border-radius: var(--radius-base) !important;
  transition: all var(--transition-fast) !important;
}

.el-input__wrapper:hover {
  box-shadow: 0 0 0 1px var(--primary-color) !important;
}

.el-input__wrapper.is-focus {
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2) !important;
}

.el-select .el-input__wrapper {
  border-radius: var(--radius-base) !important;
}

.el-textarea__inner {
  border-radius: var(--radius-base) !important;
}

.el-card {
  border-radius: var(--radius-lg) !important;
  border: none !important;
  box-shadow: var(--shadow-base) !important;
}

.el-dialog {
  border-radius: var(--radius-lg) !important;
}

.el-dialog__header {
  padding: var(--spacing-lg) var(--spacing-xl) !important;
  border-bottom: 1px solid var(--border-color-lighter);
  margin-right: 0 !important;
}

.el-dialog__body {
  padding: var(--spacing-xl) !important;
}

.el-dialog__footer {
  padding: var(--spacing-base) var(--spacing-xl) !important;
  border-top: 1px solid var(--border-color-lighter);
}

.el-table {
  border-radius: var(--radius-lg) !important;
  overflow: hidden;
}

.el-table th.el-table__cell {
  background-color: var(--bg-color-page) !important;
  font-weight: 600 !important;
  color: var(--text-color-primary) !important;
}

.el-table tr:hover > td.el-table__cell {
  background-color: var(--bg-color-page) !important;
}

.el-pagination {
  justify-content: flex-end;
}

.el-pagination button,
.el-pagination li {
  border-radius: var(--radius-base) !important;
}

.el-tag {
  border-radius: var(--radius-sm) !important;
}

.el-dropdown-menu {
  border-radius: var(--radius-base) !important;
  box-shadow: var(--shadow-lg) !important;
  border: none !important;
  padding: var(--spacing-xs) 0 !important;
}

.el-dropdown-menu__item {
  padding: 8px 16px !important;
  border-radius: var(--radius-sm) !important;
  margin: 2px 8px !important;
}

.el-dropdown-menu__item:hover {
  background-color: var(--bg-color-page) !important;
  color: var(--primary-color) !important;
}

.el-tabs__item {
  font-weight: 500 !important;
}

.el-tabs__item.is-active {
  color: var(--primary-color) !important;
}

.el-tabs__active-bar {
  background-color: var(--primary-color) !important;
}

.el-tabs__nav-wrap::after {
  height: 1px !important;
}

.el-form-item__label {
  font-weight: 500 !important;
  color: var(--text-color-regular) !important;
}

.el-pagination {
  --el-pagination-button-bg-color: var(--card-bg);
  --el-pagination-hover-color: var(--primary-color);
}

.theme-green {
  --primary-color: #52c41a;
  --primary-light: #73d13d;
  --primary-dark: #389e0d;
  --success-color: #13c2c2;
  --warning-color: #faad14;
  --danger-color: #f5222d;
  --info-color: #52c41a;
  --text-color: #333;
  --text-color-primary: #333;
  --text-color-regular: #555;
  --text-color-secondary: #666;
  --text-color-placeholder: #999;
  --border-color: #b7eb8f;
  --border-color-light: #d9f7be;
  --border-color-lighter: #e6f7ff;
  --border-color-extra-light: #f6ffed;
  --bg-color: #f6ffed;
  --bg-color-page: #f6ffed;
  --bg-color-light: #fafff0;
  --card-bg: #fff;
}

.theme-pink {
  --primary-color: #eb2f96;
  --primary-light: #f06292;
  --primary-dark: #c41d7f;
  --success-color: #52c41a;
  --warning-color: #faad14;
  --danger-color: #f5222d;
  --info-color: #eb2f96;
  --text-color: #333;
  --text-color-primary: #333;
  --text-color-regular: #555;
  --text-color-secondary: #666;
  --text-color-placeholder: #999;
  --border-color: #ffadd2;
  --border-color-light: #ffd6e7;
  --border-color-lighter: #fff0f6;
  --border-color-extra-light: #fff1f8;
  --bg-color: #fff0f6;
  --bg-color-page: #fff0f6;
  --bg-color-light: #fff1f8;
  --card-bg: #fff;
}

/* ElMessage 居中样式 */
.el-message {
  top: 50% !important;
  left: 50% !important;
  transform: translate(-50%, -50%) !important;
  margin: 0 !important;
  min-width: 300px !important;
  padding: 15px 20px !important;
  border-radius: 8px !important;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15) !important;
  z-index: 9999 !important;
}
</style>
