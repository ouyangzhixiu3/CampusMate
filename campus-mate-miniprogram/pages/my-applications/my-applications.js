const request = require('../../utils/request')

Page({
  data: {
    applications: []
  },

  onShow() {
    this.loadApplications()
  },

  loadApplications() {
    getApp().ensureLogin().then((user) => {
      if (!user) return
      request.get('/me/applications').then((applications) => {
        this.setData({ applications })
      })
    })
  },

  quit(e) {
    const joinId = e.currentTarget.dataset.id
    getApp().ensureLogin().then(() => {
      request.put(`/joins/${joinId}/quit`).then(() => {
        wx.showToast({ title: '已退出', icon: 'success' })
        this.loadApplications()
      })
    })
  },

  withdraw(e) {
    const joinId = e.currentTarget.dataset.id
    getApp().ensureLogin().then(() => {
      request.put(`/joins/${joinId}/withdraw`).then(() => {
        wx.showToast({ title: '已撤回', icon: 'success' })
        this.loadApplications()
      })
    })
  },

  reapply(e) {
    const postId = e.currentTarget.dataset.postid
    getApp().ensureLogin().then(() => {
      request.post(`/posts/${postId}/join`, {
        message: '我想重新申请'
      }).then(() => {
        wx.showToast({ title: '已重新申请', icon: 'success' })
        this.loadApplications()
      })
    })
  },

  goDetail(e) {
    wx.navigateTo({ url: `/pages/detail/detail?id=${e.currentTarget.dataset.postid}` })
  }
})
