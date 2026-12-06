<template>
  <div v-if="isBare" class="bare-shell">
    <router-view />
  </div>

  <div v-else class="app-shell">
    <aside class="sidebar" :class="{ open: sidebarOpen }" aria-label="主导航">
      <router-link to="/" class="brand" @click="sidebarOpen = false">
        <svg class="brand-mark" viewBox="0 0 40 40" fill="none" aria-hidden="true">
          <circle cx="20" cy="20" r="18.5" stroke="currentColor" stroke-opacity="0.4" />
          <circle cx="20" cy="20" r="13" stroke="currentColor" stroke-opacity="0.65" />
          <circle cx="20" cy="20" r="7.5" stroke="currentColor" />
          <circle cx="20" cy="20" r="2" fill="currentColor" />
          <path d="M20 1.5v5M20 33.5v5" stroke="currentColor" stroke-opacity="0.45" />
        </svg>
        <span class="brand-text">
          <span class="brand-name">MUSIC ONLINE</span>
          <span class="brand-sub">EST. 2026 · NOCTURNE</span>
        </span>
      </router-link>

      <nav class="side-nav">
        <router-link
          to="/"
          class="nav-item"
          :class="{ 'router-link-active': route.name === 'home' }"
          @click="sidebarOpen = false"
        >
          <House :size="18" :stroke-width="1.5" />
          首页
        </router-link>
        <router-link to="/search" class="nav-item" @click="sidebarOpen = false">
          <Search :size="18" :stroke-width="1.5" />
          搜索
        </router-link>
        <router-link to="/playlists" class="nav-item" @click="sidebarOpen = false">
          <ListMusic :size="18" :stroke-width="1.5" />
          歌单库
          <span class="nav-count">{{ publicPlaylistCount || '' }}</span>
        </router-link>
        <router-link
          to="/library?tab=favorites"
          class="nav-item"
          active-class=""
          :class="{
            'router-link-active':
              route.path === '/library' && (route.query.tab || 'favorites') === 'favorites'
          }"
          @click="sidebarOpen = false"
        >
          <Heart :size="18" :stroke-width="1.5" />
          我的收藏
          <span class="nav-count">{{ auth.isLoggedIn ? library.favorites.length : '' }}</span>
        </router-link>
        <router-link
          to="/library?tab=history"
          class="nav-item"
          active-class=""
          :class="{
            'router-link-active': route.path === '/library' && route.query.tab === 'history'
          }"
          @click="sidebarOpen = false"
        >
          <History :size="18" :stroke-width="1.5" />
          播放历史
        </router-link>
        <button class="nav-item" type="button" @click="openAssistant">
          <Sparkles :size="18" :stroke-width="1.5" />
          AI 助手
        </button>
        <router-link
          v-if="auth.isAdmin"
          to="/admin"
          class="nav-item"
          @click="sidebarOpen = false"
        >
          <ShieldCheck :size="18" :stroke-width="1.5" />
          管理后台
        </router-link>
      </nav>

      <div class="side-scroll">
        <div class="side-head">
          <span>我的歌单</span>
          <button type="button" aria-label="新建歌单" @click="openCreatePlaylist">
            <Plus :size="15" :stroke-width="1.6" />
          </button>
        </div>

        <template v-if="auth.isLoggedIn">
          <router-link
            v-for="playlist in library.myPlaylists.slice(0, 10)"
            :key="playlist.id"
            :to="`/playlists/${playlist.id}`"
            class="side-playlist"
            @click="sidebarOpen = false"
          >
            <i class="dot"></i>
            <span>{{ playlist.name }}</span>
          </router-link>
          <p v-if="library.myPlaylists.length === 0" class="side-empty">
            还没有歌单，点上面的 + 新建一个。
          </p>
        </template>
        <p v-else class="side-empty">
          <router-link to="/login" class="link-gold" @click="sidebarOpen = false">登录</router-link>
          后同步你的歌单与收藏。
        </p>
      </div>

      <div class="side-footer">
        <div v-if="auth.isLoggedIn" class="user-chip">
          <router-link to="/profile" class="avatar" :aria-label="`${displayName} 的账户`">
            <img v-if="auth.user?.avatarUrl" :src="auth.user.avatarUrl" :alt="displayName" />
            <template v-else>{{ avatarText }}</template>
          </router-link>
          <div class="user-chip-text">
            <strong>{{ displayName }}</strong>
            <span>{{ auth.isAdmin ? 'Administrator' : 'Listener' }}</span>
          </div>
          <div class="user-chip-actions">
            <router-link to="/profile" class="icon-btn" aria-label="账户设置" title="账户设置">
              <Settings :size="15" :stroke-width="1.6" />
            </router-link>
            <button class="icon-btn" type="button" aria-label="退出登录" title="退出登录" @click="logout">
              <LogOut :size="15" :stroke-width="1.6" />
            </button>
          </div>
        </div>
        <div v-else class="auth-actions">
          <router-link class="btn small gold" to="/login" @click="sidebarOpen = false">登录</router-link>
          <router-link class="btn small ghost" to="/register" @click="sidebarOpen = false">
            注册新账号
          </router-link>
        </div>
      </div>
    </aside>

    <div v-if="sidebarOpen" class="sidebar-overlay" @click="sidebarOpen = false"></div>

    <div class="main-wrap">
      <header class="topbar">
        <button
          class="icon-btn menu-toggle"
          type="button"
          aria-label="打开导航"
          @click="sidebarOpen = true"
        >
          <Menu :size="20" :stroke-width="1.5" />
        </button>

        <form class="topbar-search" role="search" @submit.prevent="submitSearch">
          <Search :size="16" :stroke-width="1.5" />
          <input
            ref="searchInput"
            v-model="keyword"
            type="search"
            placeholder="搜索歌曲、歌手、专辑"
            aria-label="搜索"
          />
          <span class="kbd-hint">Ctrl K</span>
        </form>

        <span class="topbar-meta">{{ today }}</span>

        <div class="topbar-actions">
          <template v-if="auth.isLoggedIn">
            <router-link to="/library?tab=favorites" class="icon-btn" aria-label="我的收藏" title="我的收藏">
              <Heart :size="17" :stroke-width="1.5" />
            </router-link>
            <router-link v-if="auth.isAdmin" to="/admin" class="btn small ghost" title="管理后台">
              <ShieldCheck :size="14" :stroke-width="1.6" />
              后台
            </router-link>
          </template>
          <template v-else>
            <router-link class="btn small ghost" to="/login">登录</router-link>
            <router-link class="btn small gold" to="/register">注册</router-link>
          </template>
        </div>
      </header>

      <main class="page">
        <router-view v-slot="{ Component }">
          <Transition name="page" mode="out-in">
            <component :is="Component" :key="route.path" />
          </Transition>
        </router-view>
      </main>

      <footer class="site-footer">
        <span>Music Online — Est. 2026</span>
        <span>Spring Boot · Vue 3 · Independent Project</span>
        <span>No. 01 / Nocturne Edition</span>
      </footer>
    </div>

    <PlayerBar />
    <AssistantDrawer :open="assistantOpen" @close="assistantOpen = false" />
  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Heart,
  History,
  House,
  ListMusic,
  LogOut,
  Menu,
  Plus,
  Search,
  Settings,
  ShieldCheck,
  Sparkles
} from 'lucide-vue-next'
import AssistantDrawer from '../components/AssistantDrawer.vue'
import PlayerBar from '../components/PlayerBar.vue'
import { playlistApi } from '../api'
import { useAuthStore } from '../stores/auth'
import { useLibraryStore } from '../stores/library'
import { initials, todayLabel } from '../utils/format'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const library = useLibraryStore()

