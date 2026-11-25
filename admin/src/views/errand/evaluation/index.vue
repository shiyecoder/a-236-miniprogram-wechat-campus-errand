<template>
  <div class="page-container">
    <el-card>
      <el-form :inline="true" class="search-form">
        <el-form-item label="评价内容">
          <el-input v-model="search.content" placeholder="评价内容" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="评分">
          <el-select v-model="search.score" placeholder="评分" clearable style="width: 120px">
            <el-option label="1分" :value="1" />
            <el-option label="2分" :value="2" />
            <el-option label="3分" :value="3" />
            <el-option label="4分" :value="4" />
            <el-option label="5分" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="taskTitle" label="任务" />
        <el-table-column prop="userNickname" label="评价用户" />
        <el-table-column prop="accepterNickname" label="被评价跑腿员" />
        <el-table-column prop="score" label="评分" />
        <el-table-column prop="content" label="评价内容" show-overflow-tooltip />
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

const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const search = reactive({ content: '', score: null })

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/evaluation/list', {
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
