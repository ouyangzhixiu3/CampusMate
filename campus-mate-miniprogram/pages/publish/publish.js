const request = require('../../utils/request')

Page({
  data: {
    categories: ['学习', '吃饭', '运动', '项目', '游戏', '考研'],
    categoryIndex: 0,
    form: {
      title: '',
      description: '',
      location: '',
      date: '',
      time: '',
      endDate: '',
      endTime: '',
      maxPeople: 2
    }
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ [`form.${field}`]: e.detail.value })
  },

  onCategoryChange(e) {
    this.setData({ categoryIndex: Number(e.detail.value) })
  },

  onDateChange(e) {
    this.setData({ 'form.date': e.detail.value })
  },

  onTimeChange(e) {
    this.setData({ 'form.time': e.detail.value })
  },

  onEndDateChange(e) {
    this.setData({ 'form.endDate': e.detail.value })
  },

  onEndTimeChange(e) {
    this.setData({ 'form.endTime': e.detail.value })
  },

  submit() {
    const { form, categories, categoryIndex } = this.data
    if (!form.title.trim()) {
      wx.showToast({ title: '请填写标题', icon: 'none' })
      return
    }
    const startTime = form.date && form.time ? `${form.date} ${form.time}:00` : null
    const endTime = form.endDate && form.endTime ? `${form.endDate} ${form.endTime}:00` : null
    if (!startTime) {
      wx.showToast({ title: '请选择开始时间', icon: 'none' })
      return
    }
    if (!endTime) {
      wx.showToast({ title: '请选择结束时间', icon: 'none' })
      return
    }
    if (new Date(endTime.replace(/-/g, '/')).getTime() <= new Date(startTime.replace(/-/g, '/')).getTime()) {
      wx.showToast({ title: '结束时间必须晚于开始时间', icon: 'none' })
      return
    }
    getApp().ensureLogin().then((user) => {
      if (!user) {
        wx.showToast({ title: '请先登录', icon: 'none' })
        return
      }
      request.post('/posts', {
        title: form.title,
        category: categories[categoryIndex],
        description: form.description,
        location: form.location,
        startTime,
        endTime,
        maxPeople: Number(form.maxPeople)
      }).then(() => {
        wx.showToast({ title: '发布成功', icon: 'success' })
        this.resetForm()
        wx.switchTab({ url: '/pages/index/index' })
      })
    })
  },

  resetForm() {
    this.setData({
      categoryIndex: 0,
      form: {
        title: '',
        description: '',
        location: '',
        date: '',
        time: '',
        endDate: '',
        endTime: '',
        maxPeople: 2
      }
    })
  }
})
