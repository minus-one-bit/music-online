<template>
  <PageSkeleton v-if="loading" variant="home" />

  <EmptyState
    v-else-if="error"
    title="曲库暂时不可用"
    :description="error"
  >
    <template #action>
      <button class="btn small" type="button" @click="load">重新加载</button>
    </template>
  </EmptyState>

  <div v-else>
    <section class="hero">
      <div>
        <p class="eyebrow">Independent music platform · Issue 01</p>
        <h1 class="display">
          把夜晚、通勤和周末<br />
          放进<span class="gold-accent">同一张歌单。</span>
        </h1>
        <p class="hero-copy">
          Music Online 是一个独立完成的在线音乐平台：浏览曲库、创建歌单、
          收藏歌曲，后台还能上传音频与封面。
        </p>
        <div class="hero-actions">
          <button class="btn gold" type="button" :disabled="hotTracks.length === 0" @click="playHot">
            <Play :size="15" fill="currentColor" />
            播放热门
          </button>
          <router-link class="btn" to="/playlists">浏览歌单</router-link>
        </div>
        <div class="hero-meta">
          <div><strong>{{ totalTracks }}</strong><span>Tracks</span></div>
          <div><strong>{{ totalArtists }}</strong><span>Artists</span></div>
          <div><strong>{{ totalAlbums }}</strong><span>Albums</span></div>
        </div>
      </div>

      <div v-if="featured" class="hero-feature">
        <span class="hero-feature-rule" aria-hidden="true"></span>
        <div class="hero-feature-cover">
          <router-link :to="`/albums/${featured.id}`" :aria-label="`查看专辑 ${featured.title}`">
            <CoverImage :src="featured.coverPath" :alt="featured.title" />
          </router-link>
          <button
            class="hero-feature-play"
            type="button"
            :disabled="featuredLoading"
            aria-label="播放精选专辑"
            @click="playFeatured"
          >
            <Loader2 v-if="featuredLoading" class="spin" :size="20" :stroke-width="1.8" />
            <Play v-else :size="20" fill="currentColor" />
          </button>
        </div>
        <div class="hero-feature-info">
          <div>
            <span class="eyebrow plain">Featured album</span>
            <h3>{{ featured.title }}</h3>
            <p>{{ artistNames[featured.artistId] || '未知歌手' }} · {{ formatYear(featured.releaseDate) }}</p>
          </div>
          <span class="hero-feature-no">01</span>
        </div>
      </div>
    </section>

    <div v-if="genres.length > 0" class="genre-index" aria-label="曲风索引">
      <router-link
        v-for="genre in genres"
        :key="genre"
        :to="{ name: 'search', query: { genre } }"
      >
        {{ genre }}
      </router-link>
    </div>

    <section class="section" style="margin-top: 56px">
      <SectionHead
        eyebrow="The chart"
        index="01"
        title="热门歌曲"
        link-to="/search"
        link-text="全部曲库"
      />
      <TrackList :tracks="hotTracks" empty-text="还没有热门歌曲" />
    </section>

    <section v-if="recommendations.length > 0" class="section">
      <SectionHead eyebrow="For you" title="为你推荐" />
      <p class="recommend-reason">{{ recommendationReason }}</p>
      <TrackList :tracks="recommendations" />
    </section>

    <section class="section">
      <SectionHead
        eyebrow="New releases"
        index="02"
        title="最新专辑"
        link-to="/search"
        link-text="搜索专辑"
      />
      <div class="card-grid">
        <router-link
          v-for="album in albums"
          :key="album.id"
          class="cover-card"
          :to="`/albums/${album.id}`"
        >
          <CoverImage :src="album.coverPath" :alt="album.title" />
          <div class="cover-card-title">{{ album.title }}</div>
          <div class="cover-card-meta">
            {{ artistNames[album.artistId] || '未知歌手' }}
            <template v-if="album.releaseDate"> · {{ formatYear(album.releaseDate) }}</template>
          </div>
        </router-link>
      </div>
      <EmptyState v-if="albums.length === 0" title="暂无专辑" description="后台添加专辑后会出现在这里。" />
    </section>

    <section class="section">
      <SectionHead
        eyebrow="Collections"
        index="03"
        title="精选歌单"
        link-to="/playlists"
        link-text="全部歌单"
      />
      <div v-if="playlists.length > 0" class="collection-list">
        <router-link
          v-for="(playlist, index) in playlists"
          :key="playlist.id"
          :to="`/playlists/${playlist.id}`"
          class="collection-row"
        >
          <span class="collection-no">{{ padIndex(index) }}</span>
          <CoverImage :src="playlist.coverUrl" :alt="playlist.name" />
          <div class="collection-copy">
            <h3>{{ playlist.name }}</h3>
            <p>{{ playlist.description || '一张等待被听见的歌单。' }}</p>
          </div>
          <span class="collection-count">{{ playlist.trackCount }} tracks</span>
          <span class="collection-arrow">
            <ArrowUpRight :size="16" :stroke-width="1.5" />
          </span>
        </router-link>
      </div>
      <EmptyState v-else title="还没有公开歌单" description="登录后创建第一张歌单。" />
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ArrowUpRight, Loader2, Play } from 'lucide-vue-next'
import { albumApi, artistApi, playlistApi, recommendationApi, trackApi } from '../api'
import type { Album, Artist, Playlist, Track } from '../api/types'
import CoverImage from '../components/CoverImage.vue'
import EmptyState from '../components/EmptyState.vue'
import PageSkeleton from '../components/PageSkeleton.vue'
import SectionHead from '../components/SectionHead.vue'
import TrackList from '../components/TrackList.vue'
import { useAuthStore } from '../stores/auth'
import { usePlayerStore } from '../stores/player'
import { toast } from '../stores/toast'
import { formatYear, padIndex } from '../utils/format'

