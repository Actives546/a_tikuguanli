<template>
  <div class="login-container">
    <div class="background-decorations">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
      <div class="circle circle-4"></div>
    </div>

    <div class="login-card">
      <div class="card-header">
        <div class="logo">
          <el-icon :size="40" color="#409EFF"><Document /></el-icon>
        </div>
        <h2 class="title">题库管理系统</h2>
        <p class="subtitle">高效便捷的在线题库管理平台</p>
      </div>

      <el-tabs v-model="activeTab" class="form-tabs" @tab-change="handleTabChange">
        <el-tab-pane label="登录" name="login">
          <div class="login-tabs">
            <div 
              :class="['login-type-tab', { active: loginType === 'account' }]"
              @click="loginType = 'account'"
            >
              账号密码登录
            </div>
            <div 
              :class="['login-type-tab', { active: loginType === 'phone' }]"
              @click="loginType = 'phone'"
            >
              手机号登录
            </div>
          </div>

          <el-form
            ref="accountLoginFormRef"
            :model="accountLoginForm"
            :rules="accountLoginRules"
            class="login-form"
            v-show="loginType === 'account'"
          >
            <el-form-item prop="username">
              <el-input
                v-model="accountLoginForm.username"
                placeholder="请输入用户名"
                prefix-icon="User"
                size="large"
              />
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                v-model="accountLoginForm.password"
                type="password"
                placeholder="请输入密码"
                prefix-icon="Lock"
                show-password
                size="large"
                @keyup.enter="handleAccountLogin"
              />
            </el-form-item>

            <el-form-item prop="captcha" class="captcha-item">
              <el-input
                v-model="accountLoginForm.captcha"
                placeholder="请输入验证码"
                prefix-icon="Picture"
                size="large"
                @keyup.enter="handleAccountLogin"
              />
              <img 
                :src="captchaImage" 
                alt="验证码" 
                class="captcha-image"
                @click="refreshCaptcha"
                title="点击刷新验证码"
              />
            </el-form-item>

            <el-form-item>
              <el-button
                type="primary"
                size="large"
                :loading="accountLoginLoading"
                @click="handleAccountLogin"
                class="submit-btn"
              >
                登 录
              </el-button>
            </el-form-item>
          </el-form>

          <el-form
            ref="phoneLoginFormRef"
            :model="phoneLoginForm"
            :rules="phoneLoginRules"
            class="login-form"
            v-show="loginType === 'phone'"
          >
            <el-form-item prop="phone">
              <el-input
                v-model="phoneLoginForm.phone"
                placeholder="请输入手机号"
                prefix-icon="Phone"
                size="large"
                maxlength="11"
              />
            </el-form-item>

            <el-form-item prop="code" class="sms-code-item">
              <el-input
                v-model="phoneLoginForm.code"
                placeholder="请输入验证码"
                prefix-icon="Key"
                size="large"
                maxlength="6"
                @keyup.enter="handlePhoneLogin"
              />
              <el-button
                type="primary"
                size="large"
                :disabled="smsCountdown > 0 || phoneLoginLoading"
                :loading="smsSending"
                @click="handleSendSmsCode"
                class="sms-btn"
              >
                {{ smsCountdown > 0 ? `${smsCountdown}s` : '获取验证码' }}
              </el-button>
            </el-form-item>

            <el-form-item>
              <el-button
                type="primary"
                size="large"
                :loading="phoneLoginLoading"
                @click="handlePhoneLogin"
                class="submit-btn"
              >
                登 录
              </el-button>
            </el-form-item>
          </el-form>

          <div class="form-footer">
            <span class="switch-text" @click="activeTab = 'register'">
              没有账号？<em>立即注册</em>
            </span>
            <span class="switch-text" @click="showResetDialog = true">
              <em>忘记密码？</em>
            </span>
          </div>
        </el-tab-pane>

        <el-tab-pane label="注册" name="register">
          <el-form
            ref="registerFormRef"
            :model="registerForm"
            :rules="registerRules"
            class="register-form"
          >
            <el-form-item prop="username">
              <el-input
                v-model="registerForm.username"
                placeholder="请输入用户名（3-20个字符）"
                prefix-icon="User"
                size="large"
              />
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="请输入密码（6-20个字符）"
                prefix-icon="Lock"
                show-password
                size="large"
              />
            </el-form-item>

            <el-form-item prop="confirmPassword">
              <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                placeholder="请确认密码"
                prefix-icon="Lock"
                show-password
                size="large"
              />
            </el-form-item>

            <el-form-item prop="phone">
              <el-input
                v-model="registerForm.phone"
                placeholder="请输入手机号"
                prefix-icon="Phone"
                size="large"
                maxlength="11"
              />
            </el-form-item>

            <el-form-item prop="smsCode" class="sms-code-item">
              <el-input
                v-model="registerForm.smsCode"
                placeholder="请输入短信验证码"
                prefix-icon="Key"
                size="large"
                maxlength="6"
              />
              <el-button
                type="primary"
                size="large"
                :disabled="registerSmsCountdown > 0 || registerLoading"
                :loading="registerSmsSending"
                @click="sendRegisterSmsCode"
                class="sms-btn"
              >
                {{ registerSmsCountdown > 0 ? `${registerSmsCountdown}s` : '获取验证码' }}
              </el-button>
            </el-form-item>

            <el-form-item prop="nickname">
              <el-input
                v-model="registerForm.nickname"
                placeholder="请输入昵称"
                prefix-icon="UserFilled"
                size="large"
              />
            </el-form-item>

            <el-form-item>
              <el-button
                type="primary"
                size="large"
                :loading="registerLoading"
                @click="handleRegister"
                class="submit-btn"
              >
                注 册
              </el-button>
            </el-form-item>
          </el-form>

          <div class="form-footer">
            <span class="switch-text" @click="activeTab = 'login'">
              已有账号？<em>立即登录</em>
            </span>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog
      v-model="showResetDialog"
      title="重置密码"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="resetFormRef"
        :model="resetForm"
        :rules="resetRules"
        label-width="100px"
      >
        <el-form-item label="手机号" prop="phone">
          <el-input
            v-model="resetForm.phone"
            placeholder="请输入手机号"
            maxlength="11"
          />
        </el-form-item>

        <el-form-item label="验证码" prop="smsCode">
          <div class="sms-code-row">
            <el-input
              v-model="resetForm.smsCode"
              placeholder="请输入验证码"
              maxlength="6"
            />
            <el-button
              type="primary"
              :disabled="resetSmsCountdown > 0 || resetLoading"
              :loading="resetSmsSending"
              @click="sendResetSmsCode"
            >
              {{ resetSmsCountdown > 0 ? `${resetSmsCountdown}s` : '获取验证码' }}
            </el-button>
          </div>
        </el-form-item>

        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="resetForm.newPassword"
            type="password"
            placeholder="请输入新密码（6-20个字符）"
            show-password
          />
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="resetForm.confirmPassword"
            type="password"
            placeholder="请确认新密码"
            show-password
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showResetDialog = false">取消</el-button>
        <el-button type="primary" :loading="resetLoading" @click="handleResetPassword">
          确认重置
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Document, User, Lock, Picture, Phone, Key, UserFilled } from '@element-plus/icons-vue'
import { getCaptcha, sendSmsCode, login, phoneLogin, register, resetPassword } from '@/api/auth'

