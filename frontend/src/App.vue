<template>
  <div id="app">
    <el-container class="app-container">
      <el-header class="app-header">
        <div class="header-content">
          <div class="logo" @click="$router.push('/')">
            <el-icon size="32"><Auction /></el-icon>
            <span class="logo-text">在线拍卖平台</span>
          </div>
          <el-menu
            :default-active="activeMenu"
            class="header-menu"
            mode="horizontal"
            :router="true"
          >
            <el-menu-item index="/">
              <el-icon><House /></el-icon>
              <span>首页</span>
            </el-menu-item>
            <el-sub-menu index="auctions">
              <template #title>
                <el-icon><ShoppingCart /></el-icon>
                <span>拍卖大厅</span>
              </template>
              <el-menu-item index="/auctions/ongoing">
                <el-icon><Timer /></el-icon>
                <span>正在拍卖</span>
              </el-menu-item>
              <el-menu-item index="/auctions/upcoming">
                <el-icon><Calendar /></el-icon>
                <span>即将开始</span>
              </el-menu-item>
              <el-menu-item index="/auctions/ended">
                <el-icon><Clock /></el-icon>
                <span>已结束</span>
              </el-menu-item>
            </el-sub-menu>
            <el-menu-item index="/admin/items">
              <el-icon><Document /></el-icon>
              <span>拍品管理</span>
            </el-menu-item>
            <el-menu-item index="/orders">
              <el-icon><List /></el-icon>
              <span>我的订单</span>
            </el-menu-item>
            <el-menu-item index="/bids">
              <el-icon><Money /></el-icon>
              <span>我的竞价</span>
            </el-menu-item>
          </el-menu>
          <div class="user-info">
            <el-dropdown>
              <span class="user-dropdown">
                <el-avatar :size="32" class="user-avatar">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <span class="user-name">{{ currentUser }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item>个人中心</el-dropdown-item>
                  <el-dropdown-item divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </el-header>
      <el-main class="app-main">
        <router-view />
      </el-main>
      <el-footer class="app-footer">
        <p>&copy; 2024 在线拍卖平台 - 助力高效竞拍活动</p>
      </el-footer>
    </el-container>
  </div>
</template>

<script>
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'

export default {
  name: 'App',
  setup() {
    const route = useRoute()
    const currentUser = ref('测试用户')
    
    const activeMenu = computed(() => {
      if (route.path === '/') return '/'
      if (route.path.startsWith('/auctions')) return 'auctions'
      return route.path
    })
    
    return {
      currentUser,
      activeMenu
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

#app {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.app-container {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.app-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 0;
  height: auto;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 60px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  color: white;
  cursor: pointer;
}

.logo-text {
  font-size: 20px;
  font-weight: bold;
}

.header-menu {
  flex: 1;
  margin: 0 30px;
  background: transparent;
  border-bottom: none;
}

.header-menu .el-menu-item,
.header-menu .el-sub-menu__title {
  color: rgba(255, 255, 255, 0.9);
  border-bottom: none;
  height: 60px;
  line-height: 60px;
}

.header-menu .el-menu-item:hover,
.header-menu .el-sub-menu__title:hover {
  background: rgba(255, 255, 255, 0.1);
}

.header-menu .el-menu-item.is-active {
  color: white;
  background: rgba(255, 255, 255, 0.2);
}

.user-info {
  color: white;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.user-avatar {
  background: rgba(255, 255, 255, 0.2);
}

.user-name {
  font-size: 14px;
}

.app-main {
  background: #f5f7fa;
  padding: 20px;
  flex: 1;
}

.app-footer {
  background: #303133;
  color: #909399;
  text-align: center;
  padding: 20px;
  font-size: 14px;
}
</style>