const auth = useAuthStore()
const player = usePlayerStore()

const recommendations = ref<Track[]>([])
const recommendationReason = ref('')

const loading = ref(true)
const error = ref('')
const hotTracks = ref<Track[]>([])
const albums = ref<Album[]>([])
const playlists = ref<Playlist[]>([])
const artists = ref<Artist[]>([])
const genres = ref<string[]>([])
const totalTracks = ref(0)
const totalArtists = ref(0)
const totalAlbums = ref(0)
const featuredLoading = ref(false)

const artistNames = computed<Record<number, string>>(() =>
  Object.fromEntries(artists.value.map((artist) => [artist.id, artist.name]))
)

const featured = computed(() => albums.value[0] || null)

function playHot() {
  if (hotTracks.value.length > 0) {
    player.playTrack(hotTracks.value[0], hotTracks.value)
  }
}

async function playFeatured() {
  if (!featured.value || featuredLoading.value) return
  featuredLoading.value = true
  try {
    const response = await albumApi.detail(featured.value.id)
    if (response.data.tracks.length > 0) {
      player.playTrack(response.data.tracks[0], response.data.tracks)
    } else {
      toast('这张专辑还没有曲目', 'error')
    }
  } catch (err) {
    toast((err as Error).message, 'error')
  } finally {
    featuredLoading.value = false
  }
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const recommendationRequest = auth.isLoggedIn
      ? recommendationApi.get(8).catch(() => null)
      : Promise.resolve(null)
    const [trackPage, albumPage, playlistPage, artistPage, genreResponse, recommendationResponse] =
      await Promise.all([
        trackApi.list({ sort: 'hot', size: 8 }),
        albumApi.list({ size: 6 }),
        playlistApi.list({ size: 6 }),
        artistApi.list({ size: 100 }),
        trackApi.genres(),
        recommendationRequest
      ])
    hotTracks.value = trackPage.data.items
    totalTracks.value = trackPage.data.total
    albums.value = albumPage.data.items
    totalAlbums.value = albumPage.data.total
    playlists.value = playlistPage.data.items
    artists.value = artistPage.data.items
    totalArtists.value = artistPage.data.total
    genres.value = genreResponse.data
    if (recommendationResponse?.data.personalized) {
      recommendations.value = recommendationResponse.data.items
      recommendationReason.value = recommendationResponse.data.reason
    }
  } catch (err) {
    error.value = (err as Error).message
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.gold-accent {
  color: var(--gold-bright);
}

.recommend-reason {
  margin: -8px 0 18px;
  color: var(--faint);
  font-size: 10.5px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.spin {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
