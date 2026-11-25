const { getUserInfo, logout, checkLogin } = require('../../utils/auth')

Page({
  data: {
    userInfo: null,
    isLogin: false
  },
  onShow() {
    const userInfo = getUserInfo()
    this.setData({
      userInfo: userInfo || {},
      isLogin: !!userInfo
    })
  },
  goWallet() {
    if (!checkLogin()) return
    wx.navigateTo({ url: '/pages/user/wallet' })
  },
  goPayPwd() {
    if (!checkLogin()) return
    wx.navigateTo({ url: '/pages/user/paypwd' })
  },
  goMyTask() {
    if (!checkLogin()) return
    wx.navigateTo({ url: '/pages/task/mytask' })
  },
  goMyEvaluation() {
    if (!checkLogin()) return
    wx.navigateTo({ url: '/pages/user/evaluation' })
  },
  goPublish() {
    if (!checkLogin()) return
    wx.navigateTo({ url: '/pages/task/publish' })
  },
  goTaskList() {
    wx.switchTab({ url: '/pages/task/list' })
  },
  goOrderList() {
    wx.switchTab({ url: '/pages/order/list' })
  },
  handleLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          logout()
          this.setData({ userInfo: {}, isLogin: false })
          wx.showToast({ title: '已退出登录', icon: 'none' })
        }
      }
    })
  }
})
