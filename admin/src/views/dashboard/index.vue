<template>
  <div class="dashboard-page">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #e6f7ff;">
              <el-icon :size="28" color="#1890ff"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ data.userCount || 0 }}</div>
              <div class="stat-label">系统用户</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #e6fffb;">
              <el-icon :size="28" color="#13c2c2"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ data.taskCount || 0 }}</div>
              <div class="stat-label">跑腿任务</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #f6ffed;">
              <el-icon :size="28" color="#52c41a"><ShoppingCart /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ data.orderCount || 0 }}</div>
              <div class="stat-label">订单总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #fff7e6;">
              <el-icon :size="28" color="#fa8c16"><Money /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ (data.orderAmount || 0).toFixed(2) }}</div>
              <div class="stat-label">订单金额</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card">
          <template #header>任务类型分布</template>
          <div ref="taskTypeChartRef" class="chart-pie"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card">
          <template #header>任务状态分布</template>
          <div ref="taskStatusChartRef" class="chart-pie"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="chart-card">
          <template #header>订单状态分布</template>
          <div ref="orderStatusChartRef" class="chart-pie"></div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>近7天任务趋势</template>
          <div ref="taskDayChartRef" class="chart-line"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>近7天订单趋势</template>
          <div ref="orderDayChartRef" class="chart-line"></div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="16" class="chart-row">
      <el-col :span="24">
        <el-card shadow="hover" class="chart-card">
          <template #header>近7天订单金额趋势</template>
          <div ref="amountDayChartRef" class="chart-line"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

const data = ref({})
const taskTypeChartRef = ref()
const taskStatusChartRef = ref()
const orderStatusChartRef = ref()
const taskDayChartRef = ref()
const orderDayChartRef = ref()
const amountDayChartRef = ref()

const chartInstances = []

const initChart = (el, option) => {
  if (!el) return
  const chart = echarts.init(el)
  chart.setOption(option)
  chartInstances.push(chart)
}

const handleResize = () => {
  chartInstances.forEach(c => c.resize())
}

const loadData = async () => {
  const res = await request.get('/dashboard/data')
  data.value = res.data
  await nextTick()
  initCharts(res.data)
}

const initCharts = (d) => {
  const pieOption = (seriesData) => ({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', left: 'left', top: 'center', textStyle: { fontSize: 12 } },
    series: [{
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['60%', '50%'],
      label: { show: false },
      emphasis: { label: { show: true, fontWeight: 'bold' } },
      data: seriesData
    }]
  })

  if (d.tasksByType?.length) {
    initChart(taskTypeChartRef.value, pieOption(d.tasksByType))
  }
  if (d.tasksByStatus?.length) {
    initChart(taskStatusChartRef.value, pieOption(d.tasksByStatus))
  }
  if (d.ordersByStatus?.length) {
    initChart(orderStatusChartRef.value, pieOption(d.ordersByStatus))
  }

  const lineOption = (dates, values, name, color) => ({
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 10, bottom: 30 },
    xAxis: { type: 'category', data: dates, axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', minInterval: 1, axisLabel: { fontSize: 11 } },
    series: [{
      name,
      type: 'line',
      data: values,
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      lineStyle: { width: 2, color },
      itemStyle: { color },
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: color + '40' },
        { offset: 1, color: color + '05' }
      ])}
    }]
  })

  const taskDates = (d.tasksByDay || []).map(x => x.date)
  const taskCounts = (d.tasksByDay || []).map(x => x.count)
  initChart(taskDayChartRef.value, lineOption(taskDates, taskCounts, '任务数', '#1890ff'))

  const orderDates = (d.ordersByDay || []).map(x => x.date)
  const orderCounts = (d.ordersByDay || []).map(x => x.count)
  initChart(orderDayChartRef.value, lineOption(orderDates, orderCounts, '订单数', '#52c41a'))

  const amountDates = (d.amountByDay || []).map(x => x.date)
  const amounts = (d.amountByDay || []).map(x => Number(x.amount || 0))
  initChart(amountDayChartRef.value, {
    tooltip: { trigger: 'axis', formatter: '{b}<br/>{a}: ¥{c}' },
    grid: { left: 50, right: 20, top: 10, bottom: 30 },
    xAxis: { type: 'category', data: amountDates, axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 11, formatter: '¥{value}' } },
    series: [{
      name: '金额',
      type: 'bar',
      data: amounts,
      barMaxWidth: 40,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#fa8c16' },
          { offset: 1, color: '#ffd591' }
        ]),
        borderRadius: [4, 4, 0, 0]
      }
    }]
  })
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chartInstances.forEach(c => c.dispose())
})
</script>

<style lang="scss" scoped>
.dashboard-page {
  padding: 16px;
  overflow-y: auto;
  height: calc(100vh - 60px);
}
.stat-cards {
  margin-bottom: 16px;
}
.stat-card {
  .stat-content {
    display: flex;
    align-items: center;
    gap: 16px;
  }
  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
  }
  .stat-value {
    font-size: 24px;
    font-weight: 600;
    color: #1a1a2e;
  }
  .stat-label {
    font-size: 14px;
    color: #6b7280;
  }
}
.chart-row {
  margin-bottom: 16px;
}
.chart-card {
  .chart-pie {
    height: 220px;
  }
  .chart-line {
    height: 240px;
  }
}
</style>
