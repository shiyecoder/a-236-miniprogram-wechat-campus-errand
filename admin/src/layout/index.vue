<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <div class="logo">
        <span v-if="!isCollapse">校园跑腿</span>
        <span v-else>跑腿</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :unique-opened="true"
        router
        background-color="#001529"
        text-color="rgba(255,255,255,0.85)"
        active-text-color="#1890ff"
      >
        <template v-for="item in menuTree" :key="item.id">
          <el-sub-menu v-if="item.children && item.children.length" :index="String(item.id)">
            <template #title>
              <el-icon><component :is="getIcon(item.icon)" /></el-icon>
              <span>{{ item.menuName }}</span>
            </template>
            <el-menu-item
              v-for="child in item.children"
              :key="child.id"
              :index="getMenuPath(item, child)"
            >
              <el-icon><component :is="getIcon(child.icon)" /></el-icon>
              <span>{{ child.menuName }}</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="getMenuPath(null, item)">
            <el-icon><component :is="getIcon(item.icon)" /></el-icon>
            <span>{{ item.menuName }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    <el-container class="main-container">
      <el-header class="layout-header">
        <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
          <Fold v-if="!isCollapse" />
          <Expand v-else />
        </el-icon>
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="36" :src="avatarUrl">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span class="username">{{ userStore.userInfo.nickname || userStore.userInfo.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="layout-main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)
const menuTree = ref([])

const activeMenu = computed(() => route.path)

// 头像URL - 上传后同步显示
const avatarUrl = computed(() => {
  const avatar = userStore.userInfo?.avatar
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return (window.location.port === '5179' ? 'http://localhost:8085' : '') + avatar
})

const iconMap = {
  'el-icon-s-home': 'HomeFilled',
  'el-icon-user': 'User',
  'el-icon-s-custom': 'UserFilled',
  'el-icon-menu': 'Menu',
  'el-icon-document': 'Document',
  'el-icon-shopping-cart-full': 'ShoppingCart',
  'el-icon-chat-dot-round': 'ChatDotRound',
  'el-icon-data-analysis': 'DataAnalysis'
}
const getIcon = (icon) => iconMap[icon] || 'Document'

const getMenuPath = (parent, menu) => {
  const p = parent ? (parent.path || '').replace(/^\//, '') : ''
  const path = (menu.path || '').replace(/^\//, '')
  if (path === 'index') return '/' + (p || 'dashboard')
  const full = p ? p + '/' + path : path
  return '/' + full
}

const loadMenus = async () => {
  const res = await request.get('/menu/tree')
  menuTree.value = res.data || []
}

const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (cmd === 'profile') {
    router.push('/profile')
  }
}

onMounted(() => {
  loadMenus()
  userStore.fetchUserInfo()
})
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
}
.layout-aside {
  background: #001529;
  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 18px;
    font-weight: 600;
  }
  .el-menu {
    border-right: none;
  }
}
.layout-header {
  display: flex;
  align-items: center;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
  .collapse-btn {
    font-size: 20px;
    cursor: pointer;
    margin-right: 20px;
  }
  .header-right {
    margin-left: auto;
  }
  .user-info {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
    .username {
      font-size: 14px;
    }
  }
}
.layout-main {
  background: #f0f2f5;
  padding: 0;
  overflow: auto;
}
.fade-enter-active, .fade-leave-active {
  transition: opacity 0.2s;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}
</style>
