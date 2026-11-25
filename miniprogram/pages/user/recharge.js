const { request } = require('../../utils/request')
const { getUserId } = require('../../utils/auth')

Page({
  data: { amount: '', payPassword: '', quickAmounts: [10, 20, 50, 100, 200, 500] },
  selectAmount(e) {
    this.setData({ amount: String(e.currentTarget.dataset.amount) })
  },
  onAmountInput(e) { this.setData({ amount: e.detail.value }) },
  onPwdInput(e) { this.setData({ payPassword: e.detail.value }) },
  submit() {
    if (!this.data.amount || Number(this.data.amount) <= 0) {
      return wx.showToast({ title: '请输入充值金额', icon: 'none' })
    }
    if (!this.data.payPassword) {
      return wx.showToast({ title: '请输入支付密码', icon: 'none' })
    }
    wx.showLoading({ title: '充值中' })
    request({
      url: '/api/wallet/recharge', method: 'POST',
      data: { userId: String(getUserId()), amount: this.data.amount, payPassword: this.data.payPassword }
    }).then(res => {
      wx.hideLoading()
      wx.showToast({ title: '充值成功', icon: 'success' })
      setTimeout(() => wx.navigateBack(), 1000)
    }).catch(() => wx.hideLoading())
  }
})
