const request = require('../../utils/request')

Page({
  data: {
    genders: ['未知', '男', '女'],
    saving: false,
    form: {
      nickname: '',
      avatarUrl: '',
      school: '',
      college: '',
      grade: '',
      gender: 0,
      bio: '',
      tags: ''
    }
  },

  onLoad() {
    getApp().ensureLogin().then((user) => {
      if (!user) return
      this.setData({
        form: {
          nickname: user.nickname || '',
          avatarUrl: user.avatarUrl || '',
          school: user.school || '',
          college: user.college || '',
          grade: user.grade || '',
          gender: user.gender || 0,
          bio: user.bio || '',
          tags: user.tags || ''
        }
      })
    })
  },

  onInput(e) {
    this.setData({ [`form.${e.currentTarget.dataset.field}`]: e.detail.value })
  },

  onGenderChange(e) {
    this.setData({ 'form.gender': Number(e.detail.value) })
  },

  save() {
    if (this.data.saving) {
      return
    }
    getApp().ensureLogin().then((user) => {
      if (!user) return
      const form = {
        ...this.data.form,
        nickname: (this.data.form.nickname || '').trim(),
        school: (this.data.form.school || '').trim(),
        college: (this.data.form.college || '').trim(),
        grade: (this.data.form.grade || '').trim(),
        bio: (this.data.form.bio || '').trim(),
        tags: (this.data.form.tags || '').trim(),
        gender: Number(this.data.form.gender || 0)
      }
      if (!form.nickname) {
        wx.showToast({ title: '请填写昵称', icon: 'none' })
        return
      }
      this.setData({ saving: true })
      request.put('/users/profile', form).then((updated) => {
        getApp().setUserInfo(updated)
        this.setData({ saving: false })
        wx.showToast({ title: '已保存', icon: 'success' })
        wx.navigateBack()
      }).catch((err) => {
        this.setData({ saving: false })
        wx.showModal({
          title: '保存失败',
          content: err && err.message ? err.message : '请确认后端正在运行，再重试',
          showCancel: false
        })
      })
    }).catch(() => {
      wx.showToast({ title: '登录状态异常', icon: 'none' })
    })
  }
})
