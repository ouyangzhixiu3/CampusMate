Component({
  properties: {
    post: {
      type: Object,
      value: {}
    },
    currentUserId: {
      type: Number,
      value: 0
    },
    showJoinedBadge: {
      type: Boolean,
      value: false
    }
  },
  data: {
    isOwner: false
  },
  observers: {
    'post.userId,currentUserId,post.joined': function (postUserId, currentUserId) {
      this.setData({ isOwner: Number(postUserId) === Number(currentUserId) })
    }
  },
  methods: {
    handleTap() {
      this.triggerEvent('tapcard', { id: this.data.post.id })
    }
  }
})
