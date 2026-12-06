<template>
  <div>
    <div class="search-hero">
      <p class="eyebrow">Search the catalogue</p>
      <h1 class="display">想听点什么？</h1>
      <form class="search-field" role="search" @submit.prevent="submit">
        <Search :size="22" :stroke-width="1.4" />
        <input
          v-model="input"
          type="search"
          autofocus
          :placeholder="source === 'jamendo' ? '试试 jazz、lofi、piano…' : '歌曲、歌手或专辑…'"
          aria-label="搜索关键词"
        />
        <button
          v-if="input"
          class="icon-btn"
          type="button"
          aria-label="清空搜索"
          @click="clearAll"
        >
          <X :size="16" :stroke-width="1.6" />
        </button>
        <button class="btn small" type="submit">搜索</button>
      </form>

      <div class="source-tabs" role="tablist" aria-label="搜索来源">
        <button
          type="button"
          role="tab"
          :aria-selected="source === 'local'"
          :class="{ active: source === 'local' }"
          @click="switchSource('local')"
        >
          本地曲库
        </button>
        <button
          type="button"
          role="tab"
          :aria-selected="source === 'jamendo'"
          :class="{ active: source === 'jamendo' }"
          @click="switchSource('jamendo')"
        >
          <Radio :size="13" :stroke-width="1.6" />
          Jamendo 在线曲库
          <span v-if="jamendoStatus && !jamendoStatus.configured" class="source-state">未配置</span>
        </button>
      </div>
    </div>

    <!-- ============ Jamendo 在线曲库 ============ -->
    <template v-if="source === 'jamendo'">
      <div class="external-banner">
        <Radio :size="15" :stroke-width="1.6" />
        <span>
          在线试听由
          <a href="https://www.jamendo.com" target="_blank" rel="noopener noreferrer">Jamendo</a>
          提供，音频不落库；请遵守每首曲目的 CC 许可并保留作者署名。
        </span>
      </div>

      <EmptyState
        v-if="jamendoStatus && !jamendoStatus.configured"
        title="Jamendo 尚未配置"
        description="在后端设置 JAMENDO_CLIENT_ID 环境变量并重启服务即可启用。client_id 可在 devportal.jamendo.com 免费申请。"
      >
        <template #icon>
          <KeyRound :size="22" :stroke-width="1.4" />
        </template>
      </EmptyState>

      <EmptyState
        v-else-if="!keyword"
        title="搜索 Jamendo 在线曲库"
        description="试试英文关键词，例如 jazz、lofi、piano、chill。中文关键词的命中率会低一些。"
      >
        <template #icon>
          <Radio :size="22" :stroke-width="1.4" />
        </template>
      </EmptyState>

      <PageSkeleton v-else-if="jamendoLoading" variant="list" />

      <EmptyState
        v-else-if="jamendoError"
        title="Jamendo 暂时不可用"
        :description="jamendoError"
      >
        <template #action>
          <button class="btn small" type="button" @click="reloadExternal">重试</button>
        </template>
      </EmptyState>

      <template v-else>
        <div class="search-summary">
          <span>“{{ keyword }}” 的 Jamendo 搜索结果</span>
          <span class="faint">·</span>
          <span>{{ jamendoTracks.length }} 条</span>
          <span class="badge">Online</span>
        </div>
        <TrackList
          :tracks="externalPlayables"
          external
          empty-text="没有找到可播放的曲目"
          empty-description="换个英文关键词，或者回到本地曲库。"
        />
      </template>
    </template>

    <!-- ============ 本地曲库 ============ -->
    <template v-else>
      <div class="search-summary">
        <template v-if="keyword">
          <span>“{{ keyword }}” 的搜索结果</span>
          <span class="faint">·</span>
          <span>{{ totalResults }} 条</span>
        </template>
        <template v-else-if="genre">
          <span>曲风筛选</span>
        </template>
        <span v-if="genre" class="badge">
          {{ genre }}
          <button type="button" aria-label="清除曲风筛选" @click="clearGenre">
            <X :size="11" :stroke-width="1.8" />
          </button>
        </span>
      </div>

      <PageSkeleton v-if="loading" variant="list" />

      <template v-else-if="!hasQuery">
        <section class="section">
          <div class="section-head">
            <div class="section-head-copy">
              <span class="eyebrow plain">Browse by genre</span>
              <h2>从曲风开始</h2>
            </div>
          </div>
          <div class="genre-chips">
            <router-link
              v-for="item in genres"
              :key="item"
              class="genre-chip"
              :to="{ name: 'search', query: { genre: item } }"
            >
              <span>{{ item }}</span>
              <ArrowUpRight :size="15" :stroke-width="1.4" />
            </router-link>
          </div>
        </section>

        <EmptyState
          title="输入关键词开始探索"
          description="可以试试歌手名、专辑名，或者一句你记得的歌词。"
        >
          <template #icon>
            <SearchX :size="22" :stroke-width="1.4" />
          </template>
        </EmptyState>
      </template>

      <template v-else>
        <section v-if="tracks.length > 0" class="search-group">
          <h2>歌曲 <small>{{ trackTotal }} results</small></h2>
          <TrackList :tracks="tracks" />
        </section>

        <section v-if="albums.length > 0" class="search-group">
          <h2>专辑 <small>{{ albums.length }} results</small></h2>
          <div class="card-grid">
            <router-link
              v-for="album in albums"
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

        <section v-if="artists.length > 0" class="search-group">
          <h2>歌手 <small>{{ artists.length }} results</small></h2>
          <div class="artist-strip">
            <router-link
              v-for="artist in artists"
              :key="artist.id"
              :to="`/artists/${artist.id}`"
              class="artist-tile"
            >
              <div class="avatar">
                <img v-if="artist.avatarPath" :src="artist.avatarPath" :alt="artist.name" loading="lazy" />
                <template v-else>{{ initials(artist.name) }}</template>
              </div>
              <div>
                <strong>{{ artist.name }}</strong>
                <span>歌手</span>
              </div>
            </router-link>
          </div>
        </section>

        <EmptyState
          v-if="tracks.length === 0 && albums.length === 0 && artists.length === 0"
          title="没有找到相关结果"
          description="换个关键词试试，或者按曲风浏览。"
        >
          <template #action>
            <button class="btn small" type="button" @click="clearAll">清除筛选</button>
          </template>
        </EmptyState>
      </template>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowUpRight, KeyRound, Radio, Search, SearchX, X } from 'lucide-vue-next'
