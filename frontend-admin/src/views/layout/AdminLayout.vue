<template>
  <el-container class="admin-layout">
    <el-aside :width="isCollapse ? '64px' : '200px'" class="sidebar">
      <div class="logo">
        <span v-if="!isCollapse">报修管理</span>
        <span v-else>报</span>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :router="true"
        class="sidebar-menu"
        background-color="#2B2B2B"
        text-color="#B0B0B0"
        active-text-color="#917FB3"
      >
        <template v-if="isAdmin">
          <el-menu-item index="/dashboard">
            <el-icon><DataAnalysis /></el-icon>
            <span>工作台</span>
          </el-menu-item>
          <el-menu-item index="/orders">
            <el-icon><Document /></el-icon>
            <span>报修管理</span>
          </el-menu-item>
          <el-menu-item index="/orders/assign">
            <el-icon><SetUp /></el-icon>
            <span>派单处理</span>
          </el-menu-item>
          <el-menu-item index="/orders/tracking">
            <el-icon><Compass /></el-icon>
            <span>进度跟踪</span>
          </el-menu-item>
          <el-menu-item index="/evaluation/statistics">
            <el-icon><TrendCharts /></el-icon>
            <span>评价统计</span>
          </el-menu-item>
          <el-sub-menu index="system">
            <template #title>
              <el-icon><Setting /></el-icon>
              <span>系统管理</span>
            </template>
            <el-menu-item index="/system/users">用户管理</el-menu-item>
            <el-menu-item index="/system/announcements">公告管理</el-menu-item>
            <el-menu-item index="/system/logs">操作日志</el-menu-item>
          </el-sub-menu>
        </template>
        
        <template v-else>
          <el-menu-item index="/dashboard">
            <el-icon><DataAnalysis /></el-icon>
            <span>工作台</span>
          </el-menu-item>
          <el-menu-item index="/technician/orders">
            <el-icon><Document /></el-icon>
            <span>工单接收</span>
          </el-menu-item>
          <el-menu-item index="/technician/profile">
            <el-icon><User /></el-icon>
            <span>个人中心</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentTitle">{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" class="avatar">
                {{ userStore.user?.realName?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="name">{{ userStore.user?.realName }}</span>
              <el-tag size="small" type="info">{{ roleLabel }}</el-tag>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  DataAnalysis, Document, SetUp, Compass, TrendCharts,
  Setting, User, Fold, Expand, Warning
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const isCollapse = ref(false)

const isAdmin = computed(() => userStore.user?.role === 'ADMIN')
const roleLabel = computed(() => isAdmin.value ? '管理员' : '维修人员')
const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta.title as string)

const handleCommand = (command: string) => {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped lang="scss">
.admin-layout {
  height: 100vh;
}

.sidebar {
  background: #2B2B2B;
  transition: width 0.3s;
  overflow: hidden;
  
  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 18px;
    font-weight: 600;
    border-bottom: 1px solid #3a3a3a;
  }
  
  .sidebar-menu {
    border-right: none;
    
    :deep(.el-menu-item.is-active) {
      background: rgba(145, 127, 179, 0.15);
    }
  }
}

.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  
  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .collapse-btn {
      font-size: 20px;
      cursor: pointer;
      color: var(--color-text-secondary);
      
      &:hover {
        color: var(--color-primary);
      }
    }
  }
  
  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      
      .avatar {
        background: var(--color-primary);
        color: #fff;
      }
      
      .name {
        color: var(--color-text-primary);
      }
    }
  }
}

.main-content {
  background: var(--color-bg-main);
  padding: 20px;
  overflow-y: auto;
  height: calc(100vh - 60px);
}

/* 移动端适配 */
@media screen and (max-width: 768px) {
  .sidebar {
    position: fixed;
    left: 0;
    top: 0;
    z-index: 1000;
    height: 100vh;
  }
  
  .header {
    padding: 0 12px;
    
    .header-left {
      gap: 8px;
      
      :deep(.el-breadcrumb) {
        display: none;
      }
    }
    
    .header-right {
      .user-info {
        .name {
          display: none;
        }
        
        .el-tag {
          display: none;
        }
      }
    }
  }
  
  .main-content {
    padding: 12px;
  }
}
</style>
