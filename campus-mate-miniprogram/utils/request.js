const { baseUrl } = require('./config')

function getCurrentRoute() {
  const pages = getCurrentPages()
  return pages.length ? pages[pages.length - 1].route : ''
}

function handleUnauthorized(message, options) {
  wx.removeStorageSync('token')
  wx.removeStorageSync('userInfo')
  wx.removeStorageSync('userId')
  const app = getApp()
  if (app && app.globalData) {
    app.globalData.userInfo = null
  }
  if (options.skipAuthRedirect) {
    return
  }
  if (options.showError !== false) {
    wx.showToast({ title: message || '请先登录', icon: 'none' })
  }
  if (getCurrentRoute() !== 'pages/login/login') {
    setTimeout(() => {
      wx.reLaunch({ url: '/pages/login/login' })
    }, 300)
  }
}

function request(options) {
  if (!options.silent) {
    wx.showLoading({ title: '加载中', mask: true })
  }
  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('token')
    const header = {
      'content-type': 'application/json',
      ...(options.header || {})
    }
    if (token) {
      header.Authorization = `Bearer ${token}`
    }

    wx.request({
      url: baseUrl + options.url,
      method: options.method || 'GET',
      data: options.data || {},
      header,
      success(res) {
        const body = res.data || {}
        if (res.statusCode === 401 || body.code === 401) {
          handleUnauthorized(body.message, options)
          reject(body)
          return
        }
        if (body.code === 200) {
          resolve(body.data)
          return
        }
        if (options.showError !== false) {
          wx.showToast({ title: body.message || '请求失败', icon: 'none' })
        }
        reject(body)
      },
      fail(err) {
        if (options.showError !== false) {
          wx.showToast({ title: '后端连接失败', icon: 'none' })
        }
        reject(err)
      },
      complete() {
        if (!options.silent) {
          wx.hideLoading()
        }
      }
    })
  })
}

module.exports = {
  get(url, data, options = {}) {
    return request({ url, method: 'GET', data, ...options })
  },
  post(url, data, options = {}) {
    return request({ url, method: 'POST', data, ...options })
  },
  put(url, data, options = {}) {
    return request({ url, method: 'PUT', data, ...options })
  }
}