const router = useRouter()

const activeTab = ref('login')
const loginType = ref('account')

const captchaImage = ref('')
const captchaKey = ref('')

const accountLoginFormRef = ref(null)
const accountLoginForm = reactive({
  username: '',
  password: '',
  captcha: ''
})

const accountLoginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3-20个字符之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6-20个字符之间', trigger: 'blur' }
  ],
  captcha: [
    { required: true, message: '请输入验证码', trigger: 'blur' }
  ]
}

const phoneLoginFormRef = ref(null)
const phoneLoginForm = reactive({
  phone: '',
  code: ''
})

const phoneLoginRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ]
}

const registerFormRef = ref(null)
const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  phone: '',
  smsCode: '',
  nickname: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次密码输入不一致'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3-20个字符之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6-20个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  smsCode: [
    { required: true, message: '请输入短信验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { max: 20, message: '昵称长度不能超过20个字符', trigger: 'blur' }
  ]
}

const resetFormRef = ref(null)
const showResetDialog = ref(false)
const resetForm = reactive({
  phone: '',
  smsCode: '',
  newPassword: '',
  confirmPassword: ''
})

const validateResetConfirmPassword = (rule, value, callback) => {
  if (value !== resetForm.newPassword) {
    callback(new Error('两次密码输入不一致'))
  } else {
    callback()
  }
}

const resetRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  smsCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6-20个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateResetConfirmPassword, trigger: 'blur' }
  ]
}

