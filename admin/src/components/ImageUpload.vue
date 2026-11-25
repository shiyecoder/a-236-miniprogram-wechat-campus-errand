<template>
  <el-upload
    class="image-uploader"
    :action="uploadAction"
    :headers="uploadHeaders"
    :show-file-list="false"
    :on-success="handleSuccess"
    :before-upload="beforeUpload"
    accept="image/*"
  >
    <img v-if="modelValue" :src="imageUrl" class="upload-image" />
    <el-icon v-else class="upload-icon"><Plus /></el-icon>
  </el-upload>
</template>

<script setup>
import { computed } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue'])

const uploadAction = '/api/file/upload'
const uploadHeaders = computed(() => ({
  Authorization: 'Bearer ' + localStorage.getItem('token')
}))

const imageUrl = computed(() => {
  const v = props.modelValue
  if (!v) return ''
  if (v.startsWith('http')) return v
  return (window.location.port === '5179' ? 'http://localhost:8085' : '') + v
})

const handleSuccess = (res) => {
  if (res.code === 200 && res.data) {
    emit('update:modelValue', res.data)
  }
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}
</script>

<style scoped>
.image-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  overflow: hidden;
}
.image-uploader :deep(.el-upload:hover) {
  border-color: #1890ff;
}
.upload-image {
  width: 120px;
  height: 120px;
  display: block;
  object-fit: cover;
}
.upload-icon {
  font-size: 28px;
  color: #8c939d;
  width: 120px;
  height: 120px;
  line-height: 120px;
  text-align: center;
}
</style>
