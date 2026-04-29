Page({
  data: {
    userInfo: {},
    mockUsers: ['欧阳同学', '林一同学', '程曦同学']
  },

  onShow() {
    getApp().ensureLogin().then((userInfo) => {
      if (!userInfo) return
      this.setData({ userInfo: userInfo || {} })
    })
  },

  goMyPosts() {
    wx.navigateTo({ url: '/pages/my-posts/my-posts' })
  },

  goMyJoins() {
    wx.navigateTo({ url: '/pages/my-joins/my-joins' })
  },

  goProfileEdit() {
    wx.navigateTo({ url: '/pages/profile-edit/profile-edit' })
  },

  goNotifications() {
    wx.navigateTo({ url: '/pages/notifications/notifications' })
  },

  goMyApplications() {
    wx.navigateTo({ url: '/pages/my-applications/my-applications' })
  },

  goSettings() {
    wx.navigateTo({ url: '/pages/settings/settings' })
  },

  switchUser(e) {
    const nickname = e.currentTarget.dataset.nickname
    getApp().switchMockUser(nickname).then((userInfo) => {
      this.setData({ userInfo: userInfo || {} })
      wx.showToast({ title: `已切换到${nickname}`, icon: 'none' })
    })
  }
})
