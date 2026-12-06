<template>
  <PageSkeleton v-if="loading" variant="detail" />

  <EmptyState
    v-else-if="!playlist"
    title="歌单不存在或不可访问"
    description="它可能已被删除，或者是一张仅主人可见的私密歌单。"
  >
    <template #action>
      <router-link class="btn small" to="/playlists">返回歌单库</router-link>
    </template>
  </EmptyState>

  <div v-else>
    <div class="detail-hero">
      <div class="detail-cover-frame">
        <CoverImage class="detail-cover" :src="playlist.coverUrl" :alt="playlist.name" />
      </div>

      <div class="detail-info">
        <p class="eyebrow">
          Playlist · {{ playlist.visibility === 'PRIVATE' ? 'Private' : 'Public' }}
        </p>
        <h1 class="display">{{ playlist.name }}</h1>
        <div class="detail-meta">
          <span>{{ playlist.ownerName }}</span>
          <span class="faint">·</span>
          <span>{{ tracks.length }} 首曲目</span>
          <span v-if="playlist.createdAt" class="faint">·</span>
          <span v-if="playlist.createdAt">{{ formatDate(playlist.createdAt) }}</span>
          <span
            v-if="playlist.visibility === 'PRIVATE'"
            class="badge muted-badge"
          >仅自己可见</span>
        </div>
        <p v-if="playlist.description" class="detail-desc">{{ playlist.description }}</p>

        <div class="detail-actions">
          <button class="btn gold" type="button" :disabled="tracks.length === 0" @click="playAll">
            <Play :size="15" fill="currentColor" />
            播放全部
          </button>
          <button class="btn" type="button" :disabled="tracks.length === 0" @click="playShuffled">
            <Shuffle :size="15" :stroke-width="1.6" />
            随机播放
          </button>

          <button
            v-if="!isOwner"
            class="btn"
            type="button"
            :class="{ 'fav-on': favorite }"
            @click="toggleFavorite"
          >
            <Heart :size="15" :stroke-width="1.6" :fill="favorite ? 'currentColor' : 'none'" />
            {{ favorite ? '已收藏' : '收藏歌单' }}
          </button>

          <template v-if="isOwner">
            <button class="btn" type="button" @click="openEdit">
              <Pencil :size="14" :stroke-width="1.6" />
              编辑
            </button>
            <button class="btn danger" type="button" @click="deletePlaylist">
              <Trash2 :size="14" :stroke-width="1.6" />
              删除
            </button>
          </template>
        </div>

        <div class="detail-stats">
          <div class="detail-stat">
            <strong>{{ tracks.length }}</strong>
            <span>Tracks</span>
          </div>
          <div class="detail-stat">
            <strong>{{ totalMinutes }}</strong>
            <span>Minutes</span>
          </div>
          <div class="detail-stat">
            <strong>{{ favorite ? '♥' : '—' }}</strong>
            <span>Saved</span>
          </div>
        </div>
      </div>
    </div>

    <section class="section">
      <SectionHead eyebrow="Tracklist" index="01" title="曲目" />
      <TrackList
        :tracks="tracks"
        :removable="isOwner"
        empty-text="这张歌单还是空的"
        empty-description="在下方搜索歌曲，把第一首放进来。"
        @remove="removeTrack"
      />
    </section>

    <section v-if="isOwner" class="panel add-panel">
      <div class="add-head">
        <div>
          <p class="eyebrow plain">Add tracks</p>
          <h3>添加歌曲</h3>
        </div>
        <span class="faint">搜索曲库并加入这张歌单</span>
      </div>

      <form class="add-search" @submit.prevent="searchTracks">
        <div class="search-field" style="flex: 1">
          <Search :size="18" :stroke-width="1.5" />
          <input
            v-model="keyword"
            type="search"
            placeholder="输入歌曲名或歌手…"
            aria-label="搜索要添加的歌曲"
          />
        </div>
        <button class="btn" type="submit" :disabled="searching || !keyword.trim()">
          {{ searching ? '搜索中…' : '搜索' }}
        </button>
      </form>

      <div v-if="searchResults.length > 0" class="add-results">
        <div v-for="track in searchResults" :key="track.id" class="add-row">
          <CoverImage :src="track.coverUrl" :alt="track.title" />
          <div class="add-row-text">
            <strong>{{ track.title }}</strong>
            <span>{{ track.artistName || '未知歌手' }} · {{ formatDuration(track.durationSeconds) }}</span>
          </div>
          <button class="btn small ghost" type="button" @click="addTrack(track)">
            <Plus :size="14" :stroke-width="1.8" />
            加入
          </button>
        </div>
      </div>
      <p v-else-if="searchedAdd" class="faint add-empty">没有找到可加入的歌曲。</p>
    </section>

    <Modal v-model:open="editOpen" title="编辑歌单" eyebrow="Edit collection">
      <form class="auth-form" @submit.prevent="saveEdit">
        <div class="field">
          <label for="edit-name">歌单名称</label>
          <input id="edit-name" v-model="editForm.name" maxlength="100" required />
        </div>
        <div class="field">
          <label for="edit-desc">描述</label>
          <textarea id="edit-desc" v-model="editForm.description" maxlength="500" />
        </div>
        <div class="field">
          <label for="edit-visibility">可见性</label>
          <select id="edit-visibility" v-model="editForm.visibility">
            <option value="PUBLIC">公开</option>
            <option value="PRIVATE">私密</option>
          </select>
        </div>
        <div class="field">
          <label for="edit-cover">封面 URL</label>
          <input id="edit-cover" v-model="editForm.coverUrl" placeholder="留空使用默认封面" />
        </div>
        <div class="modal-foot">
          <button class="btn ghost" type="button" @click="editOpen = false">取消</button>
          <button class="btn gold" type="submit" :disabled="saving">
            {{ saving ? '保存中…' : '保存修改' }}
          </button>
        </div>
      </form>
    </Modal>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Heart,
  Pencil,
  Play,
  Plus,
  Search,
  Shuffle,
  Trash2
} from 'lucide-vue-next'
import { playlistApi, trackApi } from '../api'
import type { Playlist, Track } from '../api/types'
import CoverImage from '../components/CoverImage.vue'
import EmptyState from '../components/EmptyState.vue'
import Modal from '../components/Modal.vue'
import PageSkeleton from '../components/PageSkeleton.vue'
import SectionHead from '../components/SectionHead.vue'
import TrackList from '../components/TrackList.vue'
import { useAuthStore } from '../stores/auth'
import { confirmAction } from '../stores/confirm'
import { useLibraryStore } from '../stores/library'
import { usePlayerStore } from '../stores/player'
import { toast } from '../stores/toast'
import { formatDate, formatDuration } from '../utils/format'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const library = useLibraryStore()
const player = usePlayerStore()

