const { request } = require('../../utils/request')
const { checkLogin, getUserId } = require('../../utils/auth')

Page({
  data: {
    form: {
      title: '', taskType: 'delivery', reward: '',
      pickupAddress: '', pickupLatitude: null, pickupLongitude: null,
      deliveryAddress: '', deliveryLatitude: null, deliveryLongitude: null,
      description: ''
    },
    taskTypes: [
      { value: 'delivery', name: '代取快递' },
      { value: 'express', name: '代寄快递' },
      { value: 'buy', name: '代购' },
      { value: 'other', name: '其他' }
    ],
    taskTypeIndex: 0,
    showPayModal: false,
    payPassword: ''
  },
  onLoad() {
    if (!checkLogin()) return
  },
  onInput(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ ['form.' + field]: e.detail.value })
  },
  onTypeChange(e) {
    const idx = parseInt(e.detail.value)
    this.setData({
      taskTypeIndex: idx,
      'form.taskType': this.data.taskTypes[idx].value
    })
  },
  choosePickup() {
    wx.chooseLocation({
      latitude: 36.0087,
      longitude: 103.9655,
      success: (res) => {
        if (res.name || res.address) {
          this.setData({
            'form.pickupAddress': res.name || res.address,
            'form.pickupLatitude': res.latitude,
            'form.pickupLongitude': res.longitude
          })
        }
      },
      fail: () => {}
    })
  },
  chooseDelivery() {
    wx.chooseLocation({
      latitude: 36.0087,
      longitude: 103.9655,
      success: (res) => {
        if (res.name || res.address) {
          this.setData({
            'form.deliveryAddress': res.name || res.address,
            'form.deliveryLatitude': res.latitude,
            'form.deliveryLongitude': res.longitude
          })
        }
      },
      fail: () => {}
    })
  },
  submit() {
    if (!checkLogin()) return
    const form = this.data.form
    if (!form.title) return wx.showToast({ title: '请输入任务标题', icon: 'none' })
    if (!form.reward || Number(form.reward) <= 0) return wx.showToast({ title: '请输入酬金', icon: 'none' })
    if (!form.pickupAddress) return wx.showToast({ title: '请选择取件地址', icon: 'none' })
    if (!form.deliveryAddress) return wx.showToast({ title: '请选择送达地址', icon: 'none' })
    request({ url: '/api/wallet/info', data: { userId: getUserId() } }).then(res => {
      if (!res.data.hasPayPassword) {
        wx.showToast({ title: '请先设置支付密码', icon: 'none' })
        setTimeout(() => wx.navigateTo({ url: '/pages/user/paypwd' }), 1000)
        return
      }
      if (Number(res.data.balance) < Number(form.reward)) {
        wx.showModal({
          title: '余额不足',
          content: '当前余额 ¥' + Number(res.data.balance).toFixed(2) + '，需支付 ¥' + Number(form.reward).toFixed(2) + '，是否去充值？',
          confirmText: '去充值',
          success: (r) => { if (r.confirm) wx.navigateTo({ url: '/pages/user/recharge' }) }
        })
        return
      }
      this.setData({ showPayModal: true, payPassword: '' })
    })
  },
  closePayModal() { this.setData({ showPayModal: false }) },
  onPayPwdInput(e) { this.setData({ payPassword: e.detail.value }) },
  confirmPublish() {
    if (!this.data.payPassword) return wx.showToast({ title: '请输入支付密码', icon: 'none' })
    wx.showLoading({ title: '发布中' })
    const form = this.data.form
    request({
      url: '/api/task/save',
      method: 'POST',
      data: { ...form, userId: getUserId(), payPassword: this.data.payPassword }
    }).then(() => {
      wx.hideLoading()
      this.setData({ showPayModal: false })
      wx.showToast({ title: '发布成功', icon: 'success' })
      setTimeout(() => wx.navigateBack(), 1000)
    }).catch(() => wx.hideLoading())
  }
})
