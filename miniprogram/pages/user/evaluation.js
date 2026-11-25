const { request } = require('../../utils/request')
const { checkLogin, getUserId } = require('../../utils/auth')
const { formatTime } = require('../../utils/format')

Page({
  data: { list: [] },
  onShow() {
    if (!checkLogin()) return
    this.loadList()
  },
  loadList() {
    request({ url: '/api/evaluation/my', data: { userId: getUserId(), page: 1, size: 50 } }).then(res => {
      const list = (res.data?.list || []).map(e => ({ ...e, createTime: formatTime(e.createTime) }))
      this.setData({ list })
    })
  }
})
