<template>
  <div>
    <section class="hero">
      <p class="hero-kicker">ORIGINAL PROJECT · SPRING BOOT + VUE 3</p>
      <h1>把夜晚、通勤和周末<br />放进同一张歌单。</h1>
      <p class="hero-copy">
        Music Online 是一个原创的在线音乐平台：浏览曲库、创建歌单、收藏歌曲，
        后台还能上传音频与封面。
      </p>
      <div class="hero-actions">
        <router-link class="btn primary" to="/playlists">浏览歌单</router-link>
        <button class="btn" @click="playHot">播放热门</button>
      </div>
    </section>

    <section class="section">
      <div class="section-head">
        <h2>热门歌曲</h2>
        <router-link to="/search">查看全部</router-link>
      </div>
      <TrackList :tracks="hotTracks" />
    </section>

    <section class="section">
      <div class="section-head">
        <h2>最新专辑</h2>
        <router-link to="/search">搜索曲库</router-link>
      </div>
      <div class="card-grid">
        <router-link v-for="album in albums" :key="album.id" class="card" :to="`/albums/${album.id}`">
          <CoverImage :src="album.coverPath" :alt="album.title" />
          <div class="card-title">{{ album.title }}</div>
          <div class="card-meta">
            {{ artistNames[album.artistId] || '未知歌手' }}
            <span v-if="album.releaseDate"> · {{ album.releaseDate }}</span>
          </div>
        </router-link>
      </div>
    </section>

    <section class="section">
      <div class="section-head">
        <h2>公开歌单</h2>
        <router-link to="/playlists">全部歌单</router-link>
      </div>
      <div class="card-grid">
        <router-link v-for="playlist in playlists" :key="playlist.id" class="card" :to="`/playlists/${playlist.id}`">
          <CoverImage :src="playlist.coverUrl" :alt="playlist.name" />
          <div class="card-title">{{ playlist.name }}</div>
          <div class="card-meta">{{ playlist.ownerName }} · {{ playlist.trackCount }} 首</div>
        </router-link>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { albumApi, artistApi, playlistApi, trackApi } from '../api'
import type { Album, Artist, Playlist, Track } from '../api/types'
import CoverImage from '../components/CoverImage.vue'
import TrackList from '../components/TrackList.vue'
import { usePlayerStore } from '../stores/player'

const player = usePlayerStore()
const hotTracks = ref<Track[]>([])
const albums = ref<Album[]>([])
const playlists = ref<Playlist[]>([])
const artists = ref<Artist[]>([])

const artistNames = computed<Record<number, string>>(() =>
  Object.fromEntries(artists.value.map((artist) => [artist.id, artist.name]))
)

function playHot() {
  if (hotTracks.value.length > 0) {
    player.playTrack(hotTracks.value[0], hotTracks.value)
  }
}

onMounted(async () => {
  const [trackPage, albumPage, playlistPage, artistPage] = await Promise.all([
    trackApi.list({ sort: 'hot', size: 8 }),
    albumApi.list({ size: 6 }),
    playlistApi.list({ size: 6 }),
    artistApi.list({ size: 100 })
  ])
  hotTracks.value = trackPage.data.items
  albums.value = albumPage.data.items
  playlists.value = playlistPage.data.items
  artists.value = artistPage.data.items
})
</script>

<style scoped>
.hero {
  padding: 44px 0 54px;
}

.hero-kicker {
  margin: 0 0 14px;
  color: var(--accent);
  font-size: 12px;
  letter-spacing: 2.4px;
}

.hero h1 {
  margin: 0;
  font-size: clamp(34px, 5vw, 58px);
  line-height: 1.12;
  letter-spacing: -1.6px;
}

.hero-copy {
  max-width: 620px;
  margin: 18px 0 24px;
  color: var(--muted);
  line-height: 1.8;
}

.hero-actions {
  display: flex;
  gap: 12px;
}
</style>
