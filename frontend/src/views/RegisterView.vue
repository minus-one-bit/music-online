<template>
  <AuthShell quote="先收藏一首歌，&#10;再慢慢收藏一个自己。">
    <p class="eyebrow">Create account</p>
    <h1 class="auth-title">注册</h1>
    <p class="auth-sub">建立账号，开始收藏和整理你的声音。</p>

    <form class="auth-form" @submit.prevent="submit">
      <div class="field">
        <label for="register-username">用户名</label>
        <input
          id="register-username"
          v-model="username"
          minlength="3"
          maxlength="24"
          autocomplete="username"
          placeholder="3–24 位，登录后可修改昵称"
          required
        />
      </div>

      <div class="field">
        <label for="register-display">昵称（可选）</label>
        <input id="register-display" v-model="displayName" maxlength="50" placeholder="想被怎么称呼" />
      </div>

      <div class="field">
        <label for="register-email">邮箱</label>
        <input
          id="register-email"
          v-model="email"
          type="email"
          autocomplete="email"
          placeholder="you@example.com"
          required
        />
      </div>

      <div class="field">
        <label for="register-password">密码（至少 8 位）</label>
        <div class="password-wrap">
          <input
            id="register-password"
            v-model="password"
            :type="showPassword ? 'text' : 'password'"
            minlength="8"
            maxlength="64"
            autocomplete="new-password"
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
        {{ loading ? '创建中…' : '注册并登录' }}
      </button>
    </form>

    <p class="auth-switch">
      已有账号？
      <router-link to="/login">直接登录</router-link>
    </p>
  </AuthShell>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Eye, EyeOff } from 'lucide-vue-next'
import AuthShell from '../components/AuthShell.vue'
import { useAuthStore } from '../stores/auth'
import { toast } from '../stores/toast'

const router = useRouter()
const auth = useAuthStore()

const username = ref('')
const displayName = ref('')
const email = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)
const showPassword = ref(false)

async function submit() {
  error.value = ''
  loading.value = true
  try {
    await auth.register({
      username: username.value.trim(),
      email: email.value.trim(),
      password: password.value,
      displayName: displayName.value.trim() || undefined
    })
    toast('账号已创建，欢迎加入')
    router.push('/')
  } catch (err) {
    error.value = (err as Error).message
  } finally {
    loading.value = false
  }
}
</script>
