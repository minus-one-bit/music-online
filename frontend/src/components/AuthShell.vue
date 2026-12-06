<template>
  <div class="auth-shell">
    <aside class="auth-poster">
      <router-link to="/" class="brand" style="padding: 0">
        <svg class="brand-mark" viewBox="0 0 40 40" fill="none" aria-hidden="true">
          <circle cx="20" cy="20" r="18.5" stroke="currentColor" stroke-opacity="0.4" />
          <circle cx="20" cy="20" r="13" stroke="currentColor" stroke-opacity="0.65" />
          <circle cx="20" cy="20" r="7.5" stroke="currentColor" />
          <circle cx="20" cy="20" r="2" fill="currentColor" />
          <path d="M20 1.5v5M20 33.5v5" stroke="currentColor" stroke-opacity="0.45" />
        </svg>
        <span class="brand-text">
          <span class="brand-name">MUSIC ONLINE</span>
          <span class="brand-sub">EST. 2026 · NOCTURNE</span>
        </span>
      </router-link>

      <p class="auth-poster-quote display">{{ quote }}</p>

      <div class="auth-poster-foot">
        <span>Spring Boot · Vue 3</span>
        <span>{{ issue }}</span>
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
    issue?: string
  }>(),
  {
    quote: '把夜晚、通勤和周末，\n收进同一条音轨。',
    issue: 'No. 01 / Nocturne'
  }
)
</script>

<style scoped>
.auth-poster-quote {
  white-space: pre-line;
}
</style>