const playlist = ref<Playlist | null>(null)
const tracks = ref<Track[]>([])
const loading = ref(true)

const editOpen = ref(false)
const saving = ref(false)
const editForm = reactive({ name: '', description: '', visibility: 'PUBLIC', coverUrl: '' })

const keyword = ref('')
const searchResults = ref<Track[]>([])
const searching = ref(false)
const searchedAdd = ref(false)

const isOwner = computed(() =>
  Boolean(
    auth.user &&
      playlist.value &&
      (auth.user.id === playlist.value.ownerId || auth.user.role === 'ADMIN')
  )
)

const favorite = computed(() =>
  playlist.value ? library.isPlaylistFavorite(playlist.value.id) : false
)

const totalMinutes = computed(() => {
  const seconds = tracks.value.reduce((sum, track) => sum + (track.durationSeconds || 0), 0)
  return Math.max(1, Math.round(seconds / 60))
})

function playlistId(): number {
  return Number(route.params.id)
}

async function load() {
  loading.value = true
  try {
    const response = await playlistApi.detail(playlistId())
    playlist.value = response.data.playlist
    tracks.value = response.data.tracks
  } catch {
    playlist.value = null
    tracks.value = []
  } finally {
    loading.value = false
  }
}

function playAll() {
  if (tracks.value.length > 0) {
    player.playTrack(tracks.value[0], tracks.value)
  }
}

