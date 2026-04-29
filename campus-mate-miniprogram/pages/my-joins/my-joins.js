const request = require('../../utils/request')

Page({
  data: {
    userId: 0,
    posts: []
  },

  onShow() {
    getApp().ensureLogin().then((user) => {
      if (!user) {
        return
      }
      this.setData({ userId: Number(user.id) })
      request.get('/me/joins').then((posts) => {
        this.setData({ posts })
      })
    })
  },

  goDetail(e) {
    wx.navigateTo({ url: `/pages/detail/detail?id=${e.detail.id}` })
  }
})
