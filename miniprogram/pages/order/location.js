const { request } = require('../../utils/request')
const { formatTime } = require('../../utils/format')

Page({
  data: {
    orderId: null,
    order: null,
    latitude: 36.0087,
    longitude: 103.9655,
    markers: [],
    runnerName: '',
    updateTime: '',
    hasLocation: false,
    polyline: [],
    pickupAddress: '',
    deliveryAddress: '',
    includePoints: []
  },
  _timer: null,
  _active: false,
  _pickupMarker: null,
  _deliveryMarker: null,
  _hasFitted: false,
  onLoad(options) {
    if (options.orderId) {
      this.setData({ orderId: Number(options.orderId) })
      this.loadOrder()
    }
  },
  onShow() {
    this._active = true
    if (this.data.orderId) this.startPolling()
  },
  onHide() {
    this.stopPolling()
  },
  onUnload() {
    this.stopPolling()
  },
  startPolling() {
    this.stopPolling()
    this._active = true
    this.pollLocation()
    this._timer = setInterval(() => {
      if (this._active) this.pollLocation()
    }, 3000)
  },
  stopPolling() {
    this._active = false
    if (this._timer) {
      clearInterval(this._timer)
      this._timer = null
    }
  },
  loadOrder() {
    request({ url: '/api/order/' + this.data.orderId }).then(res => {
      const o = res.data
      this.setData({
        order: o,
        runnerName: o.accepterNickname || '跑腿员'
      })
    })
    request({ url: '/api/order/' + this.data.orderId + '/start-tracking', method: 'POST' })
  },
  pollLocation() {
    if (!this._active) return
    request({ url: '/api/order/' + this.data.orderId + '/location' }).then(res => {
      if (!this._active) return
      const d = res.data
      if (!d) return

      if (d.pickupAddress && !this.data.pickupAddress) {
        this.setData({
          pickupAddress: d.pickupAddress,
          deliveryAddress: d.deliveryAddress || ''
        })
      }

      if (d.pickupLatitude && d.pickupLongitude && !this._pickupMarker) {
        this._pickupMarker = {
          id: 10,
          latitude: Number(d.pickupLatitude),
          longitude: Number(d.pickupLongitude),
          width: 30, height: 30,
          iconPath: '/images/tab-home-active.png',
          callout: { content: '取件: ' + (d.pickupAddress || ''), display: 'ALWAYS', fontSize: 12, borderRadius: 6, padding: 6, bgColor: '#fff3e6', color: '#e6860a' }
        }
      }
      if (d.deliveryLatitude && d.deliveryLongitude && !this._deliveryMarker) {
        this._deliveryMarker = {
          id: 11,
          latitude: Number(d.deliveryLatitude),
          longitude: Number(d.deliveryLongitude),
          width: 30, height: 30,
          iconPath: '/images/tab-order-active.png',
          callout: { content: '送达: ' + (d.deliveryAddress || ''), display: 'ALWAYS', fontSize: 12, borderRadius: 6, padding: 6, bgColor: '#e8f8ef', color: '#2ea44f' }
        }
      }

      const markers = []
      const updateData = {}

      if (d.latitude && d.longitude) {
        const lat = Number(d.latitude)
        const lng = Number(d.longitude)

        let points = []
        if (this.data.polyline.length > 0 && this.data.polyline[0].points) {
          points = this.data.polyline[0].points.slice(-30)
        }
        points.push({ latitude: lat, longitude: lng })

        markers.push({
          id: 1,
          latitude: lat,
          longitude: lng,
          width: 40, height: 40,
          iconPath: '/images/tab-user-active.png',
          callout: {
            content: this.data.runnerName + ' 正在配送',
            display: 'ALWAYS', fontSize: 13, borderRadius: 8, padding: 8,
            bgColor: '#ffffff', color: '#323233', borderWidth: 0.5, borderColor: '#e0e0e0'
          }
        })

        Object.assign(updateData, {
          latitude: lat,
          longitude: lng,
          hasLocation: true,
          updateTime: formatTime(d.updateTime),
          runnerName: d.accepterNickname || this.data.runnerName,
          polyline: [{ points: points, color: '#2ea44f', width: 4 }]
        })
      }

      if (this._pickupMarker) markers.push(this._pickupMarker)
      if (this._deliveryMarker) markers.push(this._deliveryMarker)

      if (markers.length > 0) {
        updateData.markers = markers
        if (!this._hasFitted && markers.length >= 2) {
          updateData.includePoints = markers.map(m => ({
            latitude: m.latitude,
            longitude: m.longitude
          }))
          this._hasFitted = true
        }
      }
      if (Object.keys(updateData).length > 0) {
        this.setData(updateData)
      }
    }).catch(() => {})
  },
  callRunner() {
    wx.showModal({
      title: '提示',
      content: '当前为模拟演示环境，暂不支持拨打电话功能',
      showCancel: false,
      confirmText: '我知道了'
    })
  }
})
