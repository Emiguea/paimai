import { reactive, computed } from 'vue'

const state = reactive({
  currentUser: null,
  isAuthenticated: false
})

const userStore = {
  state,
  
  isLoggedIn: computed(() => state.isAuthenticated),
  
  currentUserId: computed(() => state.currentUser?.id || null),
  
  init() {
    const savedUser = localStorage.getItem('currentUser')
    if (savedUser) {
      try {
        state.currentUser = JSON.parse(savedUser)
        state.isAuthenticated = true
      } catch (e) {
        console.error('Failed to parse saved user:', e)
        this.clearUser()
      }
    }
  },
  
  login(user) {
    if (!user || !user.id) {
      throw new Error('Invalid user data: id is required')
    }
    
    state.currentUser = {
      id: user.id,
      username: user.username || '',
      nickname: user.nickname || user.username || '',
      role: user.role || 'BUYER',
      avatar: user.avatar || null
    }
    state.isAuthenticated = true
    
    localStorage.setItem('currentUser', JSON.stringify(state.currentUser))
  },
  
  logout() {
    this.clearUser()
  },
  
  clearUser() {
    state.currentUser = null
    state.isAuthenticated = false
    localStorage.removeItem('currentUser')
  },
  
  getCurrentUserId() {
    if (!state.currentUser) {
      console.warn('getCurrentUserId called but no user logged in!')
      return null
    }
    return state.currentUser.id
  },
  
  requireUserId() {
    const userId = this.getCurrentUserId()
    if (!userId) {
      throw new Error('用户未登录，请先登录')
    }
    return userId
  }
}

userStore.init()

export default userStore
