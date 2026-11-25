const { request } = require('../../utils/request')

Page({
  data: {
    username: '',
    nickname: '',
    password: '',
    confirmPassword: ''
  },
  onInput(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ [field]: e.detail.value })
  },
  register() {
    const { username, nickname, password, confirmPassword } = this.data
    if (!username || username.length < 3) {
      wx.showToast({ title: '用户名至少3个字符', icon: 'none' })
      return
    }
    if (!password || password.length < 6) {
      wx.showToast({ title: '密码至少6位', icon: 'none' })
      return
    }
    if (password !== confirmPassword) {
      wx.showToast({ title: '两次密码输入不一致', icon: 'none' })
      return
    }
    wx.showLoading({ title: '注册中' })
    request({
      url: '/api/auth/register',
      method: 'POST',
      data: { username, password, nickname: nickname || undefined }
    }).then(() => {
      wx.hideLoading()
      wx.showToast({ title: '注册成功，请登录', icon: 'success' })
      setTimeout(() => {
        wx.navigateBack()
      }, 1000)
    }).catch(() => {
      wx.hideLoading()
    })
  }
})
