<template>
  <aside class="assistant-drawer" :class="{ open }" aria-label="AI 音乐助手">
    <div class="assistant-head">
      <div>
        <p class="eyebrow plain">Spring AI · Qwen</p>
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
          发送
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

<style scoped>
.assistant-drawer {
  position: fixed;
  right: 0;
  bottom: var(--player-h);
  z-index: 34;
  display: flex;
  flex-direction: column;
  width: min(410px, 100vw);
  height: min(640px, calc(100vh - var(--player-h)));
  background: rgba(13, 11, 9, 0.985);
  border-left: 1px solid var(--line-strong);
  box-shadow: -30px 0 80px rgba(0, 0, 0, 0.45);
  transform: translateX(105%);
  transition: transform 0.32s cubic-bezier(0.2, 0.7, 0.2, 1);
}

.assistant-drawer.open {
  transform: translateX(0);
}

.assistant-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  padding: 18px 20px 14px;
  border-bottom: 1px solid var(--line);
}

.assistant-head h3 {
  margin: 6px 0 0;
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 500;
}

.assistant-messages {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 20px;
}

.assistant-welcome {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
  padding: 28px 8px;
  text-align: center;
}

.assistant-orb {
  display: grid;
  place-items: center;
  width: 58px;
  height: 58px;
  color: var(--gold-bright);
  border: 1px solid var(--line-strong);
  border-radius: 50%;
  background: radial-gradient(circle at 35% 25%, rgba(200, 166, 107, 0.25), transparent 65%);
  box-shadow: 0 0 40px rgba(200, 166, 107, 0.12);
}

.assistant-welcome p {
  max-width: 280px;
  margin: 0;
  color: var(--muted);
  font-size: 12.5px;
  line-height: 1.8;
}

.assistant-prompts {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
}

.assistant-prompts button {
  padding: 10px 12px;
  color: var(--ink-2);
  font-size: 12px;
  text-align: left;
  background: rgba(255, 255, 255, 0.015);
  border: 1px solid var(--line);
  border-radius: var(--radius);
  transition: 0.18s ease;
}

.assistant-prompts button:hover:not(:disabled) {
  color: var(--gold-bright);
  border-color: var(--gold);
  background: rgba(200, 166, 107, 0.05);
}

.assistant-prompts button:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.assistant-msg {
  display: flex;
  margin-bottom: 12px;
}

.assistant-msg.user {
  justify-content: flex-end;
}

.assistant-bubble {
  max-width: 86%;
  padding: 10px 13px;
  color: var(--ink-2);
  font-size: 13px;
  line-height: 1.75;
  white-space: pre-wrap;
  word-break: break-word;
  background: rgba(255, 255, 255, 0.025);
  border: 1px solid var(--line);
  border-radius: 10px 10px 10px 2px;
}

.assistant-msg.user .assistant-bubble {
  color: #191106;
  background: linear-gradient(135deg, var(--gold-bright), var(--gold));
  border-color: transparent;
  border-radius: 10px 10px 2px 10px;
}

.assistant-bubble.typing {
  display: inline-flex;
  gap: 4px;
  align-items: center;
  height: 36px;
}

.assistant-bubble.typing i {
  width: 4px;
  height: 4px;
  background: var(--gold);
  border-radius: 50%;
  animation: assistant-dot 1s ease-in-out infinite;
}

.assistant-bubble.typing i:nth-child(2) {
  animation-delay: 0.15s;
}

.assistant-bubble.typing i:nth-child(3) {
  animation-delay: 0.3s;
}

@keyframes assistant-dot {
  0%,
  100% {
    opacity: 0.3;
    transform: translateY(0);
  }
  50% {
    opacity: 1;
    transform: translateY(-2px);
  }
}

.assistant-foot {
  padding: 14px 16px 18px;
  border-top: 1px solid var(--line);
}

.assistant-note {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  color: var(--muted);
  font-size: 11.5px;
  line-height: 1.6;
}

.assistant-form {
  display: flex;
  align-items: center;
  gap: 8px;
}

.assistant-form input {
  flex: 1;
  min-width: 0;
  height: 40px;
  padding: 0 12px;
  color: var(--ink);
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid var(--line);
  border-radius: var(--radius);
  outline: none;
}

.assistant-form input:focus {
  border-color: var(--gold);
}

@media (max-width: 680px) {
  .assistant-drawer {
    width: 100vw;
    height: calc(100vh - var(--player-h));
  }
}
</style>
