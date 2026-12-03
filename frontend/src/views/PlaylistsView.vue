<template>
  <div>
    <div class="section-head">
      <div>
        <h1 class="page-title">公开歌单</h1>
        <p class="page-subtitle">别人的深夜循环，也可能成为你的。</p>
      </div>
      <button v-if="auth.isLoggedIn" class="btn primary" @click="showCreate = !showCreate">
        {{ showCreate ? '收起' : '新建歌单' }}
      </button>
    </div>

    <form v-if="showCreate" class="inline-form create-form" @submit.prevent="createPlaylist">
      <div class="field">
        <label>歌单名称</label>
        <input v-model="form.name" maxlength="100" required />
      </div>
      <div class="field">
        <label>描述</label>
        <input v-model="form.description" maxlength="500" />
      </div>
      <div class="field">
        <label>可见性</label>
        <select v-model="form.visibility">
          <option value="PUBLIC">公开</option>
          <option value="PRIVATE">私密</option>
        </select>
      </div>
      <div class="form-actions">
        <button class="btn primary" type="submit">创建</button>
      </div>
    </form>

    <div class="card-grid">
      <router-link v-for="playlist in playlists" :key="playlist.id" class="card" :to="`/playlists/${playlist.id}`">
        <CoverImage :src="playlist.coverUrl" :alt="playlist.name" />
        <div class="card-title">{{ playlist.name }}</div>
        <div class="card-meta">{{ playlist.ownerName }} · {{ playlist.trackCount }} 首</div>
      </router-link>
    </div>
    <div v-if="playlists.length === 0" class="empty">还没有公开歌单。</div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { playlistApi } from '../api'
import type { Playlist } from '../api/types'
import CoverImage from '../components/CoverImage.vue'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const playlists = ref<Playlist[]>([])
const showCreate = ref(false)
const form = reactive({ name: '', description: '', visibility: 'PUBLIC' })

async function load() {
  const response = await playlistApi.list({ size: 50 })
  playlists.value = response.data.items
}

async function createPlaylist() {
  try {
    const response = await playlistApi.create({
      name: form.name,
      description: form.description,
      visibility: form.visibility
    })
    ElMessage.success('歌单已创建')
    showCreate.value = false
    form.name = ''
    form.description = ''
    await load()
    router.push(`/playlists/${response.data.playlist.id}`)
  } catch (error) {
    ElMessage.error((error as Error).message)
  }
}

onMounted(async () => {
  if (auth.token && !auth.loaded) {
    await auth.fetchMe()
  }
  await load()
})
</script>

<style scoped>
.create-form {
  grid-template-columns: 1fr 1.4fr 0.7fr auto;
  align-items: end;
}
</style>
