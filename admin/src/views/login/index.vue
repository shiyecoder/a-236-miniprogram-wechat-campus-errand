<template>
  <div class="auth-page login-page">
    <div class="auth-bg">
      <div class="auth-bg-image"></div>
      <div class="auth-bg-overlay"></div>
    </div>
    <div class="auth-card">
      <div class="auth-logo">
        <span class="auth-logo-icon">📦</span>
        <h1>校园跑腿</h1>
        <p>管理后台</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" class="auth-form">
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="用户名"
            size="large"
          >
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            size="large"
            show-password
            @keyup.enter="handleLogin"
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" class="auth-submit" @click="handleLogin">
            登 录
          </el-button>
        </el-form-item>
        <div class="auth-switch">
          <router-link to="/register">没有账号？注册</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { User, Lock } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  await formRef.value?.validate()
  loading.value = true
  try {
    const res = await request.post('/auth/login', form)
    userStore.setToken(res.data.token)
    userStore.setUserInfo(res.data.user)
    ElMessage.success('登录成功')
    router.push('/')
  } catch (e) {
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.auth-bg {
  position: absolute;
  inset: 0;
}

.auth-bg-image {
  position: absolute;
  inset: 0;
  background: url('/images/campus-bg.png') center/cover no-repeat;
}

.auth-bg-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(24, 144, 255, 0.15) 0%, rgba(24, 144, 255, 0.4) 100%);
}

.auth-card {
  position: relative;
  z-index: 1;
  width: 380px;
  padding: 40px 36px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(24, 144, 255, 0.12);
}

.auth-logo {
  text-align: center;
  margin-bottom: 32px;
  .auth-logo-icon {
    font-size: 48px;
    display: block;
    margin-bottom: 12px;
  }
  h1 {
    font-size: 22px;
    font-weight: 600;
    color: #1890ff;
    margin: 0 0 4px 0;
  }
  p {
    font-size: 13px;
    color: #8c8c8c;
    margin: 0;
  }
}

.auth-form {
  :deep(.el-input__wrapper) {
    border-radius: 8px;
    padding: 4px 12px;
  }
}

.auth-submit {
  width: 100%;
  height: 44px;
  font-size: 16px;
  border-radius: 8px;
}

.auth-switch {
  text-align: center;
  margin-top: 20px;
  a {
    font-size: 14px;
    color: #1890ff;
    text-decoration: none;
  }
  a:hover {
    text-decoration: underline;
  }
}
</style>
