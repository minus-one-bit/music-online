<template>
  <form class="form-card" @submit.prevent="submit">
    <h1>注册</h1>
    <p>创建账号后即可收藏歌曲、创建歌单。</p>

    <div class="field">
      <label>用户名</label>
      <input v-model="username" minlength="3" maxlength="24" required />
    </div>
    <div class="field">
      <label>昵称（可选）</label>
      <input v-model="displayName" maxlength="50" />
    </div>
    <div class="field">
      <label>邮箱</label>
      <input v-model="email" type="email" required />
    </div>
    <div class="field">
      <label>密码（至少 8 位）</label>
      <input v-model="password" type="password" minlength="8" maxlength="64" required />
    </div>

    <p v-if="error" class="error-text">{{ error }}</p>

    <div class="form-actions">
      <button class="btn primary" type="submit" :disabled="loading">
        {{ loading ? '注册中…' : '注册并登录' }}
      </button>
      <router-link class="btn ghost" to="/login">已有账号</router-link>
    </div>
  </form>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const username = ref('')
const displayName = ref('')
const email = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)

async function submit() {
  error.value = ''
  loading.value = true
  try {
    await auth.register({
      username: username.value,
      email: email.value,
      password: password.value,
      displayName: displayName.value || undefined
    })
    ElMessage.success('注册成功')
    router.push('/')
  } catch (err) {
    error.value = (err as Error).message
  } finally {
    loading.value = false
  }
}
</script>
