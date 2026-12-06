<template>
  <div>
    <div class="page-head">
      <div>
        <p class="eyebrow">Console · Admin</p>
        <h1 class="display">管理后台</h1>
        <p class="lead">维护曲库、专辑与用户状态，上传音频和封面。</p>
      </div>
      <div class="page-head-actions">
        <button class="btn" type="button" :disabled="loading" @click="load">
          <RefreshCw :size="14" :stroke-width="1.6" :class="{ spin: loading }" />
          刷新数据
        </button>
        <button class="btn gold" type="button" @click="openCreate">
          <Plus :size="15" :stroke-width="1.8" />
          新增歌曲
        </button>
      </div>
    </div>

    <div v-if="stats" class="stat-row">
      <div class="stat">
        <strong>{{ stats.tracks }}</strong>
        <span>歌曲</span>
      </div>
      <div class="stat">
        <strong>{{ stats.artists }}</strong>
        <span>歌手</span>
      </div>
      <div class="stat">
        <strong>{{ stats.albums }}</strong>
        <span>专辑</span>
      </div>
      <div class="stat">
        <strong>{{ stats.playlists }}</strong>
        <span>歌单</span>
      </div>
      <div class="stat">
        <strong>{{ stats.users }}</strong>
        <span>用户</span>
      </div>
    </div>

    <div class="tabs admin-tabs" role="tablist">
      <button
        type="button"
        role="tab"
        :aria-selected="tab === 'catalog'"
        :class="{ active: tab === 'catalog' }"
        @click="tab = 'catalog'"
      >
        曲库管理
      </button>
      <button
        type="button"
        role="tab"
        :aria-selected="tab === 'users'"
        :class="{ active: tab === 'users' }"
        @click="tab = 'users'"
      >
        用户管理
      </button>
    </div>

    <PageSkeleton v-if="loading && tracks.length === 0" variant="list" />

    <template v-else-if="tab === 'catalog'">
      <div class="admin-toolbar">
        <div class="admin-filter">
          <Search :size="16" :stroke-width="1.5" />
          <input v-model="filter" type="search" placeholder="按歌曲、歌手或风格筛选" aria-label="筛选歌曲" />
        </div>
        <span class="faint admin-count">{{ filteredTracks.length }} / {{ tracks.length }} 首</span>
      </div>

      <div v-if="filteredTracks.length > 0" class="data-table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>歌曲</th>
              <th>歌手</th>
              <th>专辑</th>
              <th>风格</th>
              <th>时长</th>
              <th>播放</th>
              <th style="text-align: right">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="track in filteredTracks" :key="track.id">
              <td class="num faint">{{ track.id }}</td>
              <td>
                <div class="track-cell">
                  <CoverImage :src="track.coverUrl" :alt="track.title" />
                  <span>{{ track.title }}</span>
                </div>
              </td>
              <td>{{ track.artistName || '—' }}</td>
              <td>{{ track.albumTitle || '单曲' }}</td>
              <td>{{ track.genre || '—' }}</td>
              <td class="num">{{ formatDuration(track.durationSeconds) }}</td>
              <td class="num">{{ formatCount(track.playCount) }}</td>
              <td>
                <div class="cell-actions">
                  <button class="icon-btn" type="button" aria-label="编辑歌曲" @click="editTrack(track)">
                    <Pencil :size="14" :stroke-width="1.6" />
                  </button>
                  <button class="icon-btn" type="button" aria-label="删除歌曲" @click="deleteTrack(track)">
                    <Trash2 :size="14" :stroke-width="1.6" />
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <EmptyState
        v-else
        title="没有匹配的歌曲"
        description="换个筛选词，或者新增一首歌。"
      />
    </template>

    <template v-else>
      <div class="data-table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>用户名</th>
              <th>邮箱</th>
              <th>昵称</th>
              <th>角色</th>
              <th>状态</th>
              <th>注册时间</th>
              <th style="text-align: right">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in users" :key="user.id">
              <td class="num faint">{{ user.id }}</td>
              <td>{{ user.username }}</td>
              <td>{{ user.email }}</td>
              <td>{{ user.displayName || '—' }}</td>
              <td><span class="badge muted-badge">{{ user.role }}</span></td>
              <td>
                <span class="status-dot" :class="{ off: user.status !== 0 }">
                  {{ user.status === 0 ? '启用' : '禁用' }}
                </span>
              </td>
              <td class="num">{{ formatDate(user.createdAt) }}</td>
              <td>
                <div class="cell-actions">
                  <button class="btn small ghost" type="button" @click="toggleUser(user)">
                    {{ user.status === 0 ? '禁用' : '启用' }}
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </template>

    <Modal
      v-model:open="modalOpen"
      :title="editingId ? '编辑歌曲' : '新增歌曲'"
      eyebrow="Catalogue"
      wide
    >
      <form class="form-grid" @submit.prevent="saveTrack">
        <div class="field span-2">
          <label for="track-title">歌名</label>
          <input id="track-title" v-model="form.title" maxlength="200" required />
        </div>

        <div class="field">
          <label for="track-artist">歌手</label>
          <select id="track-artist" v-model.number="form.artistId" required>
            <option :value="undefined" disabled>选择歌手</option>
            <option v-for="artist in artists" :key="artist.id" :value="artist.id">
              {{ artist.name }}
            </option>
          </select>
        </div>

        <div class="field">
          <label for="track-album">专辑（可选）</label>
          <select id="track-album" v-model.number="form.albumId">
            <option :value="0">单曲</option>
            <option v-for="album in albums" :key="album.id" :value="album.id">
              {{ album.title }}
            </option>
          </select>
        </div>

        <div class="field">
          <label for="track-genre">风格</label>
          <input id="track-genre" v-model="form.genre" maxlength="50" placeholder="Folk / Pop / Jazz…" />
        </div>

        <div class="field">
          <label for="track-duration">时长（秒）</label>
          <input id="track-duration" v-model.number="form.durationSeconds" type="number" min="1" required />
        </div>

        <div class="field span-2">
          <label>音频文件</label>
          <label class="file-drop">
            <Upload :size="15" :stroke-width="1.6" />
            <span class="file-name">
              {{ uploadingAudio ? '上传中…' : audioFileName || '选择音频文件（wav / mp3）' }}
            </span>
            <input type="file" accept="audio/*" @change="onAudioFile" />
          </label>
        </div>

        <div class="field span-2">
          <label for="track-audio-url">音频 URL</label>
          <input id="track-audio-url" v-model="form.audioUrl" required placeholder="/media/uploads/xxx.wav" />
        </div>

        <div class="field span-2">
          <label>封面文件</label>
          <label class="file-drop">
            <Upload :size="15" :stroke-width="1.6" />
            <span class="file-name">
              {{ uploadingImage ? '上传中…' : imageFileName || '选择封面图片' }}
            </span>
            <input type="file" accept="image/*" @change="onImageFile" />
          </label>
        </div>

        <div class="field span-2">
          <label for="track-cover-url">封面 URL</label>
          <input id="track-cover-url" v-model="form.coverUrl" placeholder="/media/seed/covers/album-01.svg" />
        </div>

        <div class="modal-foot span-2">
          <button class="btn ghost" type="button" @click="modalOpen = false">取消</button>
          <button class="btn gold" type="submit" :disabled="saving">
            {{ saving ? '保存中…' : editingId ? '保存修改' : '创建歌曲' }}
          </button>
        </div>
      </form>
    </Modal>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import {
  Pencil,
  Plus,
  RefreshCw,
  Search,
  Trash2,
  Upload
} from 'lucide-vue-next'
import { adminApi, albumApi, artistApi, trackApi } from '../api'
import type { AdminStats, AdminUser, Album, Artist, Track, TrackPayload } from '../api/types'
import CoverImage from '../components/CoverImage.vue'
import EmptyState from '../components/EmptyState.vue'
import Modal from '../components/Modal.vue'
import PageSkeleton from '../components/PageSkeleton.vue'
import { confirmAction } from '../stores/confirm'
import { toast } from '../stores/toast'
import { formatCount, formatDate, formatDuration } from '../utils/format'

