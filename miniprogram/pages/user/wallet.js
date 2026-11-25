const { request } = require('../../utils/request')
const { checkLogin, getUserId } = require('../../utils/auth')
const { formatTime } = require('../../utils/format')

Page({
  data: {
    balance: '0.00',
    hasPayPassword: false,
    logs: [],
    page: 1,
    noMore: false
  },
  onShow() {
    if (!checkLogin()) return
    this.loadWallet()
    this.setData({ logs: [], page: 1, noMore: false })
    this.loadLogs()
  },
  loadWallet() {
    request({ url: '/api/wallet/info', data: { userId: getUserId() } }).then(res => {
      this.setData({
        balance: Number(res.data.balance).toFixed(2),
        hasPayPassword: res.data.hasPayPassword
      })
    })
  },
  loadLogs() {
    request({ url: '/api/wallet/logs', data: { userId: getUserId(), page: this.data.page, size: 20 } }).then(res => {
      const list = (res.data?.list || []).map(l => ({ ...l, createTime: formatTime(l.createTime) }))
      this.setData({
        logs: this.data.logs.concat(list),
        noMore: list.length < 20
      })
    })
  },
  goRecharge() {
    if (!this.data.hasPayPassword) {
      wx.showToast({ title: '请先设置支付密码', icon: 'none' })
      setTimeout(() => wx.navigateTo({ url: '/pages/user/paypwd' }), 1000)
      return
    }
    wx.navigateTo({ url: '/pages/user/recharge' })
  },
  goWithdraw() {
    if (!this.data.hasPayPassword) {
      wx.showToast({ title: '请先设置支付密码', icon: 'none' })
      setTimeout(() => wx.navigateTo({ url: '/pages/user/paypwd' }), 1000)
      return
    }
    wx.navigateTo({ url: '/pages/user/withdraw' })
  },
  loadMore() {
    if (this.data.noMore) return
    this.setData({ page: this.data.page + 1 })
    this.loadLogs()
  }
})
