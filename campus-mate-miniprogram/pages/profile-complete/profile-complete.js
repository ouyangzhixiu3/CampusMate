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
          nickname: user.nickname === '新用户' ? '' : (user.nickname || ''),
          avatarUrl: user.avatarUrl || '',
          school: user.school || '深圳技术大学',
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
    if (this.data.saving) return
    const form = this.normalizedForm()
    if (!form.nickname || !form.school || !form.college || !form.grade || !form.tags) {
      wx.showToast({ title: '请完善必填资料', icon: 'none' })
      return
    }
    this.setData({ saving: true })
    request.put('/users/profile', form).then((updated) => {
      getApp().setUserInfo(updated)
      wx.showToast({ title: '已保存', icon: 'success' })
      wx.switchTab({ url: '/pages/index/index' })
      this.setData({ saving: false })
    }).catch(() => {
      this.setData({ saving: false })
    })
  },

  normalizedForm() {
    const form = this.data.form
    return {
      ...form,
      nickname: (form.nickname || '').trim(),
      school: (form.school || '').trim(),
      college: (form.college || '').trim(),
      grade: (form.grade || '').trim(),
      bio: (form.bio || '').trim(),
      tags: (form.tags || '').trim(),
      gender: Number(form.gender || 0)
    }
  }
})
