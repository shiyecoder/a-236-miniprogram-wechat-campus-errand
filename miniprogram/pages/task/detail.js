const { request } = require('../../utils/request')
const { checkLogin, getUserId } = require('../../utils/auth')
const { formatTime } = require('../../utils/format')

const statusMap = { 0: '待接单', 1: '已接单', 2: '进行中', 3: '已完成', 4: '已取消' }
const typeMap = { delivery: '代取快递', express: '代寄快递', buy: '代购', other: '其他' }

Page({
  data: {
    task: null,
    currentUserId: null,
    locationTimer: null
  },
  onLoad(options) {
    if (options.id) this.loadTask(options.id)
  },
  onShow() {
    this.setData({ currentUserId: getUserId() })
    if (this.data.task) this.loadTask(this.data.task.id)
  },
  onUnload() {
    if (this.data.locationTimer) clearInterval(this.data.locationTimer)
  },
  loadTask(id) {
    request({ url: '/api/task/' + id }).then(res => {
      const t = res.data
      this.setData({
        currentUserId: getUserId(),
        task: {
          ...t,
          statusName: statusMap[t.status],
          typeName: typeMap[t.taskType] || t.taskType,
          createTime: formatTime(t.createTime),
          acceptTime: formatTime(t.acceptTime),
          completeTime: formatTime(t.completeTime)
        }
      })
      this.startLocationReport()
    })
  },
  startLocationReport() {
    if (this.data.locationTimer) clearInterval(this.data.locationTimer)
    const t = this.data.task
    const uid = getUserId()
    if (t && t.status === 2 && uid && uid === t.accepterId) {
      request({ url: '/api/order/list', data: { userId: uid, page: 1, size: 1 } }).then(res => {
        const orders = res.data?.list || []
        const order = orders.find(o => o.taskId === t.id && o.status === 1)
        if (order) {
          this.orderId = order.id
          this.doReportLocation()
          const timer = setInterval(() => this.doReportLocation(), 10000)
          this.setData({ locationTimer: timer })
        }
      })
    }
  },
  doReportLocation() {
    if (!this.orderId) return
    wx.getLocation({
      type: 'gcj02',
      success: (res) => {
        request({
          url: '/api/order/' + this.orderId + '/location', method: 'POST',
          data: { latitude: String(res.latitude), longitude: String(res.longitude) }
        })
      }
    })
  },
  handleAccept() {
    if (!checkLogin()) return
    const userId = getUserId()
    wx.showModal({
      title: '确认接单', content: '确定要接受这个任务吗？',
      success: (res) => {
        if (!res.confirm) return
        wx.showLoading({ title: '接单中' })
        request({
          url: '/api/task/' + this.data.task.id + '/accept', method: 'POST',
          data: { accepterId: userId }
        }).then(() => {
          wx.hideLoading()
          wx.showToast({ title: '接单成功', icon: 'success' })
          this.loadTask(this.data.task.id)
        }).catch(() => wx.hideLoading())
      }
    })
  },
  handleCancel() {
    if (!checkLogin()) return
    wx.showModal({
      title: '确认取消', content: '确定要取消这个任务吗？如果已支付将自动退款。',
      success: (res) => {
        if (!res.confirm) return
        wx.showLoading({ title: '取消中' })
        request({
          url: '/api/task/' + this.data.task.id + '/cancel', method: 'POST',
          data: { userId: getUserId() }
        }).then(() => {
          wx.hideLoading()
          wx.showToast({ title: '已取消', icon: 'success' })
          this.loadTask(this.data.task.id)
        }).catch(() => wx.hideLoading())
      }
    })
  },
  openMap(e) {
    const type = e.currentTarget.dataset.type
    const t = this.data.task
    let lat, lng, name
    if (type === 'pickup') {
      lat = t.pickupLatitude; lng = t.pickupLongitude; name = t.pickupAddress
    } else {
      lat = t.deliveryLatitude; lng = t.deliveryLongitude; name = t.deliveryAddress
    }
    if (!lat || !lng) return
    wx.openLocation({
      latitude: Number(lat),
      longitude: Number(lng),
      name: name || '',
      scale: 16
    })
  },
  goOrder() {
    request({ url: '/api/order/list', data: { userId: getUserId(), page: 1, size: 50 } }).then(res => {
      const orders = res.data?.list || []
      const order = orders.find(o => o.taskId === this.data.task.id)
      if (order) wx.navigateTo({ url: '/pages/order/detail?id=' + order.id })
      else wx.showToast({ title: '未找到关联订单', icon: 'none' })
    })
  }
})
