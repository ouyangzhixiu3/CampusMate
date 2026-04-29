const request = require('../../utils/request')

Page({
  data: {
    categories: ['全部', '学习', '吃饭', '运动', '项目', '游戏', '考研'],
    activeCategory: '全部',
    keyword: '',
    userId: 0,
    joinedPostIds: [],
    posts: []
  },

  onShow() {
    getApp().ensureLogin().then((user) => {
      if (!user) return
      this.setData({ userId: user && user.id ? Number(user.id) : 0 })
      this.loadJoinedPosts().then(() => this.loadPosts())
    })
  },

  loadJoinedPosts() {
    if (!this.data.userId) {
      this.setData({ joinedPostIds: [] })
      return Promise.resolve()
    }
    return request.get('/me/joins').then((posts) => {
      this.setData({ joinedPostIds: (posts || []).map((item) => Number(item.id)) })
    }).catch(() => {
      this.setData({ joinedPostIds: [] })
    })
  },

  loadPosts() {
    const params = {}
    if (this.data.activeCategory !== '全部') {
      params.category = this.data.activeCategory
    }
    if (this.data.keyword.trim()) {
      params.keyword = this.data.keyword.trim()
    }
    request.get('/posts', params).then((posts) => {
      const joinedPostIds = this.data.joinedPostIds
      const userId = this.data.userId
      const markedPosts = (posts || []).map((post) => ({
        ...post,
        joined: joinedPostIds.includes(Number(post.id)) || Number(post.userId) === Number(userId)
      }))
      this.setData({ posts: markedPosts })
    })
  },

  onKeywordInput(e) {
    this.setData({ keyword: e.detail.value })
  },

  onSearch() {
    this.loadPosts()
  },

  selectCategory(e) {
    this.setData({ activeCategory: e.currentTarget.dataset.category }, () => {
      this.loadJoinedPosts().then(() => this.loadPosts())
    })
  },

  goDetail(e) {
    wx.navigateTo({ url: `/pages/detail/detail?id=${e.detail.id}` })
  },

  goPublish() {
    wx.switchTab({ url: '/pages/publish/publish' })
  }
})
