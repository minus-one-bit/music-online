import { defineStore } from 'pinia'
import { authApi } from '../api'
import { getToken, setToken } from '../api/http'
import type { UserProfile } from '../api/types'

interface AuthState {
  token: string | null
  user: UserProfile | null
  loaded: boolean
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    token: getToken(),
    user: null,
    loaded: false
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    isAdmin: (state) => state.user?.role === 'ADMIN'
  },
  actions: {
    async login(email: string, password: string) {
      const response = await authApi.login(email, password)
      this.token = response.data.accessToken
      this.user = response.data.user
      setToken(this.token)
      this.loaded = true
    },
    async register(payload: { username: string; email: string; password: string; displayName?: string }) {
      const response = await authApi.register(payload)
      this.token = response.data.accessToken
      this.user = response.data.user
      setToken(this.token)
      this.loaded = true
    },
    async fetchMe() {
      if (!this.token) {
        this.loaded = true
        return
      }
      try {
        const response = await authApi.me()
        this.user = response.data
      } catch {
        this.logout()
      } finally {
        this.loaded = true
      }
    },
    async logout() {
      try {
        if (this.token) {
          await authApi.logout()
        }
      } catch {
        // 即使服务端登出失败，也清理本地状态
      }
      this.token = null
      this.user = null
      setToken(null)
    }
  }
})
