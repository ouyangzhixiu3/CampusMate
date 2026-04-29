const request = require('../../utils/request')

Page({
  data: { notifications: [] },

  onShow() {
    this.loadNotifications()
  },

  loadNotifications() {
    getApp().ensureLogin().then((user) => {
      if (!user) return
      request.get('/me/notifications').then((notifications) => {
        this.setData({ notifications })
      })
    })
  },

  read(e) {
    const id = e.currentTarget.dataset.id
    getApp().ensureLogin().then(() => {
      request.put(`/notifications/${id}/read`).then(() => this.loadNotifications())
    })
  },

  readAll() {
    getApp().ensureLogin().then(() => {
      request.put('/me/notifications/read-all').then(() => this.loadNotifications())
    })
  }
})
