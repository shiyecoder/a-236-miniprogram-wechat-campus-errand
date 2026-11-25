const { checkLogin, getUserInfo } = require('../../utils/auth')
const { request } = require('../../utils/request')

Page({
  data: {
    isLogin: false,
    nickname: '',
    latestTasks: [],
    stats: { taskCount: 0, orderCount: 0, userCount: 0 }
  },
  onShow() {
    const user = getUserInfo()
    this.setData({
      isLogin: !!user,
      nickname: user ? user.nickname || '同学' : '同学'
    })
    this.loadLatestTasks()
    this.loadStats()
  },
  loadLatestTasks() {
    request({ url: '/api/task/list', data: { page: 1, size: 5 } }).then(res => {
      const taskTypeMap = { delivery: '代取快递', express: '代寄快递', buy: '代购', other: '其他' }
      const statusMap = { 0: '待接单', 1: '已接单', 2: '进行中', 3: '已完成', 4: '已取消' }
      const list = (res.data?.list || []).map(t => ({
        ...t,
        taskTypeName: taskTypeMap[t.taskType] || t.taskType,
        statusName: statusMap[t.status] || t.status
      }))
      this.setData({ latestTasks: list })
    }).catch(() => {})
  },
  loadStats() {
    request({ url: '/api/dashboard/data' }).then(res => {
      this.setData({
        stats: {
          taskCount: res.data?.taskCount || 0,
          orderCount: res.data?.orderCount || 0,
          userCount: res.data?.userCount || 0
        }
      })
    }).catch(() => {})
  },
  goPublish() {
    if (!checkLogin()) return
    wx.navigateTo({ url: '/pages/task/publish' })
  },
  goTaskList() {
    wx.switchTab({ url: '/pages/task/list' })
  },
  goOrderList() {
    if (!checkLogin()) return
    wx.switchTab({ url: '/pages/order/list' })
  },
  goTaskByType(e) {
    wx.switchTab({ url: '/pages/task/list' })
  },
  goTaskDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/task/detail?id=' + id })
  }
})