type Tab = 'catalog' | 'users'

const loading = ref(true)
const tab = ref<Tab>('catalog')
const filter = ref('')

const stats = ref<AdminStats | null>(null)
const tracks = ref<Track[]>([])
const users = ref<AdminUser[]>([])
const artists = ref<Artist[]>([])
const albums = ref<Album[]>([])

const modalOpen = ref(false)
const editingId = ref<number | null>(null)
const saving = ref(false)
const uploadingAudio = ref(false)
const uploadingImage = ref(false)
const audioFileName = ref('')
const imageFileName = ref('')

const form = reactive({
  title: '',
  artistId: undefined as number | undefined,
  albumId: 0,
  genre: '',
  durationSeconds: 15,
  audioUrl: '',
  coverUrl: ''
})

const filteredTracks = computed(() => {
  const value = filter.value.trim().toLowerCase()
  if (!value) return tracks.value
  return tracks.value.filter((track) =>
    [track.title, track.artistName, track.albumTitle, track.genre]
      .filter(Boolean)
      .some((text) => String(text).toLowerCase().includes(value))
  )
})

async function load() {
  loading.value = true
  try {
    const [statResponse, trackResponse, userResponse, artistResponse, albumResponse] =
      await Promise.all([
        adminApi.stats(),
        trackApi.list({ size: 100 }),
        adminApi.users({ size: 100 }),
        artistApi.list({ size: 100 }),
        albumApi.list({ size: 100 })
      ])
    stats.value = statResponse.data
    tracks.value = trackResponse.data.items
    users.value = userResponse.data.items
    artists.value = artistResponse.data.items
    albums.value = albumResponse.data.items
  } catch (error) {
    toast((error as Error).message, 'error')
  } finally {
    loading.value = false
  }
}

