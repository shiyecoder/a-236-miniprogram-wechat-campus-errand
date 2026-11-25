<template>
  <div class="page-container">
    <el-card>
      <el-button type="primary" @click="handleAdd(null)" style="margin-bottom: 16px">新增菜单</el-button>
      <el-table :data="menuList" row-key="id" v-loading="loading" style="width: 100%" :tree-props="{ children: 'children' }" default-expand-all>
        <el-table-column prop="menuName" label="菜单名称" />
        <el-table-column prop="menuType" label="类型">
          <template #default="{ row }">
            {{ row.menuType === 1 ? '目录' : row.menuType === 2 ? '菜单' : '按钮' }}
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路径" />
        <el-table-column prop="icon" label="图标" />
        <el-table-column prop="sortOrder" label="排序" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleAdd(row)">新增</el-button>
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editId ? '编辑菜单' : '新增菜单'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="父菜单">
          <el-select v-model="form.parentId" placeholder="顶级菜单" style="width: 100%">
            <el-option label="顶级菜单" :value="0" />
            <el-option v-for="m in flatMenus" :key="m.id" :label="m.menuName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" placeholder="菜单名称" />
        </el-form-item>
        <el-form-item label="类型" prop="menuType">
          <el-radio-group v-model="form.menuType">
            <el-radio :label="1">目录</el-radio>
            <el-radio :label="2">菜单</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="路径" prop="path">
          <el-input v-model="form.path" placeholder="路径" />
        </el-form-item>
        <el-form-item label="组件" prop="component" v-if="form.menuType === 2">
          <el-input v-model="form.component" placeholder="如: system/user/index" />
        </el-form-item>
        <el-form-item label="图标" prop="icon">
          <el-input v-model="form.icon" placeholder="如: el-icon-user" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const menuList = ref([])
const dialogVisible = ref(false)
const editId = ref(null)
const formRef = ref()

const form = reactive({
  parentId: 0,
  menuName: '',
  menuType: 1,
  path: '',
  component: '',
  icon: '',
  sortOrder: 0,
  status: 1
})

const rules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }]
}

const flatMenus = computed(() => {
  const result = []
  const flatten = (list) => {
    list.forEach(m => {
      if (m.menuType === 1) result.push(m)
      if (m.children?.length) flatten(m.children)
    })
  }
  flatten(menuList.value)
  return result
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/menu/list')
    menuList.value = res.data || []
  } finally {
    loading.value = false
  }
}

const handleAdd = (parent) => {
  editId.value = null
  Object.assign(form, {
    parentId: parent?.id ?? 0,
    menuName: '',
    menuType: 1,
    path: '',
    component: '',
    icon: '',
    sortOrder: 0,
    status: 1
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  editId.value = row.id
  Object.assign(form, {
    id: row.id,
    parentId: row.parentId,
    menuName: row.menuName,
    menuType: row.menuType,
    path: row.path || '',
    component: row.component || '',
    icon: row.icon || '',
    sortOrder: row.sortOrder ?? 0,
    status: row.status
  })
  dialogVisible.value = true
}

const handleSave = async () => {
  await formRef.value?.validate()
  try {
    await request.post('/menu/save', { ...form, id: editId.value })
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {}
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该菜单？', '提示', { type: 'warning' }).then(async () => {
    await request.delete(`/menu/${row.id}`)
    ElMessage.success('删除成功')
    loadData()
  })
}

onMounted(loadData)
</script>

<style scoped>
.page-container {
  padding: 16px;
}
</style>
