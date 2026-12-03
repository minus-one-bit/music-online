<template>
  <div class="app-shell">
    <header class="site-header">
      <div class="container header-inner">
        <router-link to="/" class="brand">
          <span class="brand-mark"></span>
          <span>Music Online</span>
        </router-link>

        <nav class="nav-links">
          <router-link to="/">首页</router-link>
          <router-link to="/playlists">歌单</router-link>
          <router-link v-if="auth.isAdmin" to="/admin">后台</router-link>
        </nav>

        <form class="header-search" @submit.prevent="submitSearch">
          <input v-model="keyword" placeholder="搜索歌曲、歌手、专辑…" />
        </form>

        <div class="header-user">
          <template v-if="auth.isLoggedIn">
            <router-link to="/profile">{{ auth.user?.displayName || auth.user?.username }}</router-link>
            <button class="btn ghost" @click="logout">退出</button>
          </template>
          <template v-else>
            <router-link class="btn ghost" to="/login">登录</router-link>
            <router-link class="btn primary" to="/register">注册</router-link>
          </template>
        </div>
      </div>
    </header>

    <main class="container page">
      <router-view />
    </main>

    <PlayerBar />
  </div>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import PlayerBar from '../components/PlayerBar.vue'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const keyword = ref('')

function submitSearch() {
  router.push({ name: 'search', query: { q: keyword.value } })
}

async function logout() {
  await auth.logout()
  router.push('/')
}

function onUnauthorized() {
  auth.token = null
  auth.user = null
  router.push({ name: 'login' })
}

onMounted(() => {
  auth.fetchMe()
  window.addEventListener('mo:unauthorized', onUnauthorized)
})

onBeforeUnmount(() => {
  window.removeEventListener('mo:unauthorized', onUnauthorized)
})
</script>
