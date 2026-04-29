Page({
  data: {
    loading: false,
    devUsers: [
      { nickname: '欧阳同学', code: 'dev_ouyang' },
      { nickname: '林一同学', code: 'dev_linyi' },
      { nickname: '程曦同学', code: 'dev_chengxi' }
    ]
  },

  onLoad() {
    getApp().checkLogin()
  },

  wxLogin() {
    if (this.data.loading) return
    this.setData({ loading: true })
    getApp().loginWithWx().then((loginData) => {
      wx.showToast({ title: '登录成功', icon: 'success' })
      getApp().redirectAfterLogin(loginData.userInfo)
      this.setData({ loading: false })
    }).catch(() => {
      this.setData({ loading: false })
      wx.showToast({ title: '登录失败', icon: 'none' })
    })
  },

  devLogin(e) {
    if (this.data.loading) return
    const code = e.currentTarget.dataset.code
    this.setData({ loading: true })
    getApp().loginWithCode(code).then((loginData) => {
      wx.showToast({ title: '登录成功', icon: 'success' })
      getApp().redirectAfterLogin(loginData.userInfo)
      this.setData({ loading: false })
    }).catch(() => {
      this.setData({ loading: false })
      wx.showToast({ title: '登录失败', icon: 'none' })
    })
  }
})
