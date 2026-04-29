const request = require('../../utils/request')

Page({
  data: {
    posts: []
  },

  onShow() {
    getApp().ensureLogin().then((user) => {
      if (!user) {
        return
      }
      request.get('/me/posts').then((posts) => {
        this.setData({ posts })
      })
    })
  },

  goDetail(e) {
    wx.navigateTo({ url: `/pages/detail/detail?id=${e.detail.id}` })
  },

  goApplications(e) {
    wx.navigateTo({ url: `/pages/applications/applications?postId=${e.currentTarget.dataset.id}` })
  },

  goMembers(e) {
    wx.navigateTo({ url: `/pages/members/members?postId=${e.currentTarget.dataset.id}` })
  },

  finishPost(e) {
    this.updatePostStatus(e.currentTarget.dataset.id, 'finish', '确认结束活动？')
  },

  cancelPost(e) {
    this.updatePostStatus(e.currentTarget.dataset.id, 'cancel', '确认取消活动？')
  },

  updatePostStatus(postId, action, content) {
    wx.showModal({
      title: '操作确认',
      content,
      success: (res) => {
        if (!res.confirm) return
        getApp().ensureLogin().then(() => {
          request.put(`/posts/${postId}/${action}`).then(() => {
            wx.showToast({ title: '操作成功', icon: 'success' })
            this.onShow()
          })
        })
      }
    })
  }
})
