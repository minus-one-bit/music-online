<template>
  <div>
    <h1 class="page-title">个人中心</h1>
    <p class="page-subtitle">{{ auth.user?.email }}</p>

    <section class="profile-edit">
      <div class="field">
        <label>昵称</label>
        <input v-model="profileForm.displayName" maxlength="50" />
      </div>
      <div class="field">
        <label>简介</label>
        <input v-model="profileForm.bio" maxlength="255" />
      </div>
      <button class="btn" @click="saveProfile">保存资料</button>
    </section>

    <div class="tabs">
      <button :class="{ active: tab === 'favorites' }" @click="tab = 'favorites'">我的收藏</button>
      <button :class="{ active: tab === 'history' }" @click="tab = 'history'">播放历史</button>
      <button :class="{ active: tab === 'playlists' }" @click="tab = 'playlists'">我的歌单</button>
      <button :class="{ active: tab === 'password' }" @click="tab = 'password'">修改密码</button>
    </div>

    <section v-if="tab === 'favorites'">
      <TrackList :tracks="favorites" />
    </section>

    <section v-if="tab === 'history'">
      <TrackList :tracks="history" />
    </section>

    <section v-if="tab === 'playlists'">
      <div class="card-grid">
        <router-link v-for="playlist in myPlaylists" :key="playlist.id" class="card" :to="`/playlists/${playlist.id}`">
          <CoverImage :src="playlist.coverUrl" :alt="playlist.name" />
          <div class="card-title">{{ playlist.name }}</div>
          <div class="card-meta">
            {{ playlist.visibility === 'PRIVATE' ? '私密' : '公开' }} · {{ playlist.trackCount }} 首
          </div>
        </router-link>
      </div>
      <div v-if="myPlaylists.length === 0" class="empty">
        还没有歌单，去 <router-link to="/playlists" style="color: var(--accent)">创建</router-link> 一个。
      </div>
    </section>

    <section v-if="tab === 'password'" class="form-card" style="margin: 0">
      <div class="field">
        <label>原密码</label>
        <input v-model="passwordForm.oldPassword" type="password" />
      </div>
      <div class="field">
        <label>新密码（至少 8 位）</label>
        <input v-model="passwordForm.newPassword" type="password" />
      </div>
      <button class="btn primary" @click="changePassword">更新密码</button>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { authApi, favoriteApi, historyApi, playlistApi } from '../api'
import type { Playlist, Track } from '../api/types'
import CoverImage from '../components/CoverImage.vue'
import TrackList from '../components/TrackList.vue'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const tab = ref<'favorites' | 'history' | 'playlists' | 'password'>('favorites')
const favorites = ref<Track[]>([])
const history = ref<Track[]>([])
const myPlaylists = ref<Playlist[]>([])
const profileForm = reactive({ displayName: '', bio: '' })
const passwordForm = reactive({ oldPassword: '', newPassword: '' })

async function loadAll() {
  const [favoriteTracks, recent, mine] = await Promise.all([
    favoriteApi.tracks(),
    historyApi.recent(50),
    playlistApi.list({ mine: true, size: 50 })
  ])
  favorites.value = favoriteTracks.data
  history.value = recent.data
  myPlaylists.value = mine.data.items
}

async function saveProfile() {
  const response = await authApi.updateProfile({
    displayName: profileForm.displayName,
    bio: profileForm.bio
  })
  auth.user = response.data
  ElMessage.success('资料已保存')
}

async function changePassword() {
  try {
    await authApi.changePassword(passwordForm.oldPassword, passwordForm.newPassword)
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    ElMessage.success('密码已更新')
  } catch (error) {
    ElMessage.error((error as Error).message)
  }
}

onMounted(async () => {
  await auth.fetchMe()
  profileForm.displayName = auth.user?.displayName || ''
  profileForm.bio = auth.user?.bio || ''
  await loadAll()
})
</script>

<style scoped>
.profile-edit {
  display: grid;
  grid-template-columns: 1fr 2fr auto;
  gap: 12px;
  align-items: end;
  margin-bottom: 26px;
  padding: 16px;
  background: var(--panel);
  border: 1px solid var(--line);
  border-radius: var(--radius);
}
</style>
