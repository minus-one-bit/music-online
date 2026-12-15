<template>
  <div class="section-head">
    <div class="section-head-copy">
      <h2>{{ title }}</h2>
    </div>
    <router-link v-if="linkTo" :to="linkTo" class="section-link">
      {{ linkText }}
      <ArrowRight :size="14" :stroke-width="1.5" />
    </router-link>
  </div>
</template>

<script setup lang="ts">
import { ArrowRight } from 'lucide-vue-next'

defineProps<{
  title: string
  eyebrow?: string
  index?: string
  linkTo?: string
  linkText?: string
}>()
</script>
