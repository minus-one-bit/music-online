<template>
  <PageSkeleton v-if="loading" variant="detail" />

  <EmptyState
    v-else-if="!detail"
    title="歌手不存在"
    description="这位歌手可能已经离开曲库，或者链接有误。"
  >
    <template #action>
      <router-link class="btn small" to="/">回到首页</router-link>
    </template>
  </EmptyState>

  <div v-else>
    <div class="detail-hero">
      <div class="detail-cover-frame">
        <CoverImage
          class="detail-cover round"
          :src="detail.artist.avatarPath"
          :alt="detail.artist.name"
        />
      </div>

      <div class="detail-info">
        <p class="eyebrow">Artist · {{ detail.albums.length }} albums</p>
        <h1 class="display">{{ detail.artist.name }}</h1>
        <p v-if="detail.artist.bio" class="detail-desc">{{ detail.artist.bio }}</p>

        <div class="detail-actions">
          <button class="btn gold" type="button" :disabled="detail.tracks.length === 0" @click="playHot">
            <Play :size="15" fill="currentColor" />
            播放热门
          </button>
          <button class="btn" type="button" :disabled="detail.tracks.length === 0" @click="playShuffled">
            <Shuffle :size="15" :stroke-width="1.6" />
            随机播放
          </button>
        </div>

        <div class="detail-stats">
          <div class="detail-stat">
            <strong>{{ detail.tracks.length }}</strong>
            <span>Tracks</span>
          </div>
          <div class="detail-stat">
            <strong>{{ detail.albums.length }}</strong>
            <span>Albums</span>
          </div>
          <div class="detail-stat">
            <strong>{{ totalMinutes }}</strong>
            <span>Minutes</span>
          </div>
        </div>
      </div>
    </div>

    <section v-if="detail.albums.length > 0" class="section">
      <SectionHead eyebrow="Discography" index="01" title="专辑" />
      <div class="card-grid">
        <router-link
          v-for="album in detail.albums"
          :key="album.id"
          class="cover-card"
          :to="`/albums/${album.id}`"
        >
          <CoverImage :src="album.coverPath" :alt="album.title" />
          <div class="cover-card-title">{{ album.title }}</div>
          <div class="cover-card-meta">{{ formatYear(album.releaseDate) || '专辑' }}</div>
        </router-link>
      </div>
    </section>

    <section class="section">
      <SectionHead eyebrow="Selected tracks" :index="detail.albums.length > 0 ? '02' : '01'" title="歌曲" />
      <TrackList :tracks="detail.tracks" empty-text="这位歌手还没有曲目" />
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Play, Shuffle } from 'lucide-vue-next'
import { artistApi } from '../api'
import type { ArtistDetail } from '../api/types'
import CoverImage from '../components/CoverImage.vue'
import EmptyState from '../components/EmptyState.vue'
import PageSkeleton from '../components/PageSkeleton.vue'
import SectionHead from '../components/SectionHead.vue'
import TrackList from '../components/TrackList.vue'
import { usePlayerStore } from '../stores/player'
import { formatYear } from '../utils/format'

const route = useRoute()
const player = usePlayerStore()

const detail = ref<ArtistDetail | null>(null)
const loading = ref(true)

const totalMinutes = computed(() => {
  if (!detail.value) return 0
  const seconds = detail.value.tracks.reduce((sum, track) => sum + (track.durationSeconds || 0), 0)
  return Math.max(1, Math.round(seconds / 60))
})

async function load() {
  loading.value = true
  try {
    const response = await artistApi.detail(Number(route.params.id))
    detail.value = response.data
  } catch {
    detail.value = null
  } finally {
    loading.value = false
  }
}

function playHot() {
  if (detail.value && detail.value.tracks.length > 0) {
    player.playTrack(detail.value.tracks[0], detail.value.tracks)
  }
}

function playShuffled() {
  if (detail.value && detail.value.tracks.length > 0) {
    player.playShuffled(detail.value.tracks)
  }
}

watch(() => route.params.id, load, { immediate: true })
</script>
