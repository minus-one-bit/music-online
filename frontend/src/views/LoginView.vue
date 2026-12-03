<template>
  <form class="form-card" @submit.prevent="submit">
    <h1>登录</h1>
    <p>继续你的歌单和收藏。</p>

    <div class="field">
      <label>邮箱</label>
      <input v-model="email" type="email" autocomplete="email" required />
    </div>
    <div class="field">
      <label>密码</label>
      <input v-model="password" type="password" autocomplete="current-password" required />
    </div>

    <p v-if="error" class="error-text">{{ error }}</p>

    <div class="form-actions">
      <button class="btn primary" type="submit" :disabled="loading">
        {{ loading ? '登录中…' : '登录' }}
      </button>
      <router-link class="btn ghost" to="/register">没有账号？注册</router-link>
    </div>

    <p class="muted" style="margin-top: 18px; font-size: 13px">
      演示账号：demo@music.local / Demo123!
    </p>
  </form>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()
const email = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)

async function submit() {
  error.value = ''
  loading.value = true
  try {
    await auth.login(email.value, password.value)
    ElMessage.success('登录成功')
    const redirect = String(route.query.redirect || '/')
    router.push(redirect)
  } catch (err) {
    error.value = (err as Error).message
  } finally {
    loading.value = false
  }
}
</script>
