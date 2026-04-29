Page({
  data: {
    userInfo: {}
  },

  onShow() {
    getApp().ensureLogin().then((userInfo) => {
      this.setData({ userInfo: userInfo || {} })
    })
  },

  logout() {
    wx.showModal({
      title: '退出登录',
      content: '确认退出当前账号？',
      success: (res) => {
        if (!res.confirm) return
        getApp().logout()
      }
    })
  }
})
