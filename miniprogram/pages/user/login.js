const { request } = require('../../utils/request')

Page({
  data: { username: '', password: '' },
  onUsername(e) {
    this.setData({ username: e.detail.value })
  },
  onPassword(e) {
    this.setData({ password: e.detail.value })
  },
  login() {
    const { username, password } = this.data
    if (!username || !password) {
      wx.showToast({ title: '请输入用户名和密码', icon: 'none' })
      return
    }
    wx.showLoading({ title: '登录中' })
    request({
      url: '/api/auth/login',
      method: 'POST',
      data: { username, password }
    }).then(res => {
      wx.hideLoading()
      wx.setStorageSync('token', res.data.token)
      wx.setStorageSync('wxUserInfo', res.data.user)
      wx.showToast({ title: '登录成功', icon: 'success', duration: 800 })
      setTimeout(() => {
        wx.hideToast()
        const pages = getCurrentPages()
        if (pages.length > 1) {
          wx.navigateBack({
            delta: 1,
            fail: () => wx.switchTab({ url: '/pages/index/index' })
          })
        } else {
          wx.reLaunch({ url: '/pages/index/index' })
        }
      }, 800)
    }).catch(() => {
      wx.hideLoading()
    })
  }
})
