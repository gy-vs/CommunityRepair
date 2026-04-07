<template>
  <div class="main-layout">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-left">
        <h1>社区报修系统</h1>
      </div>
      <div class="header-right">
        <span class="user-name">{{ userStore.user?.realName }}</span>
        <el-button text @click="handleLogout">退出</el-button>
      </div>
    </header>
    
    <!-- 主内容区 -->
    <main class="main-content">
      <router-view />
    </main>
    
    <!-- 底部导航 -->
    <nav class="bottom-nav">
      <router-link to="/home" class="nav-item" :class="{ active: $route.path === '/home' }">
        <el-icon><HomeFilled /></el-icon>
        <span>首页</span>
      </router-link>
      <router-link to="/repair/submit" class="nav-item" :class="{ active: $route.path === '/repair/submit' }">
        <el-icon><EditPen /></el-icon>
        <span>报修</span>
      </router-link>
      <router-link to="/repair/progress" class="nav-item" :class="{ active: $route.path === '/repair/progress' }">
        <el-icon><Document /></el-icon>
        <span>进度</span>
      </router-link>
      <router-link to="/profile" class="nav-item" :class="{ active: $route.path === '/profile' }">
        <el-icon><User /></el-icon>
        <span>我的</span>
      </router-link>
    </nav>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { HomeFilled, EditPen, Document, User } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    router.push('/login')
  }).catch(() => {})
}
</script>

<style scoped lang="scss">
.main-layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: var(--color-bg-main);
}

.header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 50px;
  background: var(--color-bg-card);
  border-bottom: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 var(--spacing-md);
  z-index: 100;
  
  h1 {
    font-size: 16px;
    color: var(--color-primary);
    margin: 0;
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: var(--spacing-sm);
    
    .user-name {
      color: var(--color-text-secondary);
      font-size: 14px;
    }
  }
}

.main-content {
  flex: 1;
  padding: 50px 0 60px;
  overflow-y: auto;
}

.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 60px;
  background: var(--color-bg-card);
  border-top: 1px solid var(--color-border);
  display: flex;
  z-index: 100;
  
  .nav-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    text-decoration: none;
    color: var(--color-text-secondary);
    font-size: 12px;
    transition: color 0.2s;
    
    .el-icon {
      font-size: 22px;
      margin-bottom: 2px;
    }
    
    &.active {
      color: var(--color-primary);
    }
  }
}
</style>
