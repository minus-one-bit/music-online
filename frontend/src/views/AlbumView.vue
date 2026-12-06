<template>
  <PageSkeleton v-if="loading" variant="detail" />

  <EmptyState
    v-else-if="!detail"
    title="专辑不存在"
    description="它可能已被删除，或者链接有误。"
  >
    <template #action>
      <router-link class="btn small" to="/">回到首页</router-link>
    </template>
  </EmptyState>

  <div v-else>
    <div class="detail-hero">
      <div class="detail-cover-frame">
        <CoverImage class="detail-cover" :src="detail.album.coverPath" :alt="detail.album.title" />
      </div>

      <div class="detail-info">
        <p class="eyebrow">Album · {{ formatYear(detail.album.releaseDate) || 'Undated' }}</p>
        <h1 class="display">{{ detail.album.title }}</h1>
        <div class="detail-meta">
          <router-link
            v-if="detail.album.artistId"
            class="link-gold"
            :to="`/artists/${detail.album.artistId}`"
          >
            {{ detail.artistName || '未知歌手' }}
          </router-link>
          <span class="faint">·</span>
          <span>{{ detail.tracks.length }} 首曲目</span>
          <template v-if="detail.album.releaseDate">
            <span class="faint">·</span>
            <span>{{ formatDate(detail.album.releaseDate) }}</span>
          </template>
        </div>
        <p v-if="detail.album.description" class="detail-desc">{{ detail.album.description }}</p>

        <div class="detail-actions">
          <button class="btn gold" type="button" :disabled="detail.tracks.length === 0" @click="playAll">
            <Play :size="15" fill="currentColor" />
            播放全部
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
            <strong>{{ totalMinutes }}</strong>
            <span>Minutes</span>
          </div>
          <div class="detail-stat">
            <strong>{{ formatYear(detail.album.releaseDate) || '—' }}</strong>
            <span>Released</span>
          </div>
        </div>
      </div>
    </div>

    <section class="section">
      <SectionHead eyebrow="Tracklist" index="01" title="曲目" />
      <TrackList :tracks="detail.tracks" empty-text="这张专辑还没有曲目" />
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Play, Shuffle } from 'lucide-vue-next'
import { albumApi } from '../api'
import type { AlbumDetail } from '../api/types'
import CoverImage from '../components/CoverImage.vue'
import EmptyState from '../components/EmptyState.vue'
import PageSkeleton from '../components/PageSkeleton.vue'
import SectionHead from '../components/SectionHead.vue'
import TrackList from '../components/TrackList.vue'
import { usePlayerStore } from '../stores/player'
import { formatDate, formatYear } from '../utils/format'

const route = useRoute()
const player = usePlayerStore()

const detail = ref<AlbumDetail | null>(null)
const loading = ref(true)

const totalMinutes = computed(() => {
  if (!detail.value) return 0
  const seconds = detail.value.tracks.reduce((sum, track) => sum + (track.durationSeconds || 0), 0)
  return Math.max(1, Math.round(seconds / 60))
})

async function load() {
  loading.value = true
  try {
    const response = await albumApi.detail(Number(route.params.id))
    detail.value = response.data
  } catch {
    detail.value = null
  } finally {
    loading.value = false
  }
}

function playAll() {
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
