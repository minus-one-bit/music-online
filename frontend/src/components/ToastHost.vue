<template>
  <div class="toast-host" aria-live="polite">
    <TransitionGroup name="toast">
      <div
        v-for="item in store.items"
        :key="item.id"
        class="toast"
        :class="item.type"
        role="status"
        @click="store.dismiss(item.id)"
      >
        <CheckCircle2 v-if="item.type === 'success'" :size="17" :stroke-width="1.6" />
        <AlertCircle v-else-if="item.type === 'error'" :size="17" :stroke-width="1.6" />
        <Info v-else :size="17" :stroke-width="1.6" />
        <span>{{ item.message }}</span>
      </div>
    </TransitionGroup>
  </div>
</template>

<script setup lang="ts">
import { AlertCircle, CheckCircle2, Info } from 'lucide-vue-next'
import { useToastStore } from '../stores/toast'

const store = useToastStore()
</script>

<style scoped>
.toast-enter-active,
.toast-leave-active {
  transition: opacity 0.25s ease, transform 0.25s ease;
}

.toast-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.toast-leave-to {
  opacity: 0;
  transform: translateY(6px);
}

.toast-move {
  transition: transform 0.25s ease;
}
</style>