import { albumApi, artistApi, externalApi, trackApi } from '../api'
import type {
  Album,
  Artist,
  ExternalStatus,
  ExternalTrack,
  Track
} from '../api/types'
import CoverImage from '../components/CoverImage.vue'
import EmptyState from '../components/EmptyState.vue'
import PageSkeleton from '../components/PageSkeleton.vue'
import TrackList from '../components/TrackList.vue'
import { toast } from '../stores/toast'
import { externalTrackId, formatYear, initials } from '../utils/format'

type SearchSource = 'local' | 'jamendo'

const route = useRoute()
const router = useRouter()

const input = ref('')
const keyword = ref('')
const genre = ref('')
const tracks = ref<Track[]>([])
const albums = ref<Album[]>([])
const artists = ref<Artist[]>([])
const trackTotal = ref(0)
const loading = ref(false)
const genres = ref<string[]>([])
let debounceTimer: number | undefined

const jamendoStatus = ref<ExternalStatus | null>(null)
const jamendoTracks = ref<ExternalTrack[]>([])
const jamendoLoading = ref(false)
const jamendoError = ref('')

const source = computed<SearchSource>(() =>
  route.query.source === 'jamendo' ? 'jamendo' : 'local'
)

const hasQuery = computed(() => Boolean(keyword.value || genre.value))
const totalResults = computed(
  () => tracks.value.length + albums.value.length + artists.value.length
)

const externalPlayables = computed<Track[]>(() =>
  jamendoTracks.value.map((track) => ({
    id: externalTrackId(track.id),
    title: track.title,
    artistName: track.artistName,
    albumTitle: track.albumTitle,
    durationSeconds: track.durationSeconds,
    audioUrl: track.audioUrl,
    coverUrl: track.coverUrl,
    external: true,
    provider: track.provider,
    sourceUrl: track.sourceUrl,
    licenseLabel: track.licenseLabel
  }))
)

async function loadLocal(q: string, g: string) {
  loading.value = true
  try {
    const [trackResponse, albumResponse, artistResponse] = await Promise.all([
      trackApi.list({
        keyword: q || undefined,
        genre: g || undefined,
        size: 50
      }),
      q ? albumApi.list({ keyword: q, size: 12 }) : Promise.resolve(null),
      q ? artistApi.list({ keyword: q, size: 12 }) : Promise.resolve(null)
    ])
    tracks.value = trackResponse.data.items
    trackTotal.value = trackResponse.data.total
    albums.value = albumResponse ? albumResponse.data.items : []
    artists.value = artistResponse ? artistResponse.data.items : []
  } catch (error) {
    toast((error as Error).message, 'error')
  } finally {
    loading.value = false
  }
}

