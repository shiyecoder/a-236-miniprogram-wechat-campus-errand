const app = getApp()

function request(options) {
  return new Promise((resolve, reject) => {
    wx.request({
      url: (app.globalData.baseUrl || 'http://localhost:8085') + options.url,
      method: options.method || 'GET',
      data: options.data,
      header: {
        'Content-Type': 'application/json',
        'Authorization': wx.getStorageSync('token') ? 'Bearer ' + wx.getStorageSync('token') : '',
        ...options.header
      },
      success(res) {
        if (res.statusCode === 401) {
          wx.removeStorageSync('token')
          wx.removeStorageSync('wxUserInfo')
          wx.showToast({ title: '登录已过期，请重新登录', icon: 'none' })
          setTimeout(() => {
            wx.navigateTo({ url: '/pages/user/login' })
          }, 1500)
          reject(res)
          return
        }
        if (res.statusCode === 200) {
          if (res.data.code === 200) {
            resolve(res.data)
          } else {
            wx.showToast({ title: res.data.message || '请求失败', icon: 'none' })
            reject(res.data)
          }
        } else {
          wx.showToast({ title: '网络错误', icon: 'none' })
          reject(res)
        }
      },
      fail: reject
    })
  })
}

module.exports = { request }
