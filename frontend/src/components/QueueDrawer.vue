<template>
  <aside class="queue-drawer" :class="{ open }" aria-label="播放队列">
    <div class="queue-head">
      <div>
        <p class="eyebrow plain">Up next</p>
        <h3>播放队列</h3>
      </div>
      <button class="icon-btn" type="button" aria-label="关闭队列" @click="$emit('close')">
        <X :size="19" :stroke-width="1.5" />
      </button>
    </div>

    <div v-if="player.queue.length > 0" class="queue-list">
      <div
        v-for="(track, index) in player.queue"
        :key="`${track.id}-${index}`"
        class="queue-row"
        :class="{ current: index === player.index }"
        @click="player.jumpTo(index)"
      >
        <CoverImage :src="track.coverUrl" :alt="track.title" />
        <div class="queue-row-text">
          <strong>{{ track.title }}</strong>
          <span>{{ track.artistName || '未知歌手' }}</span>
        </div>
        <button
          class="icon-btn"
          type="button"
          aria-label="从队列移除"
          @click.stop="player.removeFromQueue(index)"
        >
          <X :size="14" :stroke-width="1.6" />
        </button>
      </div>
    </div>

    <div v-else class="queue-empty">播放队列是空的。去挑一首歌吧。</div>

    <div v-if="player.queue.length > 0" class="queue-foot">
      <p class="queue-count">
        共 {{ player.queue.length }} 首
        <span v-if="player.shuffle">· 随机播放已开启</span>
      </p>
      <button class="btn small ghost" type="button" @click="player.toggleShuffle()">
        <Shuffle :size="14" :stroke-width="1.6" />
        {{ player.shuffle ? '关闭随机' : '随机播放' }}
      </button>
    </div>
  </aside>
</template>

<script setup lang="ts">
import { Shuffle, X } from 'lucide-vue-next'
import { usePlayerStore } from '../stores/player'
import CoverImage from './CoverImage.vue'

defineProps<{ open: boolean }>()
defineEmits<{ close: [] }>()

const player = usePlayerStore()
</script>

<style scoped>
.queue-count {
  margin: 0 0 10px;
  color: var(--faint);
  font-size: 10.5px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}
</style>
