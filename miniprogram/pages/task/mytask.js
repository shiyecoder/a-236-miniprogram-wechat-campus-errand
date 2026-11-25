const { request } = require('../../utils/request')
const { checkLogin, getUserId } = require('../../utils/auth')
const { formatTime } = require('../../utils/format')

const taskTypeMap = { delivery: '代取快递', express: '代寄快递', buy: '代购', other: '其他' }
const statusMap = { 0: '待接单', 1: '已接单', 2: '进行中', 3: '已完成', 4: '已取消' }

Page({
  data: {
    activeTab: 0,
    publishList: [],
    acceptList: []
  },
  onShow() {
    if (!checkLogin()) return
    this.loadPublishList()
    this.loadAcceptList()
  },
  switchTab(e) {
    this.setData({ activeTab: Number(e.currentTarget.dataset.tab) })
  },
  loadPublishList() {
    const userId = getUserId()
    request({
      url: '/api/task/list',
      data: { userId: userId, page: 1, size: 50 }
    }).then(res => {
      const list = (res.data?.list || []).map(t => ({
        ...t,
        taskTypeName: taskTypeMap[t.taskType] || t.taskType,
        statusName: statusMap[t.status] || t.status,
        createTime: formatTime(t.createTime)
      }))
      this.setData({ publishList: list })
    })
  },
  loadAcceptList() {
    const userId = getUserId()
    request({
      url: '/api/task/list',
      data: { accepterId: userId, page: 1, size: 50 }
    }).then(res => {
      const list = (res.data?.list || []).map(t => ({
        ...t,
        taskTypeName: taskTypeMap[t.taskType] || t.taskType,
        statusName: statusMap[t.status] || t.status,
        createTime: formatTime(t.createTime)
      }))
      this.setData({ acceptList: list })
    })
  },
  goDetail(e) {
    wx.navigateTo({ url: '/pages/task/detail?id=' + e.currentTarget.dataset.id })
  }
})
