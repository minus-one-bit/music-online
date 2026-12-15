<template>
  <div class="cover">
    <img v-if="src && !failed" :src="src" :alt="alt" loading="lazy" @error="failed = true" />
    <div v-else class="cover-fallback" :style="fallbackStyle">{{ monogram }}</div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { initials } from '../utils/format'

const props = withDefaults(defineProps<{ src?: string; alt?: string }>(), {
  src: '',
  alt: 'Music Online'
})

const failed = ref(false)

const monogram = computed(() => initials(props.alt))

const tones: Array<[string, string]> = [
  ['#fb923c', '#ea580c'],
  ['#f472b6', '#db2777'],
  ['#60a5fa', '#2563eb'],
  ['#34d399', '#059669'],
  ['#a78bfa', '#7c3aed'],
  ['#fbbf24', '#d97706']
]

function hash(text: string): number {
  let result = 0
  for (let i = 0; i < text.length; i += 1) {
    result = (result * 31 + text.charCodeAt(i)) >>> 0
  }
  return result
}

const fallbackStyle = computed(() => {
  const [light, dark] = tones[hash(props.alt) % tones.length]
  return {
    background: `linear-gradient(135deg, ${light}, ${dark})`
  }
})

watch(
  () => props.src,
  () => {
    failed.value = false
  }
)
</script>
