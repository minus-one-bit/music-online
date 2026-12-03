<template>
  <div>
    <div v-if="player.current" class="player-bar">
      <div class="player-track">
        <img v-if="player.current.coverUrl" :src="player.current.coverUrl" :alt="player.current.title" />
        <div>
          <div class="title">{{ player.current.title }}</div>
          <div class="artist">{{ player.current.artistName || '未知歌手' }}</div>
        </div>
      </div>

      <div class="player-controls">
        <button class="icon-btn" title="上一首" @click="player.previous()">⏮</button>
        <button class="icon-btn" title="播放/暂停" @click="player.toggle()">
          {{ player.playing ? '⏸' : '▶' }}
        </button>
        <button class="icon-btn" title="下一首" @click="player.next()">⏭</button>
      </div>

      <div class="player-center">
        <div class="player-progress">
          <span>{{ formatTime(player.progress) }}</span>
          <input
            type="range"
            min="0"
            :max="player.duration || 0"
            step="0.1"
            :value="player.progress"
            @input="seek"
          />
          <span>{{ formatTime(player.duration) }}</span>
        </div>
      </div>

      <div class="player-volume">
        <span>音量</span>
        <input
          type="range"
          min="0"
          max="1"
          step="0.01"
          :value="player.volume"
          @input="changeVolume"
        />
      </div>
    </div>

    <audio
      ref="audioRef"
      preload="metadata"
      @timeupdate="onTimeUpdate"
      @loadedmetadata="onLoadedMetadata"
      @ended="player.next()"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { trackApi } from '../api'
import { usePlayerStore } from '../stores/player'

const player = usePlayerStore()
const audioRef = ref<HTMLAudioElement>()

watch(
  () => player.current,
  async (track) => {
    if (!track || !audioRef.value) return
    audioRef.value.src = track.audioUrl
    audioRef.value.volume = player.volume
    audioRef.value.load()
    try {
      await audioRef.value.play()
      await trackApi.play(track.id)
    } catch {
      // 浏览器可能因自动播放策略拒绝，交由用户再次点击
    }
  }
)

watch(
  () => player.playing,
  async (playing) => {
    if (!audioRef.value) return
    if (playing) {
      try {
        await audioRef.value.play()
      } catch {
        player.setPlaying(false)
      }
    } else {
      audioRef.value.pause()
    }
  }
)

watch(
  () => player.volume,
  (volume) => {
    if (audioRef.value) {
      audioRef.value.volume = volume
    }
  }
)

function onTimeUpdate() {
  if (audioRef.value) {
    player.setProgress(audioRef.value.currentTime)
  }
}

function onLoadedMetadata() {
  if (audioRef.value) {
    player.setDuration(audioRef.value.duration)
  }
}

function seek(event: Event) {
  const value = Number((event.target as HTMLInputElement).value)
  if (audioRef.value) {
    audioRef.value.currentTime = value
  }
  player.setProgress(value)
}

function changeVolume(event: Event) {
  const value = Number((event.target as HTMLInputElement).value)
  player.setVolume(value)
}

function formatTime(seconds: number): string {
  const safe = Math.max(0, Math.floor(seconds || 0))
  const minutes = Math.floor(safe / 60)
  const rest = String(safe % 60).padStart(2, '0')
  return `${minutes}:${rest}`
}
</script>
