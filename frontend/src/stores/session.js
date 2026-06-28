import { defineStore } from 'pinia'
import { api } from '../services/api'

const savedUser = localStorage.getItem('cafe-user')

export const useSessionStore = defineStore('session', {
  state: () => ({
    user: savedUser ? JSON.parse(savedUser) : null
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.user),
    isAdmin: (state) => state.user?.role === 'ADMIN'
  },
  actions: {
    async login(credentials) {
      const user = await api.login(credentials)
      this.user = user
      localStorage.setItem('cafe-user', JSON.stringify(user))
      return user
    },
    logout() {
      this.user = null
      localStorage.removeItem('cafe-user')
    }
  }
})
