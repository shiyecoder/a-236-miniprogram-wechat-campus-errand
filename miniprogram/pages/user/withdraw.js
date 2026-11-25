const { request } = require('../../utils/request')
const { getUserId } = require('../../utils/auth')

Page({
  data: { amount: '', payPassword: '', balance: '0.00' },
  onShow() {
    request({ url: '/api/wallet/info', data: { userId: getUserId() } }).then(res => {
      this.setData({ balance: Number(res.data.balance).toFixed(2) })
    })
  },
  onAmountInput(e) { this.setData({ amount: e.detail.value }) },
  onPwdInput(e) { this.setData({ payPassword: e.detail.value }) },
  withdrawAll() { this.setData({ amount: this.data.balance }) },
  submit() {
    if (!this.data.amount || Number(this.data.amount) <= 0) {
      return wx.showToast({ title: '请输入提现金额', icon: 'none' })
    }
    if (!this.data.payPassword) {
      return wx.showToast({ title: '请输入支付密码', icon: 'none' })
    }
    wx.showLoading({ title: '提现中' })
    request({
      url: '/api/wallet/withdraw', method: 'POST',
      data: { userId: String(getUserId()), amount: this.data.amount, payPassword: this.data.payPassword }
    }).then(res => {
      wx.hideLoading()
      wx.showToast({ title: '提现成功', icon: 'success' })
      setTimeout(() => wx.navigateBack(), 1000)
    }).catch(() => wx.hideLoading())
  }
})
