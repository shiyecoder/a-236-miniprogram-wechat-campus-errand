const { request } = require('../../utils/request')
const { formatTime } = require('../../utils/format')

Page({
  data: { list: [] },
  onShow() {
    this.loadList()
  },
  loadList() {
    request({ url: '/api/task/list', method: 'GET', data: { page: 1, size: 20 } }).then(res => {
      const taskTypeMap = { delivery: '代取快递', express: '代寄快递', buy: '代购', other: '其他' }
      const statusMap = { 0: '待接单', 1: '已接单', 2: '进行中', 3: '已完成', 4: '已取消' }
      const list = (res.data?.list || []).map(t => ({
        ...t,
        taskTypeName: taskTypeMap[t.taskType] || t.taskType,
        statusName: statusMap[t.status] || t.status,
        createTime: formatTime(t.createTime)
      }))
      this.setData({ list })
    })
  },
  goDetail(e) {
    wx.navigateTo({ url: '/pages/task/detail?id=' + e.currentTarget.dataset.id })
  }
})
