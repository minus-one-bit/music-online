<template>
  <div>
    <div class="page-head">
      <div>
        <p class="eyebrow">Public collections</p>
        <h1 class="display">公开歌单</h1>
        <p class="lead">别人的深夜循环，也可能成为你的下一张收藏。</p>
      </div>
      <div class="page-head-actions">
        <button v-if="auth.isLoggedIn" class="btn gold" type="button" @click="openCreate">
          <Plus :size="15" :stroke-width="1.8" />
          新建歌单
        </button>
        <router-link v-else class="btn" :to="{ name: 'login', query: { redirect: '/playlists' } }">
          登录后创建
        </router-link>
      </div>
    </div>

    <PageSkeleton v-if="loading" variant="grid" />

    <template v-else>
      <div v-if="playlists.length > 0" class="playlist-grid">
        <router-link
          v-for="(playlist, index) in playlists"
          :key="playlist.id"
          :to="`/playlists/${playlist.id}`"
          class="playlist-card"
        >
          <CoverImage :src="playlist.coverUrl" :alt="playlist.name" />
          <div class="playlist-card-body">
            <div style="min-width: 0">
              <h3>{{ playlist.name }}</h3>
              <p>{{ playlist.ownerName }} · {{ playlist.trackCount }} 首</p>
            </div>
            <span class="playlist-card-no">{{ padIndex(index) }}</span>
          </div>
        </router-link>
      </div>

      <EmptyState
        v-else
        title="还没有公开歌单"
        description="成为第一个创建歌单的人，把喜欢的歌整理在一起。"
      >
        <template #action>
          <button v-if="auth.isLoggedIn" class="btn small" type="button" @click="openCreate">
            新建歌单
          </button>
          <router-link v-else class="btn small" to="/login">登录后创建</router-link>
        </template>
      </EmptyState>
    </template>

    <Modal
      v-model:open="modalOpen"
      title="新建歌单"
      eyebrow="New collection"
      @close="clearCreateQuery"
    >
      <form class="auth-form" @submit.prevent="createPlaylist">
        <div class="field">
          <label for="playlist-name">歌单名称</label>
          <input id="playlist-name" v-model="form.name" maxlength="100" required placeholder="例如：凌晨两点的城市" />
        </div>
        <div class="field">
          <label for="playlist-desc">描述</label>
          <textarea id="playlist-desc" v-model="form.description" maxlength="500" placeholder="一句话说明这张歌单的气质。" />
        </div>
        <div class="field">
          <label for="playlist-visibility">可见性</label>
          <select id="playlist-visibility" v-model="form.visibility">
            <option value="PUBLIC">公开 · 所有人可见</option>
            <option value="PRIVATE">私密 · 仅自己可见</option>
          </select>
        </div>
        <div class="field">
          <label for="playlist-cover">封面 URL（可选）</label>
          <input id="playlist-cover" v-model="form.coverUrl" placeholder="/media/... 或 https://..." />
        </div>
        <div class="modal-foot">
          <button class="btn ghost" type="button" @click="closeModal">取消</button>
          <button class="btn gold" type="submit" :disabled="creating">
            {{ creating ? '创建中…' : '创建歌单' }}
          </button>
        </div>
      </form>
    </Modal>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Plus } from 'lucide-vue-next'
import { playlistApi } from '../api'
import type { Playlist } from '../api/types'
import CoverImage from '../components/CoverImage.vue'
import EmptyState from '../components/EmptyState.vue'
import Modal from '../components/Modal.vue'
import PageSkeleton from '../components/PageSkeleton.vue'
import { useAuthStore } from '../stores/auth'
import { useLibraryStore } from '../stores/library'
import { toast } from '../stores/toast'
import { padIndex } from '../utils/format'

const auth = useAuthStore()
const library = useLibraryStore()
const route = useRoute()
const router = useRouter()

const playlists = ref<Playlist[]>([])
const loading = ref(true)
const modalOpen = ref(false)
const creating = ref(false)
const form = reactive({ name: '', description: '', visibility: 'PUBLIC', coverUrl: '' })

async function load() {
  loading.value = true
  try {
    const response = await playlistApi.list({ size: 50 })
    playlists.value = response.data.items
  } catch (error) {
    toast((error as Error).message, 'error')
  } finally {
    loading.value = false
  }
}

function openCreate() {
  if (!auth.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
  modalOpen.value = true
}

function closeModal() {
  modalOpen.value = false
  clearCreateQuery()
}

function clearCreateQuery() {
  if (!route.query.create) return
  const query = { ...route.query }
  delete query.create
  router.replace({ name: 'playlists', query })
}

async function createPlaylist() {
  if (!form.name.trim()) {
    toast('请先给歌单起个名字', 'error')
    return
  }
  creating.value = true
  try {
    const response = await playlistApi.create({
      name: form.name.trim(),
      description: form.description.trim() || undefined,
      visibility: form.visibility,
      coverUrl: form.coverUrl.trim() || undefined
    })
    toast('歌单已创建')
    modalOpen.value = false
    clearCreateQuery()
    form.name = ''
    form.description = ''
    form.visibility = 'PUBLIC'
    form.coverUrl = ''
    await Promise.all([load(), library.refresh(true)])
    router.push(`/playlists/${response.data.playlist.id}`)
  } catch (error) {
    toast((error as Error).message, 'error')
  } finally {
    creating.value = false
  }
}

watch(
  () => route.query.create,
  (value) => {
    if (value === '1') {
      openCreate()
    }
  },
  { immediate: true }
)

onMounted(load)
</script>
