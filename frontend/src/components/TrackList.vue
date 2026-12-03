<template>
  <div class="track-list">
    <div class="track-head">
      <span>#</span>
      <span>歌曲</span>
      <span>歌手</span>
      <span class="track-album">专辑</span>
      <span>时长</span>
      <span></span>
    </div>

    <div v-if="tracks.length === 0" class="empty">暂无歌曲</div>

    <div
      v-for="(track, index) in tracks"
      :key="track.id"
      class="track-row"
      @click="play(track)"
    >
      <span class="track-index">{{ index + 1 }}</span>
      <div class="track-title">
        <img v-if="track.coverUrl" :src="track.coverUrl" :alt="track.title" loading="lazy" />
        <span>{{ track.title }}</span>
      </div>
      <span class="track-artist">{{ track.artistName }}</span>
      <span class="track-album">{{ track.albumTitle || '单曲' }}</span>
      <span class="muted">{{ formatDuration(track.durationSeconds) }}</span>
      <div class="track-actions">
        <button class="icon-btn" title="收藏" @click.stop="toggleFavorite(track)">♥</button>
        <button
          v-if="removable"
          class="icon-btn"
          title="移出歌单"
          @click.stop="$emit('remove', track)"
        >
          ✕
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { favoriteApi } from '../api'
import type { Track } from '../api/types'
import { useAuthStore } from '../stores/auth'
import { usePlayerStore } from '../stores/player'

const props = defineProps<{ tracks: Track[]; removable?: boolean }>()
defineEmits<{ remove: [track: Track] }>()

const router = useRouter()
const auth = useAuthStore()
const player = usePlayerStore()

function play(track: Track) {
  player.playTrack(track, props.tracks)
}

async function toggleFavorite(track: Track) {
  if (!auth.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: router.currentRoute.value.fullPath } })
    return
  }
  try {
    await favoriteApi.collect('TRACK', track.id)
    ElMessage.success('已收藏')
  } catch (error) {
    const message = (error as Error).message
    if (message.includes('已经收藏')) {
      await favoriteApi.cancel('TRACK', track.id)
      ElMessage.success('已取消收藏')
    } else {
      ElMessage.error(message)
    }
  }
}

function formatDuration(seconds: number): string {
  const safe = Math.max(0, seconds || 0)
  const minutes = Math.floor(safe / 60)
  const rest = String(safe % 60).padStart(2, '0')
  return `${minutes}:${rest}`
}
</script>
