<template>
  <div class="section-head">
    <div class="section-head-copy">
      <span v-if="eyebrow" class="eyebrow plain">{{ eyebrow }}</span>
      <h2>
        <span v-if="index" class="index">{{ index }}</span>
        {{ title }}
      </h2>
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