function resetForm() {
  form.title = ''
  form.artistId = undefined
  form.albumId = 0
  form.genre = ''
  form.durationSeconds = 15
  form.audioUrl = ''
  form.coverUrl = ''
  audioFileName.value = ''
  imageFileName.value = ''
}

function openCreate() {
  editingId.value = null
  resetForm()
  modalOpen.value = true
}

function editTrack(track: Track) {
  editingId.value = track.id
  form.title = track.title
  form.artistId = track.artistId
  form.albumId = track.albumId || 0
  form.genre = track.genre || ''
  form.durationSeconds = track.durationSeconds
  form.audioUrl = track.audioUrl
  form.coverUrl = track.coverUrl || ''
  audioFileName.value = ''
  imageFileName.value = ''
  modalOpen.value = true
}

async function saveTrack() {
  if (!form.artistId) {
    toast('请选择歌手', 'error')
    return
  }
  const payload: TrackPayload = {
    albumId: form.albumId || null,
    artistId: form.artistId,
    title: form.title.trim(),
    genre: form.genre.trim() || undefined,
    durationSeconds: form.durationSeconds,
    audioUrl: form.audioUrl.trim(),
    coverUrl: form.coverUrl.trim() || undefined
  }
  saving.value = true
  try {
    if (editingId.value) {
      await adminApi.updateTrack(editingId.value, payload)
      toast('歌曲已更新')
    } else {
      await adminApi.createTrack(payload)
      toast('歌曲已创建')
    }
    modalOpen.value = false
    await load()
  } catch (error) {
    toast((error as Error).message, 'error')
  } finally {
    saving.value = false
  }
}

async function deleteTrack(track: Track) {
  const confirmed = await confirmAction({
    title: '删除歌曲',
    message: `确定删除《${track.title}》吗？相关收藏与歌单引用会一并清理。`,
    confirmText: '删除',
    danger: true
  })
  if (!confirmed) return
  try {
    await adminApi.deleteTrack(track.id)
    toast('歌曲已删除')
    await load()
  } catch (error) {
    toast((error as Error).message, 'error')
  }
}

async function onAudioFile(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return
  uploadingAudio.value = true
  try {
    const response = await adminApi.uploadAudio(file)
    form.audioUrl = response.data.url
    audioFileName.value = `${file.name} · ${(response.data.size / 1024 / 1024).toFixed(1)} MB`
    const audio = new Audio(response.data.url)
    audio.onloadedmetadata = () => {
      if (Number.isFinite(audio.duration)) {
        form.durationSeconds = Math.max(1, Math.round(audio.duration))
      }
    }
    toast('音频上传成功')
  } catch (error) {
    toast((error as Error).message, 'error')
  } finally {
    uploadingAudio.value = false
    input.value = ''
  }
}

async function onImageFile(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return
  uploadingImage.value = true
  try {
    const response = await adminApi.uploadImage(file)
    form.coverUrl = response.data.url
    imageFileName.value = file.name
    toast('封面上传成功')
  } catch (error) {
    toast((error as Error).message, 'error')
  } finally {
    uploadingImage.value = false
    input.value = ''
  }
}

async function toggleUser(user: AdminUser) {
  const next = user.status === 0 ? 1 : 0
  const confirmed = await confirmAction({
    title: next === 0 ? '启用账号' : '禁用账号',
    message:
      next === 0
        ? `重新启用 ${user.username} 的账号？`
        : `禁用 ${user.username} 后，该账号将无法登录。`,
    confirmText: next === 0 ? '启用' : '禁用',
    danger: next !== 0
  })
  if (!confirmed) return
  try {
    await adminApi.updateUserStatus(user.id, next)
    user.status = next
    toast(next === 0 ? '已启用' : '已禁用')
  } catch (error) {
    toast((error as Error).message, 'error')
  }
}

onMounted(load)
</script>

<style scoped>
.admin-toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.admin-filter {
  display: flex;
  align-items: center;
  gap: 10px;
  width: min(360px, 100%);
  padding: 0 14px;
  border: 1px solid var(--line);
  border-radius: var(--radius);
  transition: border-color 0.2s ease;
}

.admin-filter:focus-within {
  border-color: var(--gold);
}

.admin-filter svg {
  flex: none;
  color: var(--faint);
}

.admin-filter input {
  width: 100%;
  height: 42px;
  background: transparent;
  border: 0;
  outline: none;
}

.admin-count {
  font-size: 11px;
  letter-spacing: 0.12em;
}

.track-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.track-cell .cover {
  flex: none;
  width: 34px;
  height: 34px;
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
