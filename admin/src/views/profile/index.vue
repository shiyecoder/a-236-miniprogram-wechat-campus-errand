<template>
  <div class="profile-page">
    <el-card>
      <template #header>个人信息</template>
      <el-form ref="formRef" :model="form" label-width="100px" style="max-width: 500px">
        <el-form-item label="头像">
          <el-upload
            class="avatar-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            accept="image/*"
          >
            <img v-if="form.avatar" :src="avatarFullUrl" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="form.username" disabled />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSave">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 16px">
      <template #header>修改密码</template>
      <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="100px" style="max-width: 500px">
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请确认新密码" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleChangePassword">修改密码</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const formRef = ref()
const pwdRef = ref()

const form = reactive({
  username: '',
  nickname: '',
  phone: '',
  email: '',
  avatar: ''
})

const pwdForm = reactive({
  newPassword: '',
  confirmPassword: ''
})

const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次密码输入不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const uploadUrl = '/api/file/upload'
const uploadHeaders = computed(() => ({
  Authorization: 'Bearer ' + localStorage.getItem('token')
}))

const avatarFullUrl = computed(() => {
  const avatar = form.avatar
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return (window.location.port === '5179' ? 'http://localhost:8085' : '') + avatar
})

const handleAvatarSuccess = (res) => {
  if (res.code === 200 && res.data) {
    form.avatar = res.data
    userStore.setUserInfo({ ...userStore.userInfo, avatar: res.data })
    ElMessage.success('头像上传成功')
  }
}

const handleSave = async () => {
  await formRef.value?.validate()
  try {
    await request.post('/user/profile', form)
    userStore.setUserInfo({ ...userStore.userInfo, ...form })
    ElMessage.success('保存成功')
  } catch (e) {}
}

const handleChangePassword = async () => {
  await pwdRef.value?.validate()
  try {
    await request.post('/user/password', { newPassword: pwdForm.newPassword })
    ElMessage.success('密码修改成功')
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
    pwdRef.value?.resetFields()
  } catch (e) {}
}

onMounted(async () => {
  const info = userStore.userInfo
  form.username = info.username
  form.nickname = info.nickname
  form.phone = info.phone
  form.email = info.email
  form.avatar = info.avatar
  if (!form.username) {
    await userStore.fetchUserInfo()
    Object.assign(form, userStore.userInfo)
  }
})
</script>

<style lang="scss" scoped>
.profile-page {
  padding: 16px;
}
.avatar-uploader {
  :deep(.el-upload) {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    overflow: hidden;
  }
  :deep(.el-upload:hover) {
    border-color: #1890ff;
  }
}
.avatar {
  width: 120px;
  height: 120px;
  display: block;
  object-fit: cover;
}
.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 120px;
  height: 120px;
  line-height: 120px;
  text-align: center;
}
</style>
