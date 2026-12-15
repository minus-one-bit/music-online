<template>
  <aside class="assistant-drawer" :class="{ open }" aria-label="AI 音乐助手">
    <div class="assistant-head">
      <div>
        <h3>音乐助手</h3>
      </div>
      <button class="icon-btn" type="button" aria-label="关闭助手" @click="$emit('close')">
        <X :size="19" :stroke-width="1.5" />
      </button>
    </div>

    <div ref="scrollRef" class="assistant-messages">
      <div v-if="messages.length === 0" class="assistant-welcome">
        <div class="assistant-orb">
          <Sparkles :size="26" :stroke-width="1.3" />
        </div>
        <p>问我曲库、风格、歌单，或者让我推荐几首歌。</p>
        <div class="assistant-prompts">
          <button
            v-for="prompt in prompts"
            :key="prompt"
            type="button"
            :disabled="!canChat"
            @click="send(prompt)"
          >
            {{ prompt }}
          </button>
        </div>
      </div>

      <div
        v-for="(message, index) in messages"
        :key="index"
        class="assistant-msg"
        :class="message.role"
      >
        <div class="assistant-bubble">{{ message.text }}</div>
      </div>

      <div v-if="sending" class="assistant-msg assistant">
        <div class="assistant-bubble typing" aria-label="助手正在输入">
          <i></i><i></i><i></i>
        </div>
      </div>
    </div>

    <div class="assistant-foot">
      <div v-if="!auth.isLoggedIn" class="assistant-note">
        <span>登录后即可和音乐助手对话。</span>
        <router-link class="btn small" :to="{ name: 'login', query: { redirect: route.fullPath } }">
          去登录
        </router-link>
      </div>

      <div v-else-if="status && !status.configured" class="assistant-note">
        <span>后端未配置 DASHSCOPE_API_KEY，配置后即可对话。</span>
      </div>

      <form v-else class="assistant-form" @submit.prevent="send(input)">
        <input
          v-model="input"
          maxlength="500"
          placeholder="问问曲库、风格或歌单…"
          aria-label="向音乐助手提问"
          :disabled="sending"
        />
        <button class="btn small gold" type="submit" :disabled="sending || !input.trim()">
          <Send :size="14" :stroke-width="1.7" />
        </button>
      </form>
    </div>
  </aside>
</template>

<script setup lang="ts">
import { computed, nextTick, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Send, Sparkles, X } from 'lucide-vue-next'
import { assistantApi } from '../api'
import type { AssistantStatus } from '../api/types'
import { useAuthStore } from '../stores/auth'

interface ChatMessage {
  role: 'user' | 'assistant'
  text: string
}

const props = defineProps<{ open: boolean }>()
defineEmits<{ close: [] }>()

const auth = useAuthStore()
const route = useRoute()
const scrollRef = ref<HTMLElement>()

const status = ref<AssistantStatus | null>(null)
const sentStatusRequest = ref(false)
const messages = ref<ChatMessage[]>([])
const input = ref('')
const sending = ref(false)

const prompts = [
  '推荐几首适合夜晚的歌',
  '这个平台有哪些曲风？',
  '怎么创建自己的歌单？'
]

const canChat = computed(
  () => auth.isLoggedIn && (!status.value || status.value.configured)
)

async function loadStatus() {
  if (sentStatusRequest.value) return
  sentStatusRequest.value = true
  try {
    const response = await assistantApi.status()
    status.value = response.data
  } catch {
    status.value = { configured: false, provider: 'dashscope' }
  }
}

async function scrollToBottom() {
  await nextTick()
  const element = scrollRef.value
  if (element) {
    element.scrollTo({ top: element.scrollHeight, behavior: 'smooth' })
  }
}

async function send(text: string) {
  const message = text.trim()
  if (!message || sending.value || !auth.isLoggedIn) return
  messages.value.push({ role: 'user', text: message })
  input.value = ''
  sending.value = true
  await scrollToBottom()

  try {
    const response = await assistantApi.chat(message)
    status.value = {
      configured: response.data.configured,
      provider: status.value?.provider || 'dashscope'
    }
    messages.value.push({ role: 'assistant', text: response.data.answer })
  } catch (error) {
    messages.value.push({
      role: 'assistant',
      text: `请求失败：${(error as Error).message}`
    })
  } finally {
    sending.value = false
    await scrollToBottom()
  }
}

watch(
  () => props.open,
  (open) => {
    if (open) {
      loadStatus()
      scrollToBottom()
    }
  }
)
</script>

