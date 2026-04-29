const request = require('../../utils/request')

Page({
  data: {
    postId: null,
    publisher: null,
    members: []
  },

  onLoad(options) {
    this.setData({ postId: options.postId })
    this.loadMembers()
  },

  loadMembers() {
    request.get(`/posts/${this.data.postId}/members`).then((data) => {
      this.setData({ publisher: data.publisher, members: data.members || [] })
    })
  }
})
