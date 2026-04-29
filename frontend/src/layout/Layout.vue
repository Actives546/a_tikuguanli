<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <div class="logo" @click="goHome">
        <el-icon :size="28" color="#fff">
          <Document />
        </el-icon>
        <span v-show="!isCollapse" class="logo-text">题库管理系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        :router="true"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        class="sidebar-menu"
      >
        <template v-for="menu in filteredMenus" :key="menu.id">
          <el-sub-menu v-if="menu.children && menu.children.length > 0" :index="menu.path">
            <template #title>
              <el-icon><component :is="getIconComponent(menu.icon)" /></el-icon>
              <span>{{ menu.name }}</span>
            </template>
            <el-menu-item
              v-for="child in menu.children"
              :key="child.id"
              :index="child.path"
            >
              <el-icon><component :is="getIconComponent(child.icon)" /></el-icon>
              <template #title>{{ child.name }}</template>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="menu.path">
            <el-icon><component :is="getIconComponent(menu.icon)" /></el-icon>
            <template #title>{{ menu.name }}</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    <el-container class="layout-main-container">
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon
            class="collapse-btn"
            :class="{ 'is-active': isCollapse }"
            @click="toggleCollapse"
          >
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
              {{ item.name }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" icon="UserFilled" />
              <span class="username">{{ userInfo.nickname || userInfo.username }}</span>
              <el-icon class="arrow-icon"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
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
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Document, Fold, Expand, ArrowDown, UserFilled,
  HomeFilled, Menu, Setting, User, Avatar, List, Folder, Tickets,
  Lock, Unlock, View, EditPen, DeleteFilled, PlusFilled, SearchFilled,
  Search, Plus, Refresh, Edit, Delete, FolderOpened, Operation,
  Download, Upload, RefreshRight, Share, Link, Star, Heart,
  Message, Bell, WarnCircle, CircleCheck, CircleClose, InfoFilled,
  ArrowRight, ArrowLeft, ArrowUp, Connection, Coin, Monitor, Tools,
  DataAnalysis, OfficeBuilding
} from '@element-plus/icons-vue'
import { getUserInfo, logout } from '@/api/auth'
import { getUserMenus } from '@/api/menu'

const iconMap = {
  Document, Fold, Expand, ArrowDown, UserFilled,
  HomeFilled, Menu, Setting, User, Avatar, List, Folder, Tickets,
  Lock, Unlock, View, EditPen, DeleteFilled, PlusFilled, SearchFilled,
  Search, Plus, Refresh, Edit, Delete, FolderOpened, Operation,
  Download, Upload, RefreshRight, Share, Link, Star, Heart,
  Message, Bell, WarnCircle, CircleCheck, CircleClose, InfoFilled,
  ArrowRight, ArrowLeft, ArrowUp, Connection, Coin, Monitor, Tools,
  DataAnalysis, OfficeBuilding
}

const getIconComponent = (iconName) => {
  if (!iconName) return Menu
  return iconMap[iconName] || Menu
}

const router = useRouter()
const route = useRoute()

const isCollapse = ref(false)
const userInfo = ref({
  id: null,
  username: '',
  nickname: '',
  roles: [],
  permissions: []
})
const menus = ref([])
const breadcrumbs = ref([])

const activeMenu = computed(() => {
  return route.path
})

const filteredMenus = computed(() => {
  return filterMenusByPermission(menus.value)
})

const filterMenusByPermission = (menuList) => {
  if (!menuList || menuList.length === 0) return []
  
  return menuList
    .filter(menu => {
      if (menu.status === 0) {
        return false
      }
      if (menu.type === 3) {
        return false
      }
      if (menu.children && menu.children.length > 0) {
        const filteredChildren = filterMenusByPermission(menu.children)
        return filteredChildren.length > 0
      }
      return true
    })
    .map(menu => {
      if (menu.children && menu.children.length > 0) {
        return {
          ...menu,
          children: filterMenusByPermission(menu.children)
        }
      }
      return menu
    })
}

const fetchUserInfo = async () => {
  try {
    const cachedUserInfo = localStorage.getItem('userInfo')
    if (cachedUserInfo) {
      userInfo.value = JSON.parse(cachedUserInfo)
    }
    const res = await getUserInfo()
    userInfo.value = res.data
    localStorage.setItem('userInfo', JSON.stringify(res.data))
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

const fetchMenus = async () => {
  try {
    const res = await getUserMenus()
    menus.value = res.data || []
  } catch (error) {
    console.error('获取菜单失败:', error)
  }
}

const generateBreadcrumbs = () => {
  const crumbs = [{ name: '首页', path: '/home' }]
  const currentPath = route.path
  
  const findBreadcrumbs = (menuList, parentPath = '') => {
    for (const menu of menuList) {
      if (menu.path === currentPath) {
        if (parentPath) {
          const parentMenu = menus.value.find(m => m.path === parentPath || 
            (m.children && m.children.some(c => c.path === currentPath)))
          if (parentMenu && parentMenu.path !== '/home') {
            crumbs.push({ name: parentMenu.name, path: parentMenu.path })
          }
        }
        if (menu.path !== '/home') {
          crumbs.push({ name: menu.name, path: menu.path })
        }
        return true
      }
      if (menu.children && menu.children.length > 0) {
        if (findBreadcrumbs(menu.children, menu.path)) {
          return true
        }
      }
    }
    return false
  }
  
  findBreadcrumbs(menus.value)
  breadcrumbs.value = crumbs
}

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const goHome = () => {
  router.push('/home')
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await logout()
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    ElMessage.success('已退出登录')
    router.push('/login')
  } catch (error) {
    if (error !== 'cancel') {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push('/login')
    }
  }
}

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      ElMessage.info('个人中心功能开发中...')
      break
    case 'logout':
      handleLogout()
      break
  }
}

watch(() => route.path, () => {
  generateBreadcrumbs()
})

onMounted(() => {
  fetchUserInfo()
  fetchMenus()
  generateBreadcrumbs()
})
</script>

<style scoped>
.layout-container {
  height: 100%;
}

.layout-aside {
  background-color: #304156;
  transition: width 0.3s;
  overflow-x: hidden;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #2b3a4a;
  cursor: pointer;
  transition: all 0.3s;
}

.logo:hover {
  background-color: #263443;
}

.logo-text {
  margin-left: 12px;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  white-space: nowrap;
}

.sidebar-menu {
  border-right: none;
  height: calc(100vh - 60px);
}

.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background-color: #263443 !important;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background-color: #263443 !important;
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background-color: #409EFF !important;
  color: #fff !important;
}

.layout-main-container {
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
}

.layout-header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  height: 60px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.collapse-btn {
  font-size: 28px;
  cursor: pointer;
  padding: 12px;
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  transition: all 0.3s;
  color: #606266;
}

.collapse-btn:hover {
  background-color: #f5f7fa;
  color: #409EFF;
}

.collapse-btn.is-active {
  color: #409EFF;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 8px;
  transition: background 0.3s;
}

.user-info:hover {
  background: #f5f7fa;
}

.username {
  font-size: 14px;
  color: #606266;
}

.arrow-icon {
  font-size: 12px;
  color: #909399;
}

.layout-main {
  padding: 20px;
  min-height: calc(100vh - 60px);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