const sidebarOpen = ref(false)
const assistantOpen = ref(false)
const keyword = ref('')
const searchInput = ref<HTMLInputElement>()
const publicPlaylistCount = ref(0)
const today = todayLabel()

const isBare = computed(() => Boolean(route.meta.bare))
const displayName = computed(() => auth.user?.displayName || auth.user?.username || '听歌的人')
const avatarText = computed(() => initials(displayName.value).slice(0, 1))

watch(
  () => route.path,
  () => {
    sidebarOpen.value = false
    assistantOpen.value = false
    window.scrollTo(0, 0)
  }
)

watch(
  () => String(route.query.q || ''),
  (value) => {
    keyword.value = value
  },
  { immediate: true }
)

watch(
  () => auth.isLoggedIn,
  (loggedIn) => {
    if (loggedIn) {
      library.refresh(true)
    } else {
      library.reset()
    }
  }
)

watch(sidebarOpen, (open) => {
  if (open && window.innerWidth <= 1024) {
    document.body.style.overflow = 'hidden'
  } else if (!open) {
    document.body.style.overflow = ''
  }
})

function submitSearch() {
  const query = keyword.value.trim()
  router.push({ name: 'search', query: query ? { q: query } : {} })
  searchInput.value?.blur()
}

function openCreatePlaylist() {
  sidebarOpen.value = false
  router.push({ name: 'playlists', query: { create: '1' } })
}

function openAssistant() {
  sidebarOpen.value = false
  assistantOpen.value = true
}

async function logout() {
  await auth.logout()
  library.reset()
  router.push('/')
}

function onGlobalKeydown(event: KeyboardEvent) {
  const target = event.target as HTMLElement | null
  const typing =
    target &&
    (target.tagName === 'INPUT' ||
      target.tagName === 'TEXTAREA' ||
      target.tagName === 'SELECT' ||
      target.isContentEditable)

  if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === 'k') {
    event.preventDefault()
    searchInput.value?.focus()
    searchInput.value?.select()
    return
  }
  if (event.key === '/' && !typing) {
    event.preventDefault()
    searchInput.value?.focus()
  }
}

async function loadPublicCount() {
  try {
    const response = await playlistApi.list({ size: 1 })
    publicPlaylistCount.value = response.data.total
  } catch {
    publicPlaylistCount.value = 0
  }
}

onMounted(async () => {
  if (!auth.loaded) {
    await auth.fetchMe()
  }
  if (auth.isLoggedIn) {
    library.refresh(true)
  }
  loadPublicCount()
  window.addEventListener('keydown', onGlobalKeydown)
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', onGlobalKeydown)
  document.body.style.overflow = ''
})
</script>
