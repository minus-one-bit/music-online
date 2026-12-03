import { defineStore } from 'pinia'
import type { Track } from '../api/types'

interface PlayerState {
  current: Track | null
  queue: Track[]
  index: number
  playing: boolean
  volume: number
  progress: number
  duration: number
}

export const usePlayerStore = defineStore('player', {
  state: (): PlayerState => ({
    current: null,
    queue: [],
    index: -1,
    playing: false,
    volume: 0.8,
    progress: 0,
    duration: 0
  }),
  actions: {
    playTrack(track: Track, queue?: Track[]) {
      if (queue && queue.length > 0) {
        this.queue = [...queue]
      } else if (!this.queue.some((item) => item.id === track.id)) {
        this.queue = [track]
      }
      this.index = this.queue.findIndex((item) => item.id === track.id)
      this.current = track
      this.playing = true
      this.progress = 0
    },
    toggle() {
      if (this.current) {
        this.playing = !this.playing
      }
    },
    next() {
      if (this.queue.length === 0) return
      this.index = (this.index + 1) % this.queue.length
      this.current = this.queue[this.index]
      this.playing = true
      this.progress = 0
    },
    previous() {
      if (this.queue.length === 0) return
      this.index = (this.index - 1 + this.queue.length) % this.queue.length
      this.current = this.queue[this.index]
      this.playing = true
      this.progress = 0
    },
    setPlaying(value: boolean) {
      this.playing = value
    },
    setProgress(value: number) {
      this.progress = value
    },
    setDuration(value: number) {
      this.duration = value
    },
    setVolume(value: number) {
      this.volume = value
    }
  }
})
