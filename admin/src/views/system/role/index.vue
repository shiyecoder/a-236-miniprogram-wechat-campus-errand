<template>
  <div class="page-container">
    <el-card>
      <el-form :inline="true" class="search-form">
        <el-form-item label="角色名称">
          <el-input v-model="search.roleName" placeholder="角色名称" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="search.status" placeholder="状态" clearable style="width: 140px">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="handleAdd">新增</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="roleName" label="角色名称" />
        <el-table-column prop="roleCode" label="角色编码" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleAssignMenu(row)">分配菜单</el-button>
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadData"
        @current-change="loadData"
        style="margin-top: 16px"
      />
    </el-card>

    <!-- 新增编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="editId ? '编辑角色' : '新增角色'" width="450px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="角色名称" />
        </el-form-item>
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="form.roleCode" placeholder="角色编码" />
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

    <!-- 分配菜单对话框 - 隐藏菜单管理选项 -->
    <el-dialog v-model="assignVisible" title="分配菜单" width="400px">
      <el-tree
        ref="menuTreeRef"
        :data="menuTree"
        show-checkbox
        node-key="id"
        :props="{ label: 'menuName', children: 'children' }"
        :default-checked-keys="checkedMenuIds"
      />
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveAssign">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { formatTime } from '@/utils/format'

const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const search = reactive({ roleName: '', status: null })
const dialogVisible = ref(false)
const assignVisible = ref(false)
const editId = ref(null)
const assignRoleId = ref(null)
const formRef = ref()
const menuTreeRef = ref()
const menuTree = ref([])
const checkedMenuIds = ref([])

const form = reactive({
  roleName: '',
  roleCode: '',
  status: 1
})

const rules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/role/list', {
      params: { page: page.value, size: size.value, ...search }
    })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  editId.value = null
  Object.assign(form, { roleName: '', roleCode: '', status: 1 })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  editId.value = row.id
  Object.assign(form, { id: row.id, roleName: row.roleName, roleCode: row.roleCode, status: row.status })
  dialogVisible.value = true
}

const handleSave = async () => {
  await formRef.value?.validate()
  try {
    await request.post('/role/save', { ...form, id: editId.value })
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {}
}

const handleAssignMenu = async (row) => {
  assignRoleId.value = row.id
  const [menuRes, roleRes] = await Promise.all([
    request.get('/menu/tree/assign'),
    request.get(`/role/${row.id}`)
  ])
  menuTree.value = menuRes.data || []
  checkedMenuIds.value = roleRes.data?.menuIds || []
  assignVisible.value = true
  await nextTick()
  menuTreeRef.value?.setCheckedKeys(checkedMenuIds.value)
}

const handleSaveAssign = async () => {
  const checked = menuTreeRef.value?.getCheckedKeys() || []
  const halfChecked = menuTreeRef.value?.getHalfCheckedKeys() || []
  const menuIds = [...checked, ...halfChecked]
  try {
    await request.post('/role/assignMenu', { roleId: assignRoleId.value, menuIds })
    ElMessage.success('分配成功')
    assignVisible.value = false
  } catch (e) {}
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该角色？', '提示', { type: 'warning' }).then(async () => {
    await request.delete(`/role/${row.id}`)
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
.search-form {
  margin-bottom: 16px;
}
</style>
