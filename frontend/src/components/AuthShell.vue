<template>
  <div class="auth-shell">
    <aside class="auth-poster">
      <router-link to="/" class="brand" style="padding: 0">
        <svg class="brand-mark" viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path
            d="M5 10v4M9.5 6v12M14 8.5v7M18.5 11v2"
            stroke="currentColor"
            stroke-width="2.2"
            stroke-linecap="round"
          />
        </svg>
        <span class="brand-text">
          <span class="brand-name">Music Online</span>
          <span class="brand-sub">在线音乐平台</span>
        </span>
      </router-link>

      <p class="auth-poster-quote">{{ quote }}</p>

      <div class="auth-poster-foot">
        <span>Spring Boot · Vue 3</span>
        <span>{{ foot }}</span>
      </div>
    </aside>

    <div class="auth-panel">
      <div class="auth-panel-inner">
        <router-link to="/" class="auth-back">
          <ArrowLeft :size="14" :stroke-width="1.6" />
          返回首页
        </router-link>
        <slot />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ArrowLeft } from 'lucide-vue-next'

withDefaults(
  defineProps<{
    quote?: string
    foot?: string
  }>(),
  {
    quote: '听喜欢的歌，\n收藏此刻的心情。',
    foot: '在线音乐平台'
  }
)
</script>
