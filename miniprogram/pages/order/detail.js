const { request } = require('../../utils/request')
const { getUserId, checkLogin } = require('../../utils/auth')
const { formatTime } = require('../../utils/format')

const statusMap = { 0: '待支付', 1: '进行中', 2: '已完成', 3: '已退款', 4: '已取消' }

Page({
  data: {
    order: null,
    currentUserId: null,
    hasEvaluated: false,
    showCodeModal: false,
    verifyCodeInput: ''
  },
  onShow() {
    this.setData({ currentUserId: getUserId() })
    if (this.orderId) this.loadOrder(this.orderId)
  },
  onLoad(options) {
    if (options.id) {
      this.orderId = options.id
      this.loadOrder(options.id)
    }
  },
  onUnload() {
    if (this.locationTimer) clearInterval(this.locationTimer)
  },
  loadOrder(id) {
    request({ url: '/api/order/' + id }).then(res => {
      const o = res.data
      this.setData({
        currentUserId: getUserId(),
        order: {
          ...o,
          statusName: statusMap[o.status] || o.status,
          createTime: formatTime(o.createTime),
          payTime: formatTime(o.payTime),
          completeTime: formatTime(o.completeTime)
        }
      })
      if (o.status === 2) this.checkEvaluation(o.id)
      this.startLocationReport(o)
    })
  },
  startLocationReport(order) {
    if (this.locationTimer) clearInterval(this.locationTimer)
    const uid = getUserId()
    if (order.status === 1 && uid && uid === order.accepterId) {
      this.doReportLocation()
      this.locationTimer = setInterval(() => this.doReportLocation(), 10000)
    }
  },
  doReportLocation() {
    wx.getLocation({
      type: 'gcj02',
      success: (res) => {
        request({
          url: '/api/order/' + this.data.order.id + '/location', method: 'POST',
          data: { latitude: String(res.latitude), longitude: String(res.longitude) }
        })
      }
    })
  },
  checkEvaluation(orderId) {
    request({ url: '/api/evaluation/by-order', data: { orderId } }).then(res => {
      this.setData({ hasEvaluated: !!res.data })
    }).catch(() => {})
  },
  goTask() {
    if (this.data.order && this.data.order.taskId) {
      wx.navigateTo({ url: '/pages/task/detail?id=' + this.data.order.taskId })
    }
  },

  // --- Complete by verify code ---
  openCodeModal() { this.setData({ showCodeModal: true, verifyCodeInput: '' }) },
  closeCodeModal() { this.setData({ showCodeModal: false }) },
  onCodeInput(e) { this.setData({ verifyCodeInput: e.detail.value }) },
  confirmCode() {
    if (!this.data.verifyCodeInput) return wx.showToast({ title: '请输入核销码', icon: 'none' })
    wx.showLoading({ title: '核销中' })
    request({
      url: '/api/order/' + this.data.order.id + '/complete-by-code', method: 'POST',
      data: { verifyCode: this.data.verifyCodeInput, userId: String(getUserId()) }
    }).then(() => {
      wx.hideLoading()
      this.setData({ showCodeModal: false })
      wx.showToast({ title: '核销成功', icon: 'success' })
      this.loadOrder(this.data.order.id)
    }).catch(() => wx.hideLoading())
  },

  // --- Complete by photo ---
  uploadPhoto() {
    wx.chooseImage({
      count: 1, sizeType: ['compressed'],
      success: (res) => {
        wx.showLoading({ title: '上传中' })
        const app = getApp()
        wx.uploadFile({
          url: (app.globalData.baseUrl || 'http://localhost:8085') + '/api/file/upload',
          filePath: res.tempFilePaths[0],
          name: 'file',
          header: { 'Authorization': wx.getStorageSync('token') ? 'Bearer ' + wx.getStorageSync('token') : '' },
          success: (uploadRes) => {
            const data = JSON.parse(uploadRes.data)
            if (data.code === 200) {
              request({
                url: '/api/order/' + this.data.order.id + '/complete-by-photo', method: 'POST',
                data: { photoUrl: data.data, userId: String(getUserId()) }
              }).then(() => {
                wx.hideLoading()
                wx.showToast({ title: '完成确认成功', icon: 'success' })
                this.loadOrder(this.data.order.id)
              }).catch(() => wx.hideLoading())
            } else {
              wx.hideLoading()
              wx.showToast({ title: '上传失败', icon: 'none' })
            }
          },
          fail: () => { wx.hideLoading(); wx.showToast({ title: '上传失败', icon: 'none' }) }
        })
      }
    })
  },

  // --- Location ---
  goLocation() {
    wx.navigateTo({ url: '/pages/order/location?orderId=' + this.data.order.id })
  },

  // --- Evaluate ---
  goEvaluate() {
    wx.navigateTo({ url: '/pages/order/evaluate?orderId=' + this.data.order.id })
  },

  // --- Preview photo ---
  previewPhoto() {
    if (this.data.order.completePhoto) {
      const app = getApp()
      const baseUrl = app.globalData.baseUrl || 'http://localhost:8085'
      wx.previewImage({ urls: [baseUrl + this.data.order.completePhoto] })
    }
  }
})
