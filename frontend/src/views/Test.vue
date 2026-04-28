<template>
  <el-container class="test-container">
    <el-header class="header">
      <h1>题库管理系统 - 测试页面</h1>
    </el-header>
    <el-main class="main">
      <el-card class="card">
        <template #header>
          <div class="card-header">
            <span>后端接口测试</span>
          </div>
        </template>
        
        <el-tabs v-model="activeTab">
          <el-tab-pane label="Hello接口" name="hello">
            <div class="test-section">
              <p class="description">测试简单的GET接口，返回欢迎信息</p>
              <el-button type="primary" @click="testHello">调用接口</el-button>
              <el-divider />
              <div v-if="helloResult" class="result-box">
                <h4>返回结果：</h4>
                <pre>{{ JSON.stringify(helloResult, null, 2) }}</pre>
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="Info接口" name="info">
            <div class="test-section">
              <p class="description">测试GET接口，返回系统信息</p>
              <el-button type="primary" @click="testInfo">调用接口</el-button>
              <el-divider />
              <div v-if="infoResult" class="result-box">
                <h4>返回结果：</h4>
                <pre>{{ JSON.stringify(infoResult, null, 2) }}</pre>
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="Echo接口" name="echo">
            <div class="test-section">
              <p class="description">测试POST接口，回传发送的数据</p>
              <el-form :model="echoForm" label-width="80px" class="echo-form">
                <el-form-item label="名称">
                  <el-input v-model="echoForm.name" placeholder="请输入名称" />
                </el-form-item>
                <el-form-item label="描述">
                  <el-input v-model="echoForm.description" type="textarea" :rows="3" placeholder="请输入描述" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="testEcho">调用接口</el-button>
                </el-form-item>
              </el-form>
              <el-divider />
              <div v-if="echoResult" class="result-box">
                <h4>返回结果：</h4>
                <pre>{{ JSON.stringify(echoResult, null, 2) }}</pre>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref } from 'vue'
import request from '@/utils/request'

const activeTab = ref('hello')
const helloResult = ref(null)
const infoResult = ref(null)
const echoResult = ref(null)
const echoForm = ref({
  name: '测试数据',
  description: '这是一个测试描述'
})

const testHello = async () => {
  try {
    const res = await request.get('/test/hello')
    helloResult.value = res
  } catch (error) {
    console.error('Hello接口调用失败:', error)
  }
}

const testInfo = async () => {
  try {
    const res = await request.get('/test/info')
    infoResult.value = res
  } catch (error) {
    console.error('Info接口调用失败:', error)
  }
}

const testEcho = async () => {
  try {
    const res = await request.post('/test/echo', echoForm.value)
    echoResult.value = res
  } catch (error) {
    console.error('Echo接口调用失败:', error)
  }
}
</script>

<style scoped>
.test-container {
  height: 100%;
  background-color: #f5f7fa;
}

.header {
  background-color: #409eff;
  color: white;
  display: flex;
  align-items: center;
  padding: 0 20px;
}

.header h1 {
  margin: 0;
  font-size: 24px;
}

.main {
  padding: 20px;
}

.card {
  max-width: 900px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.test-section {
  padding: 10px 0;
}

.description {
  color: #606266;
  margin-bottom: 15px;
}

.echo-form {
  max-width: 500px;
}

.result-box {
  background-color: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
}

.result-box h4 {
  margin-top: 0;
  margin-bottom: 10px;
  color: #303133;
}

.result-box pre {
  margin: 0;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 13px;
  line-height: 1.5;
  white-space: pre-wrap;
  word-break: break-all;
  color: #303133;
}
</style>