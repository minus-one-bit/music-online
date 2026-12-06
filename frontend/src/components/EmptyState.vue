<template>
  <div class="empty-state">
    <div class="empty-icon">
      <slot name="icon">
        <Disc3 :size="22" :stroke-width="1.4" />
      </slot>
    </div>
    <h3>{{ title }}</h3>
    <p v-if="description">{{ description }}</p>
    <slot name="action" />
  </div>
</template>

<script setup lang="ts">
import { Disc3 } from 'lucide-vue-next'

defineProps<{
  title: string
  description?: string
}>()
</script>
