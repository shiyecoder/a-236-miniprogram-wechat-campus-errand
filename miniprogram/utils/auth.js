/**
 * 登录态检查工具
 * 判断是否已登录，未登录则跳转登录页
 */
function checkLogin() {
  const token = wx.getStorageSync('token')
  const user = wx.getStorageSync('wxUserInfo')
  if (token && user) {
    return true
  }
  wx.navigateTo({ url: '/pages/user/login' })
  return false
}

function getUserId() {
  const user = wx.getStorageSync('wxUserInfo')
  return user ? user.id : null
}

function getUserInfo() {
  return wx.getStorageSync('wxUserInfo') || null
}

function logout() {
  wx.removeStorageSync('token')
  wx.removeStorageSync('wxUserInfo')
}

module.exports = { checkLogin, getUserId, getUserInfo, logout }
