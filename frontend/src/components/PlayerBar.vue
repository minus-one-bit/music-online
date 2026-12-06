<template>
  <div>
    <div v-if="player.current" class="player-bar">
      <div class="player-track">
        <div class="player-disc" :class="{ spinning: player.playing }">
          <CoverImage :src="player.current.coverUrl" :alt="player.current.title" />
        </div>
        <div class="player-track-text">
          <strong>{{ player.current.title }}</strong>
          <span>
            {{ player.current.artistName || '未知歌手' }}
            <template v-if="player.current.external">
              · {{ player.current.provider === 'jamendo' ? 'Jamendo' : '在线试听' }}
            </template>
          </span>
        </div>
        <a
          v-if="player.current.external && player.current.sourceUrl"
          class="icon-btn"
          :href="player.current.sourceUrl"
          target="_blank"
          rel="noopener noreferrer"
          aria-label="在来源站点查看"
          title="在来源站点查看"
        >
          <ExternalLink :size="16" :stroke-width="1.6" />
        </a>
        <button
          v-else-if="!player.current.external"
          class="icon-btn"
          :class="{ active: currentFaved }"
          type="button"
          :aria-label="currentFaved ? '取消收藏' : '收藏当前歌曲'"
          @click="toggleCurrentFavorite"
        >
          <Heart
            :size="16"
            :stroke-width="1.6"
            :fill="currentFaved ? 'currentColor' : 'none'"
          />
        </button>
      </div>

      <div class="player-center">
        <div class="player-controls">
          <button
            class="icon-btn"
            :class="{ on: player.shuffle }"
            type="button"
            :aria-label="player.shuffle ? '关闭随机播放' : '开启随机播放'"
            :aria-pressed="player.shuffle"
            title="随机播放（S）"
            @click="player.toggleShuffle()"
          >
            <Shuffle :size="16" :stroke-width="1.6" />
          </button>
          <button class="icon-btn" type="button" aria-label="上一首" title="上一首（P）" @click="player.previous()">
            <SkipBack :size="17" :stroke-width="1.7" fill="currentColor" />
          </button>
          <button
            class="player-play"
            type="button"
            :aria-label="player.playing ? '暂停' : '播放'"
            @click="player.toggle()"
          >
            <Pause v-if="player.playing" :size="18" fill="currentColor" />
            <Play v-else :size="18" fill="currentColor" />
          </button>
          <button class="icon-btn" type="button" aria-label="下一首" title="下一首（N）" @click="player.next()">
            <SkipForward :size="17" :stroke-width="1.7" fill="currentColor" />
          </button>
          <button
            class="icon-btn"
            :class="{ on: player.repeat !== 'off' }"
            type="button"
            :aria-label="repeatLabel"
            :title="repeatLabel"
            @click="player.cycleRepeat()"
          >
            <Repeat1 v-if="player.repeat === 'one'" :size="16" :stroke-width="1.6" />
            <Repeat v-else :size="16" :stroke-width="1.6" />
          </button>
        </div>

        <div class="player-progress">
          <span class="num">{{ formatDuration(player.progress) }}</span>
          <input
            class="range"
            type="range"
            min="0"
            :max="Math.max(player.duration || 0, 0.1)"
            step="0.1"
            :value="Math.min(player.progress, player.duration || 0)"
            :style="{ '--pct': `${progressPercent}%` }"
            aria-label="播放进度"
            @input="seek"
          />
          <span class="num">{{ formatDuration(player.duration) }}</span>
        </div>
      </div>

      <div class="player-side">
        <button
          class="icon-btn queue-toggle"
          type="button"
          aria-label="播放队列"
          :aria-expanded="queueOpen"
          @click="queueOpen = !queueOpen"
        >
          <ListMusic :size="17" :stroke-width="1.6" />
          <span class="count">{{ player.queue.length }}</span>
        </button>

        <div class="player-volume">
          <button class="icon-btn" type="button" :aria-label="player.muted ? '取消静音' : '静音'" @click="player.toggleMute()">
            <VolumeX v-if="player.muted || player.volume === 0" :size="17" :stroke-width="1.6" />
            <Volume1 v-else-if="player.volume < 0.5" :size="17" :stroke-width="1.6" />
            <Volume2 v-else :size="17" :stroke-width="1.6" />
          </button>
          <input
            class="range"
            type="range"
            min="0"
            max="1"
            step="0.01"
            :value="player.muted ? 0 : player.volume"
            :style="{ '--pct': `${volumePercent}%` }"
            aria-label="音量"
            @input="changeVolume"
          />
        </div>
      </div>
    </div>

    <audio
      ref="audioRef"
      preload="metadata"
      @timeupdate="onTimeUpdate"
      @loadedmetadata="onLoadedMetadata"
      @ended="onEnded"
      @error="onAudioError"
    />

    <QueueDrawer :open="queueOpen" @close="queueOpen = false" />
  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  ExternalLink,
  Heart,
  ListMusic,
  Pause,
  Play,
  Repeat,
  Repeat1,
  Shuffle,
  SkipBack,
  SkipForward,
  Volume1,
  Volume2,
  VolumeX
} from 'lucide-vue-next'
import { trackApi } from '../api'
import type { Track } from '../api/types'
import { useAuthStore } from '../stores/auth'
import { useLibraryStore } from '../stores/library'
import { usePlayerStore } from '../stores/player'
import { toast } from '../stores/toast'
import { formatDuration } from '../utils/format'
import CoverImage from './CoverImage.vue'
import QueueDrawer from './QueueDrawer.vue'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const library = useLibraryStore()
const player = usePlayerStore()

const audioRef = ref<HTMLAudioElement>()
const queueOpen = ref(false)
let errorNotified = false

