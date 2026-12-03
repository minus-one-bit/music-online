<template>
  <div v-if="detail">
    <div class="two-col">
      <img v-if="detail.album.coverPath" class="detail-cover" :src="detail.album.coverPath" :alt="detail.album.title" />
      <div v-else class="detail-cover"></div>
      <div>
        <p class="muted">专辑</p>
        <h1 class="page-title">{{ detail.album.title }}</h1>
        <p class="page-subtitle">
          <router-link v-if="detail.album.artistId" :to="`/artists/${detail.album.artistId}`" style="color: var(--accent)">
            {{ detail.artistName || '未知歌手' }}
          </router-link>
          <span v-if="detail.album.releaseDate"> · {{ detail.album.releaseDate }}</span>
        </p>
        <p class="muted">{{ detail.album.description }}</p>
        <button class="btn primary" :disabled="detail.tracks.length === 0" @click="playAll">播放全部</button>
      </div>
    </div>

    <section class="section" style="margin-top: 32px">
      <TrackList :tracks="detail.tracks" />
    </section>
  </div>
  <div v-else class="empty">专辑不存在。</div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { albumApi } from '../api'
import type { AlbumDetail } from '../api/types'
import TrackList from '../components/TrackList.vue'
import { usePlayerStore } from '../stores/player'

const route = useRoute()
const player = usePlayerStore()
const detail = ref<AlbumDetail | null>(null)

function playAll() {
  if (detail.value && detail.value.tracks.length > 0) {
    player.playTrack(detail.value.tracks[0], detail.value.tracks)
  }
}

onMounted(async () => {
  try {
    const response = await albumApi.detail(Number(route.params.id))
    detail.value = response.data
  } catch {
    detail.value = null
  }
})
</script>
