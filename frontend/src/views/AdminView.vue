<template>
  <div>
    <h1 class="page-title">管理后台</h1>
    <p class="page-subtitle">曲库、用户与资源上传。</p>

    <div v-if="stats" class="stat-grid">
      <div class="stat-card"><strong>{{ stats.tracks }}</strong><span>歌曲</span></div>
      <div class="stat-card"><strong>{{ stats.artists }}</strong><span>歌手</span></div>
      <div class="stat-card"><strong>{{ stats.albums }}</strong><span>专辑</span></div>
      <div class="stat-card"><strong>{{ stats.playlists }}</strong><span>歌单</span></div>
      <div class="stat-card"><strong>{{ stats.users }}</strong><span>用户</span></div>
    </div>

    <section class="section">
      <div class="section-head"><h2>曲库管理</h2></div>

      <form class="inline-form" @submit.prevent="saveTrack">
        <div class="field">
          <label>歌名</label>
          <input v-model="form.title" required maxlength="200" />
        </div>
        <div class="field">
          <label>歌手</label>
          <select v-model.number="form.artistId" required>
            <option :value="undefined" disabled>选择歌手</option>
            <option v-for="artist in artists" :key="artist.id" :value="artist.id">
              {{ artist.name }}
            </option>
          </select>
        </div>
        <div class="field">
          <label>专辑（可选）</label>
          <select v-model.number="form.albumId">
            <option :value="0">单曲</option>
            <option v-for="album in albums" :key="album.id" :value="album.id">
              {{ album.title }}
            </option>
          </select>
        </div>
        <div class="field">
          <label>风格</label>
          <input v-model="form.genre" maxlength="50" />
        </div>
        <div class="field">
          <label>时长（秒）</label>
          <input v-model.number="form.durationSeconds" type="number" min="1" required />
        </div>
        <div class="field">
          <label>音频文件</label>
          <input type="file" accept="audio/*" @change="uploadAudio" />
        </div>
        <div class="field">
          <label>封面文件</label>
          <input type="file" accept="image/*" @change="uploadImage" />
        </div>
        <div class="field">
          <label>音频 URL</label>
          <input v-model="form.audioUrl" required />
        </div>
        <div class="field">
          <label>封面 URL</label>
          <input v-model="form.coverUrl" />
        </div>
        <div class="form-actions">
          <button class="btn primary" type="submit">{{ form.id ? '保存修改' : '新增歌曲' }}</button>
          <button class="btn" type="button" @click="resetForm">重置</button>
        </div>
      </form>

      <table class="admin-table">
        <thead>
          <tr><th>ID</th><th>歌名</th><th>歌手</th><th>风格</th><th>播放</th><th></th></tr>
        </thead>
        <tbody>
          <tr v-for="track in tracks" :key="track.id">
            <td>{{ track.id }}</td>
            <td>{{ track.title }}</td>
            <td>{{ track.artistName }}</td>
            <td>{{ track.genre }}</td>
            <td>{{ track.playCount }}</td>
            <td>
              <button class="btn ghost" @click="editTrack(track)">编辑</button>
              <button class="btn ghost danger" @click="deleteTrack(track)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </section>

    <section class="section">
      <div class="section-head"><h2>用户管理</h2></div>
      <table class="admin-table">
        <thead>
          <tr><th>ID</th><th>用户名</th><th>邮箱</th><th>角色</th><th>状态</th><th></th></tr>
        </thead>
        <tbody>
          <tr v-for="user in users" :key="user.id">
            <td>{{ user.id }}</td>
            <td>{{ user.username }}</td>
            <td>{{ user.email }}</td>
            <td>{{ user.role }}</td>
            <td>{{ user.status === 0 ? '启用' : '禁用' }}</td>
            <td>
              <button class="btn ghost" @click="toggleUser(user)">
                {{ user.status === 0 ? '禁用' : '启用' }}
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminApi, albumApi, artistApi, trackApi } from '../api'
import type { AdminStats, AdminUser, Album, Artist, Track } from '../api/types'

const stats = ref<AdminStats | null>(null)
const tracks = ref<Track[]>([])
const users = ref<AdminUser[]>([])
const artists = ref<Artist[]>([])
const albums = ref<Album[]>([])

const form = reactive({
  id: null as number | null,
  title: '',
  artistId: undefined as number | undefined,
  albumId: 0,
  genre: '',
  durationSeconds: 15,
  audioUrl: '',
  coverUrl: ''
})

async function load() {
  const [statResponse, trackResponse, userResponse, artistResponse, albumResponse] = await Promise.all([
    adminApi.stats(),
    // 后台需要全量列表，复用公开分页接口即可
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
}

function resetForm() {
  form.id = null
  form.title = ''
  form.artistId = undefined
  form.albumId = 0
  form.genre = ''
  form.durationSeconds = 15
  form.audioUrl = ''
  form.coverUrl = ''
}

function editTrack(track: Track) {
  form.id = track.id
  form.title = track.title
  form.artistId = track.artistId
  form.albumId = track.albumId || 0
  form.genre = track.genre || ''
  form.durationSeconds = track.durationSeconds
  form.audioUrl = track.audioUrl
  form.coverUrl = track.coverUrl || ''
}

async function saveTrack() {
  if (!form.artistId) {
    ElMessage.error('请选择歌手')
    return
  }
  const payload = {
    albumId: form.albumId || null,
    artistId: form.artistId,
    title: form.title,
    genre: form.genre,
    durationSeconds: form.durationSeconds,
    audioUrl: form.audioUrl,
    coverUrl: form.coverUrl
  }
  try {
    if (form.id) {
      await adminApi.updateTrack(form.id, payload)
      ElMessage.success('歌曲已更新')
    } else {
      await adminApi.createTrack(payload)
      ElMessage.success('歌曲已创建')
    }
    resetForm()
    await load()
  } catch (error) {
    ElMessage.error((error as Error).message)
  }
}

async function deleteTrack(track: Track) {
  try {
    await ElMessageBox.confirm(`确定删除《${track.title}》吗？`, '删除歌曲', { type: 'warning' })
  } catch {
    return
  }
  await adminApi.deleteTrack(track.id)
  ElMessage.success('已删除')
  await load()
}

async function uploadAudio(event: Event) {
  const file = (event.target as HTMLInputElement).files?.[0]
  if (!file) return
  try {
    const response = await adminApi.uploadAudio(file)
    form.audioUrl = response.data.url
    const audio = new Audio(form.audioUrl)
    audio.onloadedmetadata = () => {
      if (Number.isFinite(audio.duration)) {
        form.durationSeconds = Math.max(1, Math.round(audio.duration))
      }
    }
    ElMessage.success('音频上传成功')
  } catch (error) {
    ElMessage.error((error as Error).message)
  }
}

async function uploadImage(event: Event) {
  const file = (event.target as HTMLInputElement).files?.[0]
  if (!file) return
  try {
    const response = await adminApi.uploadImage(file)
    form.coverUrl = response.data.url
    ElMessage.success('封面上传成功')
  } catch (error) {
    ElMessage.error((error as Error).message)
  }
}

async function toggleUser(user: AdminUser) {
  const next = user.status === 0 ? 1 : 0
  await adminApi.updateUserStatus(user.id, next)
  user.status = next
  ElMessage.success(next === 0 ? '已启用' : '已禁用')
}

onMounted(load)
</script>
