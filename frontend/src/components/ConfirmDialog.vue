<template>
  <Teleport to="body">
    <div
      v-if="store.open"
      class="modal-backdrop confirm-backdrop"
      @click.self="store.respond(false)"
      @keydown.esc="store.respond(false)"
    >
      <div class="modal confirm-modal" role="alertdialog" aria-modal="true" :aria-label="store.options.title">
        <h2>{{ store.options.title }}</h2>
        <p class="confirm-message">{{ store.options.message }}</p>
        <div class="modal-foot">
          <button class="btn ghost" type="button" @click="store.respond(false)">
            {{ store.options.cancelText }}
          </button>
          <button
            ref="confirmButton"
            class="btn"
            :class="store.options.danger ? 'danger-solid' : 'gold'"
            type="button"
            @click="store.respond(true)"
          >
            {{ store.options.confirmText }}
          </button>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<script setup lang="ts">
import { nextTick, ref, watch } from 'vue'
import { useConfirmStore } from '../stores/confirm'

const store = useConfirmStore()
const confirmButton = ref<HTMLButtonElement>()

function onKeydown(event: KeyboardEvent) {
  if (!store.open) return
  if (event.key === 'Escape') store.respond(false)
  if (event.key === 'Enter') store.respond(true)
}

watch(
  () => store.open,
  async (open) => {
    if (open) {
      window.addEventListener('keydown', onKeydown)
      await nextTick()
      confirmButton.value?.focus()
    } else {
      window.removeEventListener('keydown', onKeydown)
    }
  }
)
</script>