async function ensureJamendoStatus(): Promise<ExternalStatus> {
  if (jamendoStatus.value) return jamendoStatus.value
  try {
    const response = await externalApi.jamendoStatus()
    jamendoStatus.value = response.data
  } catch {
    jamendoStatus.value = { configured: false, provider: 'jamendo' }
  }
  return jamendoStatus.value
}

async function loadJamendo(q: string) {
  jamendoLoading.value = true
  jamendoError.value = ''
  try {
    const response = await externalApi.jamendoSearch(q, 20)
    jamendoTracks.value = response.data
  } catch (error) {
    jamendoTracks.value = []
    jamendoError.value = (error as Error).message
  } finally {
    jamendoLoading.value = false
  }
}

async function runSearch() {
  const q = String(route.query.q || '').trim()
  const g = String(route.query.genre || '').trim()
  keyword.value = q
  genre.value = g
  input.value = q

  if (source.value === 'jamendo') {
    if (!q) {
      jamendoTracks.value = []
      jamendoError.value = ''
      return
    }
    const status = await ensureJamendoStatus()
    if (!status.configured) {
      jamendoTracks.value = []
      return
    }
    await loadJamendo(q)
    return
  }

  if (!q && !g) {
    tracks.value = []
    albums.value = []
    artists.value = []
    trackTotal.value = 0
    return
  }
  await loadLocal(q, g)
}

function currentQuery(): Record<string, string> {
  const query: Record<string, string> = {}
  if (input.value.trim()) query.q = input.value.trim()
  if (source.value === 'jamendo') {
    query.source = 'jamendo'
  } else if (genre.value) {
    query.genre = genre.value
  }
  return query
}

function submit() {
  window.clearTimeout(debounceTimer)
  router.push({ name: 'search', query: currentQuery() })
}

function switchSource(next: SearchSource) {
  window.clearTimeout(debounceTimer)
  const query: Record<string, string> = {}
  if (keyword.value) query.q = keyword.value
  if (next === 'jamendo') {
    query.source = 'jamendo'
  } else if (genre.value) {
    query.genre = genre.value
  }
  router.replace({ name: 'search', query })
}

function clearGenre() {
  const query: Record<string, string> = {}
  if (keyword.value) query.q = keyword.value
  router.replace({ name: 'search', query })
}

function clearAll() {
  window.clearTimeout(debounceTimer)
  input.value = ''
  const query: Record<string, string> = source.value === 'jamendo' ? { source: 'jamendo' } : {}
  router.replace({ name: 'search', query })
}

function reloadExternal() {
  if (keyword.value) {
    loadJamendo(keyword.value)
  }
}

watch(
  () => `${route.query.q || ''}|${route.query.genre || ''}|${route.query.source || ''}`,
  runSearch,
  { immediate: true }
)

watch(input, (value) => {
  const q = value.trim()
  if (q === keyword.value) return
  window.clearTimeout(debounceTimer)
  debounceTimer = window.setTimeout(() => {
    const query: Record<string, string> = {}
    if (q) query.q = q
    if (source.value === 'jamendo') {
      query.source = 'jamendo'
    } else if (genre.value) {
      query.genre = genre.value
    }
    router.replace({ name: 'search', query })
  }, 320)
})

async function loadGenres() {
  try {
    const response = await trackApi.genres()
    genres.value = response.data
  } catch {
    genres.value = ['Folk', 'Electronic', 'Pop', 'Jazz', 'Rock', 'Classical', 'Ambient']
  }
}

onMounted(() => {
  loadGenres()
  ensureJamendoStatus()
})

onBeforeUnmount(() => {
  window.clearTimeout(debounceTimer)
})
</script>

<style scoped>
.genre-chips {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 10px;
}

.genre-chip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 18px;
  color: var(--ink-2);
  font-size: 12px;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  transition: 0.2s ease;
}

.genre-chip:hover {
  color: var(--gold-bright);
  border-color: var(--gold);
  background: rgba(200, 166, 107, 0.05);
  transform: translateY(-2px);
}
</style>
