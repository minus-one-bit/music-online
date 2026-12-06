<template>
  <div class="chart">
    <div v-if="showHeader" class="chart-head" aria-hidden="true">
      <span>No.</span>
      <span>歌曲</span>
      <span>歌手</span>
      <span class="chart-album">专辑</span>
      <span>时长</span>
      <span></span>
    </div>

    <EmptyState v-if="tracks.length === 0" :title="emptyText" :description="emptyDescription" />

    <div
      v-for="(track, index) in tracks"
      :key="track.id"
      class="chart-row"
      :class="{ playing: isCurrent(track) }"
      role="button"
      tabindex="0"
      @click="play(track)"
      @keydown.enter.prevent="play(track)"
    >
      <div class="chart-num">
        <span class="row-index">{{ padIndex(index + numberOffset) }}</span>
        <span class="row-play"><Play :size="13" fill="currentColor" /></span>
      </div>

      <div class="chart-title">
        <CoverImage :src="track.coverUrl" :alt="track.title" />
        <div class="chart-title-text">
          <strong>
            {{ track.title }}
            <span v-if="isCurrent(track) && player.playing" class="eq" aria-hidden="true">
              <i></i><i></i><i></i>
            </span>
          </strong>
          <span>
            {{ track.artistName || '未知歌手' }}
            <template v-if="external && track.licenseLabel"> · {{ track.licenseLabel }}</template>
          </span>
        </div>
      </div>

      <span class="chart-cell artist">{{ track.artistName || '未知歌手' }}</span>
      <span class="chart-cell album">{{ albumLabel(track) }}</span>
      <span class="chart-cell duration num">{{ formatDuration(track.durationSeconds) }}</span>

      <div class="chart-actions" @click.stop>
        <template v-if="external">
          <a
            v-if="track.sourceUrl"
            class="icon-btn"
            :href="track.sourceUrl"
            target="_blank"
            rel="noopener noreferrer"
            :aria-label="`在 ${track.provider || '来源站点'} 查看并遵守许可`"
            title="查看原曲与许可"
          >
            <ExternalLink :size="15" :stroke-width="1.6" />
          </a>
        </template>
        <template v-else>
          <button
            class="icon-btn"
            :class="{ faved: library.isTrackFavorite(track.id) }"
            type="button"
            :aria-label="library.isTrackFavorite(track.id) ? '取消收藏' : '收藏'"
            :aria-pressed="library.isTrackFavorite(track.id)"
            @click="toggleFavorite(track)"
          >
            <Heart
              :size="15"
              :stroke-width="1.6"
              :fill="library.isTrackFavorite(track.id) ? 'currentColor' : 'none'"
            />
          </button>
          <button class="icon-btn" type="button" aria-label="查看评论" @click="openComments(track)">
            <MessageCircle :size="15" :stroke-width="1.6" />
          </button>
          <button class="icon-btn" type="button" aria-label="加入歌单" @click="openPicker(track)">
            <Plus :size="16" :stroke-width="1.6" />
          </button>
          <button
            v-if="removable"
            class="icon-btn"
            type="button"
            aria-label="移出歌单"
            @click="$emit('remove', track)"
          >
            <Trash2 :size="15" :stroke-width="1.6" />
          </button>
        </template>
      </div>
    </div>

    <CommentsModal v-model:open="commentOpen" :track="commentTrack" />

    <Modal v-model:open="pickerOpen" title="加入歌单" eyebrow="Add to playlist">
      <p v-if="pickerTrack" class="picker-track">
        <span class="faint">即将加入</span>
        <strong>{{ pickerTrack.title }}</strong>
        <span class="faint">· {{ pickerTrack.artistName || '未知歌手' }}</span>
      </p>

      <div v-if="library.myPlaylists.length > 0" class="picker-list">
        <button
          v-for="playlist in library.myPlaylists"
          :key="playlist.id"
          class="picker-row"
          type="button"
          @click="addToPlaylist(playlist)"
        >
          <CoverImage :src="playlist.coverUrl" :alt="playlist.name" />
          <span class="picker-row-text">
            <strong>{{ playlist.name }}</strong>
            <span>{{ playlist.trackCount }} 首 · {{ playlist.visibility === 'PRIVATE' ? '私密' : '公开' }}</span>
          </span>
          <Plus :size="16" :stroke-width="1.5" />
        </button>
      </div>

      <EmptyState
        v-else
        title="还没有自己的歌单"
        description="先创建一个歌单，再把喜欢的歌收进去。"
      >
        <template #action>
          <router-link class="btn small" to="/playlists?create=1" @click="pickerOpen = false">
            新建歌单
          </router-link>
        </template>
      </EmptyState>
    </Modal>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ExternalLink, Heart, MessageCircle, Play, Plus, Trash2 } from 'lucide-vue-next'
