const request = require('../../utils/request')

Page({
  data: {
    postId: null,
    applications: []
  },

  onLoad(options) {
    this.setData({ postId: options.postId })
  },

  onShow() {
    this.loadApplications()
  },

  loadApplications() {
    if (!this.data.postId) return
    getApp().ensureLogin().then((user) => {
      if (!user) return
      request.get(`/posts/${this.data.postId}/applications`).then((applications) => {
        this.setData({ applications })
      })
    })
  },

  approve(e) {
    this.handleAction(e.currentTarget.dataset.id, 'approve')
  },

  reject(e) {
    this.handleAction(e.currentTarget.dataset.id, 'reject')
  },

  handleAction(joinId, action) {
    getApp().ensureLogin().then(() => {
      request.put(`/joins/${joinId}/${action}`).then(() => {
        wx.showToast({ title: action === 'approve' ? '已通过' : '已拒绝', icon: 'success' })
        this.loadApplications()
      })
    })
  }
})