const currentFaved = computed(() =>
  player.current ? library.isTrackFavorite(player.current.id) : false
)

const progressPercent = computed(() => {
  const total = player.duration || player.current?.durationSeconds || 0
  if (total <= 0) return 0
  return Math.min(100, Math.max(0, (player.progress / total) * 100))
})

const volumePercent = computed(() => (player.muted ? 0 : Math.round(player.volume * 100)))

const repeatLabel = computed(() => {
  if (player.repeat === 'one') return '单曲循环'
  if (player.repeat === 'all') return '列表循环'
  return '不循环'
})

function loadCurrent() {
  const track = player.current
  const audio = audioRef.value
  if (!track || !audio) return
  errorNotified = false
  audio.volume = player.muted ? 0 : player.volume
  if (!track.audioUrl) {
    player.setPlaying(false)
    toast('这首歌还没有音频文件', 'error')
    return
  }
  audio.src = track.audioUrl
  audio.load()
  if (player.playing) {
    audio.play().catch((error) => {
      if ((error as DOMException).name !== 'AbortError') {
        player.setPlaying(false)
      }
    })
    if (!track.external) {
      trackApi.play(track.id).catch(() => undefined)
    }
  }
  updateMediaSession(track)
}

watch(() => player.nonce, loadCurrent, { immediate: true })

watch(
  () => player.playing,
  (playing) => {
    const audio = audioRef.value
    if (!audio || !player.current) return
    if (playing) {
      if (!audio.src) return
      audio.play().catch((error) => {
        if ((error as DOMException).name !== 'AbortError') {
          player.setPlaying(false)
        }
      })
    } else {
      audio.pause()
    }
  }
)

watch(
  [() => player.volume, () => player.muted],
  () => {
    if (audioRef.value) {
      audioRef.value.volume = player.muted ? 0 : player.volume
    }
  }
)

function onTimeUpdate() {
  if (audioRef.value) {
    player.setProgress(audioRef.value.currentTime)
  }
}

function onLoadedMetadata() {
  if (audioRef.value && Number.isFinite(audioRef.value.duration)) {
    player.setDuration(audioRef.value.duration)
  }
}

function onEnded() {
  const audio = audioRef.value
  if (!audio) return
  if (player.repeat === 'one') {
    audio.currentTime = 0
    audio.play().catch(() => player.setPlaying(false))
    player.setProgress(0)
    return
  }
  player.next(true)
}

function onAudioError() {
  if (!audioRef.value?.src || errorNotified) return
  errorNotified = true
  player.setPlaying(false)
  toast('音频加载失败，请检查后端服务或文件地址', 'error')
}

function seek(event: Event) {
  const value = Number((event.target as HTMLInputElement).value)
  if (audioRef.value) {
    audioRef.value.currentTime = value
  }
  player.setProgress(value)
}

function seekBy(delta: number) {
  const audio = audioRef.value
  if (!audio) return
  const total = Number.isFinite(audio.duration) ? audio.duration : player.duration
  audio.currentTime = Math.min(Math.max(0, audio.currentTime + delta), total || 0)
  player.setProgress(audio.currentTime)
}

function changeVolume(event: Event) {
  player.setVolume(Number((event.target as HTMLInputElement).value))
}

async function toggleCurrentFavorite() {
  const track = player.current
  if (!track) return
  if (!auth.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
  const favorited = library.isTrackFavorite(track.id)
  try {
    await library.setTrackFavorite(track, !favorited)
    toast(favorited ? '已取消收藏' : '已加入收藏')
  } catch (error) {
    toast((error as Error).message, 'error')
  }
}

function updateMediaSession(track: Track) {
  if (!('mediaSession' in navigator) || typeof MediaMetadata === 'undefined') return
  try {
    const artwork = track.coverUrl
      ? [
          {
            src: track.coverUrl,
            sizes: '512x512',
            type: track.coverUrl.endsWith('.svg') ? 'image/svg+xml' : 'image/jpeg'
          }
        ]
      : []
    navigator.mediaSession.metadata = new MediaMetadata({
      title: track.title,
      artist: track.artistName || 'Music Online',
      album: track.albumTitle || 'Music Online',
      artwork
    })
    navigator.mediaSession.setActionHandler('play', () => player.setPlaying(true))
    navigator.mediaSession.setActionHandler('pause', () => player.setPlaying(false))
    navigator.mediaSession.setActionHandler('nexttrack', () => player.next())
    navigator.mediaSession.setActionHandler('previoustrack', () => player.previous())
    navigator.mediaSession.setActionHandler('seekbackward', () => seekBy(-5))
    navigator.mediaSession.setActionHandler('seekforward', () => seekBy(5))
  } catch {
    // 某些浏览器不支持完整的 Media Session，忽略即可
  }
}

function onKeydown(event: KeyboardEvent) {
  const target = event.target as HTMLElement | null
  if (
    target &&
    (target.tagName === 'INPUT' ||
      target.tagName === 'TEXTAREA' ||
      target.tagName === 'SELECT' ||
      target.isContentEditable)
  ) {
    return
  }
  if (!player.current) return
  switch (event.code) {
    case 'Space':
      event.preventDefault()
      player.toggle()
      break
    case 'ArrowRight':
      event.preventDefault()
      seekBy(5)
      break
    case 'ArrowLeft':
      event.preventDefault()
      seekBy(-5)
      break
    case 'KeyN':
      player.next()
      break
    case 'KeyP':
      player.previous()
      break
    case 'KeyM':
      player.toggleMute()
      break
    default:
      break
  }
}

onMounted(() => {
  window.addEventListener('keydown', onKeydown)
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKeydown)
})
</script>
