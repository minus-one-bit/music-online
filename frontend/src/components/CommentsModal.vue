<template>
  <Modal v-model:open="openModel" title="评论" eyebrow="Track comments">
    <div v-if="track" class="comment-track">
      <CoverImage :src="track.coverUrl" :alt="track.title" />
      <div>
        <strong>{{ track.title }}</strong>
        <span>{{ track.artistName || '未知歌手' }} · {{ formatDuration(track.durationSeconds) }}</span>
      </div>
    </div>

    <div class="comment-list">
      <template v-if="loading">
        <div v-for="n in 3" :key="n" class="comment-skeleton">
          <SkeletonBlock width="32px" height="32px" radius="50%" />
          <div>
            <SkeletonBlock width="120px" height="11px" />
            <SkeletonBlock width="80%" height="13px" />
          </div>
        </div>
      </template>

      <div v-else-if="error" class="comment-error">
        <p>{{ error }}</p>
        <button class="btn small ghost" type="button" @click="load">重试</button>
      </div>

      <template v-else>
        <div v-for="item in comments" :key="item.id" class="comment-item">
          <div class="avatar comment-avatar">
            <img v-if="item.avatarUrl" :src="item.avatarUrl" :alt="item.userName" loading="lazy" />
            <template v-else>{{ initials(item.userName) }}</template>
          </div>
          <div class="comment-body">
            <div class="comment-meta">
              <strong>{{ item.userName }}</strong>
              <span>{{ formatDateTime(item.createdAt) }}</span>
              <button
                v-if="item.mine || auth.isAdmin"
                class="icon-btn comment-delete"
                type="button"
                aria-label="删除评论"
                @click="remove(item)"
              >
                <Trash2 :size="13" :stroke-width="1.6" />
              </button>
            </div>
            <p>{{ item.content }}</p>
          </div>
        </div>

        <EmptyState
          v-if="comments.length === 0"
          title="还没有评论"
          description="说说你听完这首歌的感受。"
        >
          <template #icon>
            <MessageCircle :size="22" :stroke-width="1.4" />
          </template>
        </EmptyState>
      </template>
    </div>

    <form v-if="auth.isLoggedIn" class="comment-form" @submit.prevent="submit">
      <div class="avatar comment-avatar">
        <img v-if="auth.user?.avatarUrl" :src="auth.user.avatarUrl" :alt="auth.user.displayName || '我'" />
        <template v-else>{{ initials(auth.user?.displayName || auth.user?.username || '我') }}</template>
      </div>
      <div class="comment-input-wrap">
        <textarea
          v-model="content"
          maxlength="500"
          rows="2"
          placeholder="写下你的评论…"
          aria-label="评论内容"
        />
        <div class="comment-form-foot">
          <span class="faint">{{ content.length }}/500</span>
          <button class="btn small gold" type="submit" :disabled="submitting || !content.trim()">
            <Send :size="14" :stroke-width="1.7" />
            {{ submitting ? '发布中…' : '发布' }}
          </button>
        </div>
      </div>
    </form>

    <div v-else class="comment-login">
      <p>登录后参与讨论。</p>
      <router-link class="btn small" :to="{ name: 'login', query: { redirect: route.fullPath } }">
        去登录
      </router-link>
    </div>
  </Modal>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { MessageCircle, Send, Trash2 } from 'lucide-vue-next'
import { commentApi } from '../api'
import type { Comment, Track } from '../api/types'
import { useAuthStore } from '../stores/auth'
import { confirmAction } from '../stores/confirm'
import { toast } from '../stores/toast'
import { formatDateTime, formatDuration, initials } from '../utils/format'
import CoverImage from './CoverImage.vue'
import EmptyState from './EmptyState.vue'
import Modal from './Modal.vue'
import SkeletonBlock from './SkeletonBlock.vue'

const props = defineProps<{
  open: boolean
  track: Track | null
}>()

