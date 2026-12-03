<template>
  <div class="cover">
    <img v-if="src && !failed" :src="src" :alt="alt" loading="lazy" @error="failed = true" />
    <div v-else class="cover-fallback">{{ initial }}</div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'

const props = defineProps<{ src?: string; alt?: string }>()
const failed = ref(false)
const initial = computed(() => (props.alt || '♪').trim().charAt(0).toUpperCase())

watch(
  () => props.src,
  () => {
    failed.value = false
  }
)
</script>
