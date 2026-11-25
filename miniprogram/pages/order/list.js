const { request } = require('../../utils/request')
const { getUserId } = require('../../utils/auth')
const { formatTime } = require('../../utils/format')

const statusMap = { 0: '待支付', 1: '进行中', 2: '已完成', 3: '已退款', 4: '已取消' }

Page({
  data: {
    list: [],
    isLogin: false
  },
  onShow() {
    const token = wx.getStorageSync('token')
    this.setData({ isLogin: !!token })
    if (token) {
      this.loadList()
    }
  },
  loadList() {
    const userId = getUserId()
    request({
      url: '/api/order/list',
      data: { page: 1, size: 50, userId: userId }
    }).then(res => {
      const list = (res.data?.list || []).map(o => ({
        ...o,
        statusName: statusMap[o.status] || o.status,
        createTime: formatTime(o.createTime)
      }))
      this.setData({ list })
    })
  },
  goDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/order/detail?id=' + id })
  },
  goLogin() {
    wx.navigateTo({ url: '/pages/user/login' })
  }
})
