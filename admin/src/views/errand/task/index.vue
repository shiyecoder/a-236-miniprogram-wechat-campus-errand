<template>
  <div class="page-container">
    <el-card>
      <el-form :inline="true" class="search-form">
        <el-form-item label="任务标题">
          <el-input v-model="search.title" placeholder="任务标题" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="任务类型">
          <el-select v-model="search.taskType" placeholder="任务类型" clearable style="width: 140px">
            <el-option label="代取快递" value="delivery" />
            <el-option label="代寄快递" value="express" />
            <el-option label="代购" value="buy" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="search.status" placeholder="状态" clearable style="width: 140px">
            <el-option label="待接单" :value="0" />
            <el-option label="已接单" :value="1" />
            <el-option label="进行中" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="title" label="任务标题" />
        <el-table-column prop="taskType" label="类型">
          <template #default="{ row }">{{ taskTypeMap[row.taskType] || row.taskType }}</template>
        </el-table-column>
        <el-table-column prop="reward" label="酬金" />
        <el-table-column prop="userNickname" label="发布用户" />
        <el-table-column prop="accepterNickname" label="接单跑腿员" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">{{ statusMap[row.status] || row.status }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { formatTime } from '@/utils/format'

const taskTypeMap = { delivery: '代取快递', express: '代寄快递', buy: '代购', other: '其他' }
const statusMap = { 0: '待接单', 1: '已接单', 2: '进行中', 3: '已完成', 4: '已取消' }

const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const search = reactive({ title: '', taskType: '', status: null })

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/task/list', {
      params: { page: page.value, size: size.value, ...search }
    })
    tableData.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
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