const emit = defineEmits<{ 'update:open': [value: boolean] }>()

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()

const comments = ref<Comment[]>([])
const loading = ref(false)
const error = ref('')
const content = ref('')
const submitting = ref(false)

const openModel = computed({
  get: () => props.open,
  set: (value: boolean) => emit('update:open', value)
})

async function load() {
  if (!props.track) return
  loading.value = true
  error.value = ''
  try {
    const response = await commentApi.list(props.track.id)
    comments.value = response.data
  } catch (err) {
    error.value = (err as Error).message
  } finally {
    loading.value = false
  }
}

async function submit() {
  if (!props.track) return
  const text = content.value.trim()
  if (!text) return
  if (!auth.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
  submitting.value = true
  try {
    const response = await commentApi.create(props.track.id, text)
    comments.value = [response.data, ...comments.value]
    content.value = ''
    toast('评论已发布')
  } catch (err) {
    toast((err as Error).message, 'error')
  } finally {
    submitting.value = false
  }
}

async function remove(item: Comment) {
  const confirmed = await confirmAction({
    title: '删除评论',
    message: '确定删除这条评论吗？',
    confirmText: '删除',
    danger: true
  })
  if (!confirmed) return
  try {
    await commentApi.remove(item.id)
    comments.value = comments.value.filter((comment) => comment.id !== item.id)
    toast('评论已删除')
  } catch (err) {
    toast((err as Error).message, 'error')
  }
}

watch(
  () => props.open,
  (open) => {
    if (open) load()
  }
)

watch(
  () => props.track?.id,
  () => {
    if (props.open) load()
  }
)
</script>

<style scoped>
.comment-track {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 18px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--line);
}

.comment-track .cover {
  flex: none;
  width: 46px;
  height: 46px;
}

.comment-track strong {
  display: block;
  overflow: hidden;
  font-size: 14px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.comment-track span {
  display: block;
  color: var(--muted);
  font-size: 11.5px;
}

.comment-list {
  max-height: 42vh;
  overflow-y: auto;
  padding-right: 4px;
}

.comment-skeleton {
  display: flex;
  gap: 10px;
  padding: 10px 0;
}

.comment-skeleton > div {
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex: 1;
}

.comment-item {
  display: flex;
  gap: 10px;
  padding: 12px 0;
}

.comment-item + .comment-item {
  border-top: 1px solid rgba(200, 166, 107, 0.09);
}

.comment-avatar {
  width: 32px;
  height: 32px;
  font-size: 12px;
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-meta {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.comment-meta strong {
  font-size: 12.5px;
  font-weight: 600;
}

.comment-meta span {
  color: var(--faint);
  font-size: 10.5px;
}

.comment-meta .comment-delete {
  width: 24px;
  height: 24px;
  margin-left: auto;
}

.comment-body p {
  margin: 4px 0 0;
  color: var(--ink-2);
  font-size: 13px;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
}

.comment-error {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 10px;
  padding: 14px 0;
  color: var(--danger);
  font-size: 12.5px;
}

.comment-error p {
  margin: 0;
}

.comment-form {
  display: flex;
  gap: 10px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--line);
}

.comment-input-wrap {
  flex: 1;
  min-width: 0;
}

.comment-input-wrap textarea {
  width: 100%;
  min-height: 64px;
  padding: 10px 12px;
  color: var(--ink);
  background: rgba(255, 255, 255, 0.015);
  border: 1px solid var(--line);
  border-radius: var(--radius);
  outline: none;
  resize: vertical;
}

.comment-input-wrap textarea:focus {
  border-color: var(--gold);
}

.comment-form-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 8px;
  font-size: 10.5px;
}

.comment-login {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  margin-top: 16px;
  padding-top: 16px;
  color: var(--muted);
  font-size: 12.5px;
  border-top: 1px solid var(--line);
}

.comment-login p {
  margin: 0;
}
</style>
