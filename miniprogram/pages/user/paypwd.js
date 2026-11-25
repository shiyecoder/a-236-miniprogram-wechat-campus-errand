const { request } = require('../../utils/request')
const { getUserId } = require('../../utils/auth')

Page({
  data: { hasPayPassword: false, oldPassword: '', newPassword: '', confirmPassword: '' },
  onShow() {
    request({ url: '/api/wallet/info', data: { userId: getUserId() } }).then(res => {
      this.setData({ hasPayPassword: res.data.hasPayPassword })
    })
  },
  onOldInput(e) { this.setData({ oldPassword: e.detail.value }) },
  onNewInput(e) { this.setData({ newPassword: e.detail.value }) },
  onConfirmInput(e) { this.setData({ confirmPassword: e.detail.value }) },
  submit() {
    if (this.data.hasPayPassword && !this.data.oldPassword) {
      return wx.showToast({ title: '请输入原支付密码', icon: 'none' })
    }
    if (!this.data.newPassword || this.data.newPassword.length < 6) {
      return wx.showToast({ title: '支付密码至少6位', icon: 'none' })
    }
    if (this.data.newPassword !== this.data.confirmPassword) {
      return wx.showToast({ title: '两次密码不一致', icon: 'none' })
    }
    wx.showLoading({ title: '设置中' })
    request({
      url: '/api/wallet/set-pay-password', method: 'POST',
      data: {
        userId: String(getUserId()),
        payPassword: this.data.newPassword,
        oldPayPassword: this.data.oldPassword || ''
      }
    }).then(() => {
      wx.hideLoading()
      wx.showToast({ title: '设置成功', icon: 'success' })
      setTimeout(() => wx.navigateBack(), 1000)
    }).catch(() => wx.hideLoading())
  }
})
