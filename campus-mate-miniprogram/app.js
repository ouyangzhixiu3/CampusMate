const TOKEN_KEY = 'token'
const USER_KEY = 'userInfo'

App({
  globalData: {
    userInfo: null
  },

  onLaunch() {
    this.checkLogin()
  },

  currentRoute() {
    const pages = getCurrentPages()
    return pages.length ? pages[pages.length - 1].route : ''
  },

  setUserInfo(userInfo) {
    this.globalData.userInfo = userInfo || null
    if (userInfo) {
      wx.setStorageSync(USER_KEY, userInfo)
      wx.setStorageSync('userId', userInfo.id)
    } else {
      wx.removeStorageSync(USER_KEY)
      wx.removeStorageSync('userId')
    }
  },

  setLoginSession(loginData) {
    wx.setStorageSync(TOKEN_KEY, loginData.token)
    this.setUserInfo(loginData.userInfo)
  },

  clearLoginCache() {
    this.globalData.userInfo = null
    wx.removeStorageSync(TOKEN_KEY)
    wx.removeStorageSync(USER_KEY)
    wx.removeStorageSync('userId')
    wx.removeStorageSync('loginVersion')
  },

  redirectToLogin() {
    if (this.currentRoute() !== 'pages/login/login') {
      wx.reLaunch({ url: '/pages/login/login' })
    }
  },

  redirectAfterLogin(userInfo) {
    if (!userInfo) {
      this.redirectToLogin()
      return
    }
    if (Number(userInfo.profileCompleted) === 1) {
      wx.switchTab({ url: '/pages/index/index' })
      return
    }
    if (this.currentRoute() !== 'pages/profile-complete/profile-complete') {
      wx.reLaunch({ url: '/pages/profile-complete/profile-complete' })
    }
  },

  checkLogin(options = {}) {
    const redirect = options.redirect !== false
    const token = wx.getStorageSync(TOKEN_KEY)
    if (!token) {
      this.setUserInfo(null)
      if (redirect) {
        this.redirectToLogin()
      }
      return Promise.resolve(null)
    }

    const request = require('./utils/request')
    return request.get('/auth/me', {}, { silent: true, showError: false }).then((userInfo) => {
      this.setUserInfo(userInfo)
      if (redirect) {
        const route = this.currentRoute()
        const completed = Number(userInfo.profileCompleted) === 1
        if (!completed && route !== 'pages/profile-complete/profile-complete') {
          wx.reLaunch({ url: '/pages/profile-complete/profile-complete' })
        } else if (completed && (route === 'pages/login/login' || route === 'pages/profile-complete/profile-complete')) {
          wx.switchTab({ url: '/pages/index/index' })
        }
      }
      return userInfo
    }).catch(() => {
      this.clearLoginCache()
      if (redirect) {
        this.redirectToLogin()
      }
      return null
    })
  },

  ensureLogin() {
    return this.checkLogin()
  },

  loginWithCode(code) {
    const request = require('./utils/request')
    return request.post('/auth/wx-login', { code }, { skipAuthRedirect: true }).then((loginData) => {
      this.setLoginSession(loginData)
      return loginData
    })
  },

  loginWithWx() {
    return new Promise((resolve, reject) => {
      wx.login({
        success: (res) => {
          if (!res.code) {
            reject(new Error('微信登录 code 获取失败'))
            return
          }
          this.loginWithCode(res.code).then(resolve).catch(reject)
        },
        fail: reject
      })
    })
  },

  switchMockUser(nickname) {
    const codeMap = {
      '欧阳同学': 'dev_ouyang',
      '林一同学': 'dev_linyi',
      '程曦同学': 'dev_chengxi'
    }
    const code = codeMap[nickname] || `dev_${Date.now()}`
    this.clearLoginCache()
    return this.loginWithCode(code).then((loginData) => {
      this.redirectAfterLogin(loginData.userInfo)
      return loginData.userInfo
    })
  },

  logout() {
    const request = require('./utils/request')
    return request.post('/auth/logout', {}, { showError: false }).catch(() => null).then(() => {
      this.clearLoginCache()
      this.redirectToLogin()
    })
  }
})
