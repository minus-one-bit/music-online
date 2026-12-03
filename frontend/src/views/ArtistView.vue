<template>
  <div v-if="detail">
    <div class="two-col">
      <img v-if="detail.artist.avatarPath" class="detail-cover" :src="detail.artist.avatarPath" :alt="detail.artist.name" />
      <div v-else class="detail-cover"></div>
      <div>
        <p class="muted">歌手</p>
        <h1 class="page-title">{{ detail.artist.name }}</h1>
        <p class="page-subtitle">{{ detail.artist.bio }}</p>
        <button class="btn primary" :disabled="detail.tracks.length === 0" @click="playAll">播放热门</button>
      </div>
    </div>

    <section class="section" style="margin-top: 32px">
      <div class="section-head"><h2>专辑</h2></div>
      <div class="card-grid">
        <router-link v-for="album in detail.albums" :key="album.id" class="card" :to="`/albums/${album.id}`">
          <img v-if="album.coverPath" class="detail-cover" :src="album.coverPath" :alt="album.title" />
          <div class="card-title">{{ album.title }}</div>
          <div class="card-meta">{{ album.releaseDate }}</div>
        </router-link>
      </div>
    </section>

    <section class="section">
      <div class="section-head"><h2>歌曲</h2></div>
      <TrackList :tracks="detail.tracks" />
    </section>
  </div>
  <div v-else class="empty">歌手不存在。</div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { artistApi } from '../api'
import type { ArtistDetail } from '../api/types'
import TrackList from '../components/TrackList.vue'
import { usePlayerStore } from '../stores/player'

const route = useRoute()
const player = usePlayerStore()
const detail = ref<ArtistDetail | null>(null)

function playAll() {
  if (detail.value && detail.value.tracks.length > 0) {
    player.playTrack(detail.value.tracks[0], detail.value.tracks)
  }
}

onMounted(async () => {
  try {
    const response = await artistApi.detail(Number(route.params.id))
    detail.value = response.data
  } catch {
    detail.value = null
  }
})
</script>
