<template>
  <div>
    <div class="page-head">
      <div>
        <p class="eyebrow">Your library</p>
        <h1 class="display">我的音乐库</h1>
        <p class="lead">收藏、历史与歌单，都收在这一页。</p>
      </div>
      <div class="page-head-actions">
        <button
          v-if="currentTracks.length > 0 && tab !== 'playlists'"
          class="btn gold"
          type="button"
          @click="playCurrent"
        >
          <Play :size="15" fill="currentColor" />
          播放全部
        </button>
        <router-link
          v-if="tab === 'playlists'"
          class="btn gold"
          to="/playlists?create=1"
        >
          <Plus :size="15" :stroke-width="1.8" />
          新建歌单
        </router-link>
      </div>
    </div>

    <div class="stat-row">
      <div class="stat">
        <strong>{{ library.favorites.length }}</strong>
        <span>收藏歌曲</span>
      </div>
      <div class="stat">
        <strong>{{ library.myPlaylists.length }}</strong>
        <span>我的歌单</span>
      </div>
      <div class="stat">
        <strong>{{ library.history.length }}</strong>
        <span>播放历史</span>
      </div>
      <div class="stat">
        <strong>{{ totalMinutes }}</strong>
        <span>收藏时长 / 分钟</span>
      </div>
    </div>

    <div class="tabs" role="tablist">
      <button
        type="button"
        role="tab"
        :aria-selected="tab === 'favorites'"
        :class="{ active: tab === 'favorites' }"
        @click="switchTab('favorites')"
      >
        收藏歌曲 <span class="tab-count">{{ library.favorites.length }}</span>
      </button>
      <button
        type="button"
        role="tab"
        :aria-selected="tab === 'history'"
        :class="{ active: tab === 'history' }"
        @click="switchTab('history')"
      >
        播放历史 <span class="tab-count">{{ library.history.length }}</span>
      </button>
      <button
        type="button"
        role="tab"
        :aria-selected="tab === 'playlists'"
        :class="{ active: tab === 'playlists' }"
        @click="switchTab('playlists')"
      >
        我的歌单 <span class="tab-count">{{ library.myPlaylists.length }}</span>
      </button>
    </div>

    <PageSkeleton v-if="loading" variant="list" />

    <template v-else>
      <template v-if="tab === 'favorites'">
        <TrackList
          :tracks="library.favorites"
          empty-text="还没有收藏歌曲"
          empty-description="在歌曲右侧点一下爱心，它就会出现在这里。"
        />
      </template>

      <template v-else-if="tab === 'history'">
        <TrackList
          :tracks="library.history"
          empty-text="还没有播放记录"
          empty-description="随便播放一首歌，历史就会开始积累。"
        />
      </template>

      <template v-else>
        <div v-if="library.myPlaylists.length > 0" class="playlist-grid">
          <router-link
            v-for="(playlist, index) in library.myPlaylists"
            :key="playlist.id"
            :to="`/playlists/${playlist.id}`"
            class="playlist-card"
          >
            <CoverImage :src="playlist.coverUrl" :alt="playlist.name" />
            <div class="playlist-card-body">
              <div style="min-width: 0">
                <h3>{{ playlist.name }}</h3>
                <p>
                  {{ playlist.visibility === 'PRIVATE' ? '私密' : '公开' }}
                  · {{ playlist.trackCount }} 首
                </p>
              </div>
              <span class="playlist-card-no">{{ padIndex(index) }}</span>
            </div>
          </router-link>
        </div>
        <EmptyState
          v-else
          title="还没有歌单"
          description="建一张歌单，把这段时间的情绪收进去。"
        >
          <template #action>
            <router-link class="btn small" to="/playlists?create=1">新建歌单</router-link>
          </template>
        </EmptyState>
      </template>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Play, Plus } from 'lucide-vue-next'
import CoverImage from '../components/CoverImage.vue'
import EmptyState from '../components/EmptyState.vue'
import PageSkeleton from '../components/PageSkeleton.vue'
import TrackList from '../components/TrackList.vue'
import { useLibraryStore } from '../stores/library'
import { usePlayerStore } from '../stores/player'
import { toast } from '../stores/toast'
import { padIndex } from '../utils/format'

type Tab = 'favorites' | 'history' | 'playlists'

const route = useRoute()
const router = useRouter()
const library = useLibraryStore()
const player = usePlayerStore()

const loading = ref(true)

const tab = computed<Tab>(() => {
  const value = String(route.query.tab || 'favorites')
  return value === 'history' || value === 'playlists' ? value : 'favorites'
})

const currentTracks = computed(() => {
  if (tab.value === 'history') return library.history
  if (tab.value === 'favorites') return library.favorites
  return []
})

const totalMinutes = computed(() => {
  const seconds = library.favorites.reduce((sum, track) => sum + (track.durationSeconds || 0), 0)
  return Math.round(seconds / 60)
})

function switchTab(next: Tab) {
  router.replace({ name: 'library', query: next === 'favorites' ? {} : { tab: next } })
}

function playCurrent() {
  if (currentTracks.value.length > 0) {
    player.playTrack(currentTracks.value[0], currentTracks.value)
  }
}

async function load() {
  loading.value = true
  try {
    await library.refresh(true)
  } catch (error) {
    toast((error as Error).message, 'error')
  } finally {
    loading.value = false
  }
}

watch(
  () => route.query.tab,
  () => window.scrollTo(0, 0)
)

onMounted(load)
</script>

<style scoped>
.tab-count {
  margin-left: 4px;
  color: var(--faint);
  font-size: 10px;
  font-variant-numeric: tabular-nums;
}
</style>
