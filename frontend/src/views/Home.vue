<template>
  <div class="home-container">
    <el-container>
      <el-header class="header">
        <div class="logo-area">
          <el-icon :size="28" color="#409EFF"><Document /></el-icon>
          <span class="title">题库管理系统</span>
        </div>
        <div class="user-area">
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
      <el-main class="main">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <div class="stat-content">
                <el-icon class="stat-icon" :size="40" color="#409EFF"><DataLine /></el-icon>
                <div class="stat-info">
                  <div class="stat-number">128</div>
                  <div class="stat-label">题目总数</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <div class="stat-content">
                <el-icon class="stat-icon" :size="40" color="#67C23A"><Folder /></el-icon>
                <div class="stat-info">
                  <div class="stat-number">15</div>
                  <div class="stat-label">题库分类</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <div class="stat-content">
                <el-icon class="stat-icon" :size="40" color="#E6A23C"><User /></el-icon>
                <div class="stat-info">
                  <div class="stat-number">56</div>
                  <div class="stat-label">用户数量</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="stat-card" shadow="hover">
              <div class="stat-content">
                <el-icon class="stat-icon" :size="40" color="#F56C6C"><TrendCharts /></el-icon>
                <div class="stat-info">
                  <div class="stat-number">98%</div>
                  <div class="stat-label">通过率</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="16">
            <el-card shadow="hover">
              <template #header>
                <span class="card-title">欢迎使用题库管理系统</span>
              </template>
              <div class="welcome-content">
                <el-empty description="暂无数据">
                  <el-button type="primary" @click="$message.info('功能开发中...')">
                    开始使用
                  </el-button>
                </el-empty>
              </div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover">
              <template #header>
                <span class="card-title">快捷操作</span>
              </template>
              <div class="quick-actions">
                <div class="action-item" @click="$message.info('功能开发中...')">
                  <el-icon :size="32" color="#409EFF"><Plus /></el-icon>
                  <span>添加题目</span>
                </div>
                <div class="action-item" @click="$message.info('功能开发中...')">
                  <el-icon :size="32" color="#67C23A"><Upload /></el-icon>
                  <span>批量导入</span>
                </div>
                <div class="action-item" @click="$message.info('功能开发中...')">
                  <el-icon :size="32" color="#E6A23C"><Download /></el-icon>
                  <span>导出题库</span>
                </div>
                <div class="action-item" @click="$message.info('功能开发中...')">
                  <el-icon :size="32" color="#909399"><Setting /></el-icon>
                  <span>系统设置</span>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Document, UserFilled, ArrowDown, DataLine, Folder, User, 
  TrendCharts, Plus, Upload, Download, Setting 
} from '@element-plus/icons-vue'
import { getUserInfo, logout } from '@/api/auth'

const router = useRouter()

const userInfo = reactive({
  id: null,
  username: '',
  nickname: '',
  phone: '',
  avatar: ''
})

const fetchUserInfo = async () => {
  try {
    const res = await getUserInfo()
    Object.assign(userInfo, res.data)
  } catch (error) {
    const cachedUserInfo = localStorage.getItem('userInfo')
    if (cachedUserInfo) {
      Object.assign(userInfo, JSON.parse(cachedUserInfo))
    }
  }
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

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background: #f5f7fa;
}

.header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 30px;
  height: 60px;
}

.logo-area {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-area .title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.user-area {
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

.main {
  padding: 20px;
}

.stat-card {
  border-radius: 12px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  padding: 8px;
  border-radius: 8px;
  background: #f5f7fa;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-number {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 6px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.welcome-content {
  min-height: 300px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 24px 12px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #ebeef5;
}

.action-item:hover {
  background: #f5f7fa;
  border-color: #409eff;
  transform: translateY(-2px);
}

.action-item span {
  font-size: 14px;
  color: #606266;
}

@media (max-width: 768px) {
  .header {
    padding: 0 15px;
  }

  .main {
    padding: 15px;
  }

  .quick-actions {
    grid-template-columns: 1fr;
  }
}
</style>
