const request = require('../../utils/request')

Page({
  data: {
    id: null,
    post: null,
    user: null,
    isOwner: false,
    myApplication: null,
    joinMessage: ''
  },

  onLoad(options) {
    this.setData({ id: options.id })
    this.loadDetail()
  },

  loadDetail() {
    getApp().ensureLogin().then((user) => {
      if (!user) return
      request.get(`/posts/${this.data.id}`).then((post) => {
        const isOwner = Number(post.userId) === Number(user.id)
        this.setData({ post, user, isOwner, myApplication: null })
        if (!isOwner) {
          this.loadMyApplication()
        }
      })
    })
  },

  loadMyApplication() {
    request.get('/me/applications').then((applications) => {
      const myApplication = (applications || []).find((item) => Number(item.postId) === Number(this.data.id))
      this.setData({ myApplication: myApplication || null })
    })
  },

  onMessageInput(e) {
    this.setData({ joinMessage: e.detail.value })
  },

  joinPost() {
    const post = this.data.post
    if (!post) {
      return
    }
    getApp().ensureLogin().then((user) => {
      if (!user) {
        wx.showToast({ title: '请先登录', icon: 'none' })
        return
      }
      if (Number(post.userId) === Number(user.id)) {
        wx.showToast({ title: '不能加入自己的帖子', icon: 'none' })
        return
      }
      request.post(`/posts/${post.id}/join`, {
        message: this.data.joinMessage || '我想加入'
      }).then(() => {
        wx.showToast({ title: '已提交申请', icon: 'success' })
        this.loadDetail()
      })
    })
  },

  quitJoin() {
    const app = this.data.myApplication
    if (!app) return
    getApp().ensureLogin().then(() => {
      request.put(`/joins/${app.id}/quit`).then(() => {
        wx.showToast({ title: '已退出', icon: 'success' })
        this.loadDetail()
      })
    })
  },

  withdrawJoin() {
    const app = this.data.myApplication
    if (!app) return
    getApp().ensureLogin().then(() => {
      request.put(`/joins/${app.id}/withdraw`).then(() => {
        wx.showToast({ title: '已撤回', icon: 'success' })
        this.loadDetail()
      })
    })
  },

  goApplications() {
    wx.navigateTo({ url: `/pages/applications/applications?postId=${this.data.post.id}` })
  },

  goMembers() {
    wx.navigateTo({ url: `/pages/members/members?postId=${this.data.post.id}` })
  },

  finishPost() {
    this.updatePostStatus('finish', '确认结束活动？')
  },

  cancelPost() {
    this.updatePostStatus('cancel', '确认取消活动？')
  },

  updatePostStatus(action, content) {
    wx.showModal({
      title: '操作确认',
      content,
      success: (res) => {
        if (!res.confirm) return
        getApp().ensureLogin().then(() => {
          request.put(`/posts/${this.data.post.id}/${action}`).then(() => {
            wx.showToast({ title: '操作成功', icon: 'success' })
            this.loadDetail()
          })
        })
      }
    })
  }
})
