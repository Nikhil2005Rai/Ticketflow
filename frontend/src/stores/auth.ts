import { ref } from 'vue'
import { defineStore } from 'pinia'
import { authApi } from '@/api/auth'
import { apiError } from '@/api/client'
import type { Credentials, Registration, User } from '@/types/auth'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<User | null>(null)
  const startupError = ref('')

  async function restoreSession() {
    try {
      user.value = await authApi.me()
    } catch (error) {
      const { code, message } = apiError(error)
      if (code !== 'UNAUTHORIZED') startupError.value = message
    }
  }

  async function login(credentials: Credentials) {
    user.value = await authApi.login(credentials)
  }

  async function register(details: Registration) {
    user.value = await authApi.register(details)
  }

  async function logout() {
    await authApi.logout()
    user.value = null
  }

  return { user, startupError, restoreSession, login, register, logout }
})