function playShuffled() {
  if (tracks.value.length > 0) {
    player.playShuffled(tracks.value)
  }
}

async function toggleFavorite() {
  if (!playlist.value) return
  if (!auth.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
  try {
    await library.setPlaylistFavorite(playlist.value, !favorite.value)
    toast(favorite.value ? '已收藏歌单' : '已取消收藏')
  } catch (error) {
    toast((error as Error).message, 'error')
  }
}

function openEdit() {
  if (!playlist.value) return
  editForm.name = playlist.value.name
  editForm.description = playlist.value.description || ''
  editForm.visibility = playlist.value.visibility
  editForm.coverUrl = playlist.value.coverUrl || ''
  editOpen.value = true
}

async function saveEdit() {
  if (!editForm.name.trim()) {
    toast('歌单名称不能为空', 'error')
    return
  }
  saving.value = true
  try {
    await playlistApi.update(playlistId(), {
      name: editForm.name.trim(),
      description: editForm.description.trim() || undefined,
      visibility: editForm.visibility,
      coverUrl: editForm.coverUrl.trim() || undefined
    })
    toast('歌单已更新')
    editOpen.value = false
    await load()
    await library.refresh(true)
  } catch (error) {
    toast((error as Error).message, 'error')
  } finally {
    saving.value = false
  }
}

async function deletePlaylist() {
  if (!playlist.value) return
  const confirmed = await confirmAction({
    title: '删除歌单',
    message: `确定删除「${playlist.value.name}」吗？歌单里的曲目不会被删除，但无法恢复这张歌单。`,
    confirmText: '删除',
    danger: true
  })
  if (!confirmed) return
  try {
    await playlistApi.remove(playlistId())
    toast('歌单已删除')
    await library.refresh(true)
    router.push('/playlists')
  } catch (error) {
    toast((error as Error).message, 'error')
  }
}

async function removeTrack(track: Track) {
  const confirmed = await confirmAction({
    title: '移除歌曲',
    message: `将《${track.title}》从这张歌单中移除？`,
    confirmText: '移除'
  })
  if (!confirmed) return
  try {
    await playlistApi.removeTrack(playlistId(), track.id)
    toast('已移出歌单')
    await load()
    await library.refresh(true)
  } catch (error) {
    toast((error as Error).message, 'error')
  }
}

async function searchTracks() {
  const value = keyword.value.trim()
  if (!value) return
  searching.value = true
  searchedAdd.value = true
  try {
    const response = await trackApi.list({ keyword: value, size: 12 })
    const existing = new Set(tracks.value.map((track) => track.id))
    searchResults.value = response.data.items.filter((track) => !existing.has(track.id))
  } catch (error) {
    toast((error as Error).message, 'error')
  } finally {
    searching.value = false
  }
}

async function addTrack(track: Track) {
  try {
    await playlistApi.addTrack(playlistId(), track.id)
    toast(`已加入《${track.title}》`)
    searchResults.value = searchResults.value.filter((item) => item.id !== track.id)
    await load()
    await library.refresh(true)
  } catch (error) {
    toast((error as Error).message, 'error')
  }
}

watch(
  () => route.params.id,
  () => {
    load()
  },
  { immediate: true }
)
</script>

<style scoped>
.fav-on {
  color: var(--gold);
  border-color: var(--gold);
}

.add-panel {
  margin-top: 8px;
}

.add-head {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 20px;
}

.add-head h3 {
  margin: 6px 0 0;
  font-family: var(--font-display);
  font-size: 26px;
  font-weight: 500;
}

.add-search {
  display: flex;
  align-items: center;
  gap: 12px;
}

.add-results {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-top: 16px;
}

.add-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 7px 8px;
  border-bottom: 1px solid var(--line);
}

.add-row .cover {
  flex: none;
  width: 42px;
  height: 42px;
}

.add-row-text {
  flex: 1;
  min-width: 0;
}

.add-row-text strong {
  display: block;
  overflow: hidden;
  font-size: 13px;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.add-row-text span {
  display: block;
  color: var(--muted);
  font-size: 11px;
}

.add-empty {
  margin: 16px 0 0;
  font-size: 12px;
}
</style>
