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
  ['#3b2c18', '#0d0a07'],
  ['#2c2417', '#0b0907'],
  ['#43301a', '#100c08'],
  ['#26221a', '#0a0908'],
  ['#4a341c', '#120d08']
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
    background: `radial-gradient(circle at 28% 18%, ${light}, ${dark} 68%)`
  }
})

watch(
  () => props.src,
  () => {
    failed.value = false
  }
)
</script>

<style scoped>
.cover {
  border: 1px solid rgba(200, 166, 107, 0.12);
}
</style>