import type { Playlist, Track } from '../api/types'
import { useAuthStore } from '../stores/auth'
import { useLibraryStore } from '../stores/library'
import { usePlayerStore } from '../stores/player'
import { toast } from '../stores/toast'
import { formatDuration, padIndex } from '../utils/format'
import CommentsModal from './CommentsModal.vue'
import CoverImage from './CoverImage.vue'
import EmptyState from './EmptyState.vue'
import Modal from './Modal.vue'

const props = withDefaults(
  defineProps<{
    tracks: Track[]
    removable?: boolean
    showHeader?: boolean
    numberOffset?: number
    emptyText?: string
    emptyDescription?: string
    external?: boolean
  }>(),
  {
    removable: false,
    showHeader: true,
    numberOffset: 0,
    emptyText: '暂无歌曲',
    emptyDescription: '这里的曲目还在路上。',
    external: false
  }
)

defineEmits<{ remove: [track: Track] }>()

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const library = useLibraryStore()
const player = usePlayerStore()

const pickerOpen = ref(false)
const pickerTrack = ref<Track | null>(null)
const commentOpen = ref(false)
const commentTrack = ref<Track | null>(null)

function isCurrent(track: Track): boolean {
  return player.current?.id === track.id
}

function albumLabel(track: Track): string {
  if (track.albumTitle) return track.albumTitle
  if (!props.external) return '单曲'
  return track.provider === 'jamendo' ? 'Jamendo' : track.provider || '在线'
}

function play(track: Track) {
  player.playTrack(track, props.tracks)
}

function requireLogin(): boolean {
  if (auth.isLoggedIn) return true
  router.push({ name: 'login', query: { redirect: route.fullPath } })
  return false
}

async function toggleFavorite(track: Track) {
  if (!requireLogin()) return
  const favorited = library.isTrackFavorite(track.id)
  try {
    await library.setTrackFavorite(track, !favorited)
    toast(favorited ? '已取消收藏' : '已加入收藏')
  } catch (error) {
    toast((error as Error).message, 'error')
  }
}

function openComments(track: Track) {
  commentTrack.value = track
  commentOpen.value = true
}

async function openPicker(track: Track) {
  if (!requireLogin()) return
  pickerTrack.value = track
  pickerOpen.value = true
  try {
    await library.ensurePlaylists()
  } catch (error) {
    toast((error as Error).message, 'error')
  }
}

async function addToPlaylist(playlist: Playlist) {
  if (!pickerTrack.value) return
  try {
    await library.addTrackToPlaylist(playlist.id, pickerTrack.value)
    toast(`已加入「${playlist.name}」`)
    pickerOpen.value = false
  } catch (error) {
    toast((error as Error).message, 'error')
  }
}
</script>

<style scoped>
.picker-track {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin: 0 0 18px;
  color: var(--ink-2);
  font-size: 13px;
}

.picker-track strong {
  color: var(--ink);
  font-weight: 600;
}

.picker-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
  max-height: 46vh;
  overflow-y: auto;
}

.picker-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px;
  color: var(--ink);
  text-align: left;
  background: transparent;
  border: 1px solid transparent;
  border-radius: var(--radius);
  transition: 0.16s ease;
}

.picker-row:hover {
  background: rgba(200, 166, 107, 0.06);
  border-color: var(--line);
}

.picker-row .cover {
  flex: none;
  width: 44px;
  height: 44px;
}

.picker-row-text {
  flex: 1;
  min-width: 0;
}

.picker-row-text strong {
  display: block;
  overflow: hidden;
  font-size: 13px;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.picker-row-text span {
  display: block;
  color: var(--muted);
  font-size: 11px;
}

.picker-row > svg {
  flex: none;
  color: var(--gold);
}
</style>