const accountLoginLoading = ref(false)
const phoneLoginLoading = ref(false)
const registerLoading = ref(false)
const resetLoading = ref(false)
const smsSending = ref(false)
const registerSmsSending = ref(false)
const resetSmsSending = ref(false)

const smsCountdown = ref(0)
const registerSmsCountdown = ref(0)
const resetSmsCountdown = ref(0)

const refreshCaptcha = async () => {
  try {
    const res = await getCaptcha()
    captchaKey.value = res.data.captchaKey
    captchaImage.value = res.data.captchaImage
  } catch (error) {
    ElMessage.error('获取验证码失败')
  }
}

const startCountdown = (countdownRef, seconds = 60) => {
  countdownRef.value = seconds
  const timer = setInterval(() => {
    countdownRef.value--
    if (countdownRef.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
}

const sendSmsCodeHandler = async (phone, type, sendingRef, countdownRef) => {
  if (!phone) {
    ElMessage.warning('请先输入手机号')
    return
  }

  const phonePattern = /^1[3-9]\d{9}$/
  if (!phonePattern.test(phone)) {
    ElMessage.warning('手机号格式不正确')
    return
  }

  sendingRef.value = true
  try {
    await sendSmsCode(phone, type)
    ElMessage.success('验证码已发送')
    startCountdown(countdownRef)
  } catch (error) {
    // 错误已在拦截器中处理
  } finally {
    sendingRef.value = false
  }
}

const handleSendSmsCode = () => sendSmsCodeHandler(phoneLoginForm.phone, 'login', smsSending, smsCountdown)
const sendRegisterSmsCode = () => sendSmsCodeHandler(registerForm.phone, 'register', registerSmsSending, registerSmsCountdown)
const sendResetSmsCode = () => sendSmsCodeHandler(resetForm.phone, 'reset', resetSmsSending, resetSmsCountdown)

const handleAccountLogin = async () => {
  const valid = await accountLoginFormRef.value.validate().catch(() => false)
  if (!valid) return

  accountLoginLoading.value = true
  try {
    const res = await login({
      username: accountLoginForm.username,
      password: accountLoginForm.password,
      captchaKey: captchaKey.value,
      captcha: accountLoginForm.captcha
    })

    localStorage.setItem('token', res.data.token)
    localStorage.setItem('userInfo', JSON.stringify(res.data.userInfo))
    ElMessage.success('登录成功')
    router.push('/')
  } catch (error) {
    refreshCaptcha()
  } finally {
    accountLoginLoading.value = false
  }
}

const handlePhoneLogin = async () => {
  const valid = await phoneLoginFormRef.value.validate().catch(() => false)
  if (!valid) return

  phoneLoginLoading.value = true
  try {
    const res = await phoneLogin({
      phone: phoneLoginForm.phone,
      code: phoneLoginForm.code
    })

    localStorage.setItem('token', res.data.token)
    localStorage.setItem('userInfo', JSON.stringify(res.data.userInfo))
    ElMessage.success('登录成功')
    router.push('/')
  } catch (error) {
    // 错误已在拦截器中处理
  } finally {
    phoneLoginLoading.value = false
  }
}

const handleRegister = async () => {
  const valid = await registerFormRef.value.validate().catch(() => false)
  if (!valid) return

  registerLoading.value = true
  try {
    await register({
      username: registerForm.username,
      password: registerForm.password,
      confirmPassword: registerForm.confirmPassword,
      phone: registerForm.phone,
      smsCode: registerForm.smsCode,
      nickname: registerForm.nickname
    })

    ElMessage.success('注册成功，请登录')
    activeTab.value = 'login'
    registerFormRef.value.resetFields()
  } catch (error) {
    // 错误已在拦截器中处理
  } finally {
    registerLoading.value = false
  }
}

const handleResetPassword = async () => {
  const valid = await resetFormRef.value.validate().catch(() => false)
  if (!valid) return

  resetLoading.value = true
  try {
    await resetPassword({
      phone: resetForm.phone,
      smsCode: resetForm.smsCode,
      newPassword: resetForm.newPassword,
      confirmPassword: resetForm.confirmPassword
    })

    ElMessage.success('密码重置成功')
    showResetDialog.value = false
    resetFormRef.value.resetFields()
  } catch (error) {
    // 错误已在拦截器中处理
  } finally {
    resetLoading.value = false
  }
}

const handleTabChange = (tab) => {
  if (tab === 'login') {
    refreshCaptcha()
  }
}

watch(loginType, (newType) => {
  if (newType === 'account') {
    refreshCaptcha()
  }
})

onMounted(() => {
  refreshCaptcha()
})
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;
}

.background-decorations {
  position: absolute;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: float 20s infinite ease-in-out;
}

.circle-1 {
  width: 400px;
  height: 400px;
  top: -100px;
  left: -100px;
  animation-delay: 0s;
}

.circle-2 {
  width: 300px;
  height: 300px;
  bottom: -50px;
  right: -50px;
  animation-delay: -5s;
}

.circle-3 {
  width: 200px;
  height: 200px;
  top: 50%;
  right: 10%;
  animation-delay: -10s;
}

.circle-4 {
  width: 150px;
  height: 150px;
  bottom: 20%;
  left: 15%;
  animation-delay: -15s;
}

@keyframes float {
  0%, 100% {
    transform: translate(0, 0) scale(1);
  }
  25% {
    transform: translate(50px, -50px) scale(1.1);
  }
  50% {
    transform: translate(0, -100px) scale(1);
  }
  75% {
    transform: translate(-50px, -50px) scale(0.9);
  }
}

.login-card {
  width: 450px;
  max-width: 90vw;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 40px;
  box-shadow: 
    0 25px 50px -12px rgba(0, 0, 0, 0.25),
    0 0 0 1px rgba(255, 255, 255, 0.1);
  position: relative;
  z-index: 1;
}

.card-header {
  text-align: center;
  margin-bottom: 30px;
}

.logo {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  display: flex;
  justify-content: center;
  align-items: center;
  margin: 0 auto 20px;
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.3);
}

.title {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  margin: 0 0 8px 0;
}

.subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.form-tabs {
  margin-bottom: 20px;
}

.form-tabs :deep(.el-tabs__header) {
  margin-bottom: 24px;
}

.form-tabs :deep(.el-tabs__nav-wrap::after) {
  background-color: #e4e7ed;
}

.form-tabs :deep(.el-tabs__item) {
  font-size: 16px;
  font-weight: 500;
  color: #909399;
  height: 40px;
  line-height: 40px;
}

.form-tabs :deep(.el-tabs__item.is-active) {
  color: #409eff;
  font-weight: 600;
}

.form-tabs :deep(.el-tabs__active-bar) {
  background-color: #409eff;
  height: 3px;
}

.login-tabs {
  display: flex;
  margin-bottom: 24px;
  background: #f5f7fa;
  border-radius: 8px;
  padding: 4px;
}

.login-type-tab {
  flex: 1;
  text-align: center;
  padding: 10px 0;
  font-size: 14px;
  color: #606266;
  cursor: pointer;
  border-radius: 6px;
  transition: all 0.3s ease;
}

.login-type-tab.active {
  background: #fff;
  color: #409eff;
  font-weight: 500;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.login-form,
.register-form {
  margin-bottom: 20px;
}

.captcha-item {
  display: flex;
  gap: 12px;
}

.captcha-item :deep(.el-form-item__content) {
  flex: 1;
  display: flex;
  gap: 12px;
}

.captcha-item .el-input {
  flex: 1;
}

.captcha-image {
  height: 40px;
  border-radius: 4px;
  cursor: pointer;
  border: 1px solid #dcdfe6;
}

.sms-code-item {
  display: flex;
  gap: 12px;
}

.sms-code-item :deep(.el-form-item__content) {
  flex: 1;
  display: flex;
  gap: 12px;
}

.sms-code-item .el-input {
  flex: 1;
}

.sms-btn {
  white-space: nowrap;
  width: 120px;
}

.submit-btn {
  width: 100%;
  font-size: 16px;
  font-weight: 500;
  height: 44px;
  border-radius: 8px;
}

.form-footer {
  text-align: center;
  padding-top: 10px;
}

.switch-text {
  font-size: 14px;
  color: #909399;
  cursor: pointer;
  margin: 0 10px;
}

.switch-text em {
  color: #409eff;
  font-style: normal;
  text-decoration: underline;
}

.switch-text:hover em {
  color: #66b1ff;
}

.sms-code-row {
  display: flex;
  gap: 12px;
}

.sms-code-row .el-input {
  flex: 1;
}

@media (max-width: 480px) {
  .login-card {
    padding: 30px 20px;
    border-radius: 16px;
  }

  .title {
    font-size: 24px;
  }

  .logo {
    width: 64px;
    height: 64px;
  }

  .captcha-item,
  .sms-code-item {
    flex-direction: column;
  }

  .captcha-image {
    align-self: flex-start;
  }

  .sms-btn {
    width: 100%;
  }
}
</style>
