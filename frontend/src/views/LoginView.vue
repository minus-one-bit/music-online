<template>
  <AuthShell quote="把夜晚、通勤和周末，&#10;收进同一条音轨。">
    <p class="eyebrow">Welcome back</p>
    <h1 class="auth-title">登录</h1>
    <p class="auth-sub">继续你的歌单、收藏与深夜循环。</p>

    <form class="auth-form" @submit.prevent="submit">
      <div class="field">
        <label for="login-email">邮箱</label>
        <input
          id="login-email"
          v-model="email"
          type="email"
          autocomplete="email"
          placeholder="you@example.com"
          required
        />
      </div>

      <div class="field">
        <label for="login-password">密码</label>
        <div class="password-wrap">
          <input
            id="login-password"
            v-model="password"
            :type="showPassword ? 'text' : 'password'"
            autocomplete="current-password"
            placeholder="至少 8 位"
            required
          />
          <button
            class="icon-btn"
            type="button"
            :aria-label="showPassword ? '隐藏密码' : '显示密码'"
            @click="showPassword = !showPassword"
          >
            <EyeOff v-if="showPassword" :size="16" :stroke-width="1.6" />
            <Eye v-else :size="16" :stroke-width="1.6" />
          </button>
        </div>
      </div>

      <p v-if="error" class="error-text">{{ error }}</p>

      <button class="btn gold" type="submit" :disabled="loading">
        {{ loading ? '登录中…' : '进入 Music Online' }}
      </button>
    </form>

    <div class="auth-demo">
      演示账号：<strong>demo@music.local</strong> / <strong>Demo123!</strong>
      <br />
      <button type="button" @click="fillDemo">一键填入演示账号</button>
    </div>

    <p class="auth-switch">
      还没有账号？
      <router-link to="/register">立即注册</router-link>
    </p>
  </AuthShell>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Eye, EyeOff } from 'lucide-vue-next'
import AuthShell from '../components/AuthShell.vue'
import { useAuthStore } from '../stores/auth'
import { toast } from '../stores/toast'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const email = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)
const showPassword = ref(false)

function fillDemo() {
  email.value = 'demo@music.local'
  password.value = 'Demo123!'
  error.value = ''
}

async function submit() {
  error.value = ''
  loading.value = true
  try {
    await auth.login(email.value.trim(), password.value)
    toast('欢迎回来')
    const redirect = String(route.query.redirect || '/')
    router.push(redirect)
  } catch (err) {
    error.value = (err as Error).message
  } finally {
    loading.value = false
  }
}
</script>
