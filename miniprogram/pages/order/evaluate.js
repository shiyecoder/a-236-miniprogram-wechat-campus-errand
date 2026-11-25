const { request } = require('../../utils/request')
const { getUserId } = require('../../utils/auth')

Page({
  data: { orderId: null, score: 5, content: '', stars: [1, 2, 3, 4, 5] },
  onLoad(options) {
    if (options.orderId) this.setData({ orderId: Number(options.orderId) })
  },
  selectScore(e) {
    this.setData({ score: e.currentTarget.dataset.score })
  },
  onContentInput(e) { this.setData({ content: e.detail.value }) },
  submit() {
    if (!this.data.content.trim()) {
      return wx.showToast({ title: '请输入评价内容', icon: 'none' })
    }
    wx.showLoading({ title: '提交中' })
    request({
      url: '/api/evaluation/save', method: 'POST',
      data: {
        orderId: this.data.orderId,
        userId: getUserId(),
        score: this.data.score,
        content: this.data.content
      }
    }).then(() => {
      wx.hideLoading()
      wx.showToast({ title: '评价成功', icon: 'success' })
      setTimeout(() => wx.navigateBack(), 1000)
    }).catch(() => wx.hideLoading())
  }
})
