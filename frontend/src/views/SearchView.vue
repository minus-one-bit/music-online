<template>
  <div>
    <h1 class="page-title">搜索</h1>
    <p class="page-subtitle">
      <template v-if="keyword">“{{ keyword }}” 的搜索结果，共 {{ total }} 首</template>
      <template v-else>输入关键词，搜索歌曲、歌手或专辑。</template>
    </p>

    <form class="search-row" @submit.prevent="runSearch">
      <input v-model="input" placeholder="输入关键词…" />
      <button class="btn primary" type="submit">搜索</button>
    </form>

    <div v-if="loading" class="empty">正在搜索…</div>
    <TrackList v-else :tracks="tracks" />
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { trackApi } from '../api'
import type { Track } from '../api/types'
import TrackList from '../components/TrackList.vue'

const route = useRoute()
const router = useRouter()
const keyword = ref('')
const input = ref('')
const tracks = ref<Track[]>([])
const total = ref(0)
const loading = ref(false)

async function load(value: string) {
  keyword.value = value
  input.value = value
  loading.value = true
  try {
    const response = await trackApi.list({ keyword: value, size: 50 })
    tracks.value = response.data.items
    total.value = response.data.total
  } finally {
    loading.value = false
  }
}

function runSearch() {
  router.push({ name: 'search', query: { q: input.value } })
}

watch(
  () => route.query.q,
  (value) => load(String(value || '')),
  { immediate: true }
)
</script>

<style scoped>
.search-row {
  display: flex;
  gap: 10px;
  max-width: 560px;
  margin-bottom: 24px;
}

.search-row input {
  flex: 1;
  height: 40px;
  padding: 0 14px;
  color: var(--text);
  background: var(--panel);
  border: 1px solid var(--line);
  border-radius: 9px;
  outline: none;
}
</style>
