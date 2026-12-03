<template>
  <div v-if="playlist">
    <div class="two-col">
      <div>
        <img v-if="playlist.coverUrl" class="detail-cover" :src="playlist.coverUrl" :alt="playlist.name" />
        <div v-else class="detail-cover"></div>
      </div>
      <div>
        <p class="muted">{{ playlist.visibility === 'PRIVATE' ? '私密歌单' : '公开歌单' }}</p>
        <h1 class="page-title">{{ playlist.name }}</h1>
        <p class="page-subtitle">
          {{ playlist.ownerName }} · {{ playlist.trackCount }} 首
          <span v-if="playlist.description"> · {{ playlist.description }}</span>
        </p>
        <div class="form-actions">
          <button class="btn primary" :disabled="tracks.length === 0" @click="playAll">播放全部</button>
          <button
            v-if="isOwner"
            class="btn danger"
            @click="deletePlaylist"
          >
            删除歌单
          </button>
        </div>
      </div>
    </div>

    <section class="section" style="margin-top: 32px">
      <TrackList :tracks="tracks" :removable="isOwner" @remove="removeTrack" />
    </section>

    <section v-if="isOwner" class="section">
      <div class="section-head">
        <h2>添加歌曲</h2>
      </div>
      <form class="search-row" @submit.prevent="searchTracks">
        <input v-model="keyword" placeholder="搜索要加入的歌曲…" />
        <button class="btn" type="submit">搜索</button>
      </form>
      <div v-if="searchResults.length" class="search-results">
        <div v-for="track in searchResults" :key="track.id" class="search-result">
          <span>{{ track.title }} · {{ track.artistName }}</span>
          <button class="btn ghost" @click="addTrack(track)">加入</button>
        </div>
      </div>
    </section>
  </div>
  <div v-else class="empty">歌单不存在或不可访问。</div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { playlistApi, trackApi } from '../api'
import type { Playlist, Track } from '../api/types'
import TrackList from '../components/TrackList.vue'
import { useAuthStore } from '../stores/auth'
import { usePlayerStore } from '../stores/player'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const player = usePlayerStore()

const playlist = ref<Playlist | null>(null)
const tracks = ref<Track[]>([])
const keyword = ref('')
const searchResults = ref<Track[]>([])

const isOwner = computed(() =>
  Boolean(auth.user && playlist.value &&
    (auth.user.id === playlist.value.ownerId || auth.user.role === 'ADMIN'))
)

function id(): number {
  return Number(route.params.id)
}

async function load() {
  try {
    const response = await playlistApi.detail(id())
    playlist.value = response.data.playlist
    tracks.value = response.data.tracks
  } catch {
    playlist.value = null
  }
}

function playAll() {
  if (tracks.value.length > 0) {
    player.playTrack(tracks.value[0], tracks.value)
  }
}

async function searchTracks() {
  const response = await trackApi.list({ keyword: keyword.value, size: 10 })
  searchResults.value = response.data.items
}

async function addTrack(track: Track) {
  try {
    await playlistApi.addTrack(id(), track.id)
    ElMessage.success('已加入歌单')
    await load()
  } catch (error) {
    ElMessage.error((error as Error).message)
  }
}

async function removeTrack(track: Track) {
  try {
    await playlistApi.removeTrack(id(), track.id)
    ElMessage.success('已移出歌单')
    await load()
  } catch (error) {
    ElMessage.error((error as Error).message)
  }
}

async function deletePlaylist() {
  try {
    await ElMessageBox.confirm('删除后无法恢复，确定删除这个歌单吗？', '删除歌单', {
      type: 'warning'
    })
  } catch {
    return
  }
  await playlistApi.remove(id())
  ElMessage.success('歌单已删除')
  router.push('/playlists')
}

onMounted(async () => {
  if (auth.token && !auth.loaded) {
    await auth.fetchMe()
  }
  await load()
})
</script>

<style scoped>
.search-results {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.search-result {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 14px;
  background: var(--panel);
  border: 1px solid var(--line);
  border-radius: 9px;
}
</style>
