import { defineStore } from 'pinia'
import type { Track } from '../api/types'

export type RepeatMode = 'off' | 'all' | 'one'

interface PlayerState {
  current: Track | null
  queue: Track[]
  index: number
  playing: boolean
  volume: number
  muted: boolean
  shuffle: boolean
  repeat: RepeatMode
  progress: number
  duration: number
  nonce: number
}

const VOLUME_KEY = 'mo_volume'

function storedVolume(): number {
  const raw = Number(localStorage.getItem(VOLUME_KEY))
  if (Number.isFinite(raw) && raw >= 0 && raw <= 1) {
    return raw
  }
  return 0.8
}

function clamp(value: number, min: number, max: number): number {
  return Math.min(Math.max(value, min), max)
}

export const usePlayerStore = defineStore('player', {
  state: (): PlayerState => ({
    current: null,
    queue: [],
    index: -1,
    playing: false,
    volume: storedVolume(),
    muted: false,
    shuffle: false,
    repeat: 'all',
    progress: 0,
    duration: 0,
    nonce: 0
  }),
  getters: {
    hasNext: (state) => state.queue.length > 1 || state.repeat !== 'off'
  },
  actions: {
    playTrack(track: Track, queue?: Track[]) {
      if (queue && queue.length > 0) {
        this.queue = [...queue]
      } else if (!this.queue.some((item) => item.id === track.id)) {
        this.queue = [track]
      }
      const found = this.queue.findIndex((item) => item.id === track.id)
      if (found < 0) {
        this.queue = [track]
        this.index = 0
      } else {
        this.index = found
      }
      this.current = track
      this.playing = true
      this.progress = 0
      this.duration = track.durationSeconds || 0
      this.nonce += 1
    },
    playShuffled(tracks: Track[]) {
      if (tracks.length === 0) return
      this.shuffle = true
      const start = Math.floor(Math.random() * tracks.length)
      this.playTrack(tracks[start], tracks)
    },
    toggle() {
      if (this.current) {
        this.playing = !this.playing
      }
    },
    setPlaying(value: boolean) {
      this.playing = value
    },
    next(auto = false) {
      if (this.queue.length === 0) return
      if (this.queue.length === 1) {
        if (auto && this.repeat === 'off') {
          this.playing = false
          this.progress = this.duration
          return
        }
        this.current = this.queue[0]
        this.index = 0
        this.playing = true
        this.progress = 0
        this.nonce += 1
        return
      }
      if (this.shuffle) {
        let next = this.index
        while (next === this.index) {
          next = Math.floor(Math.random() * this.queue.length)
        }
        this.index = next
      } else if (this.index < this.queue.length - 1) {
        this.index += 1
      } else if (auto && this.repeat === 'off') {
        this.playing = false
        this.progress = this.duration
        return
      } else {
        this.index = 0
      }
      this.current = this.queue[this.index]
      this.playing = true
      this.progress = 0
      this.duration = this.current.durationSeconds || 0
      this.nonce += 1
    },
    previous() {
      if (this.queue.length === 0) return
      if (this.queue.length === 1) {
        this.progress = 0
        return
      }
      if (this.shuffle) {
        let previous = this.index
        while (previous === this.index) {
          previous = Math.floor(Math.random() * this.queue.length)
        }
        this.index = previous
      } else {
        this.index = (this.index - 1 + this.queue.length) % this.queue.length
      }
      this.current = this.queue[this.index]
      this.playing = true
      this.progress = 0
      this.duration = this.current.durationSeconds || 0
      this.nonce += 1
    },
    jumpTo(index: number) {
      if (index < 0 || index >= this.queue.length) return
      this.index = index
      this.current = this.queue[index]
      this.playing = true
      this.progress = 0
      this.duration = this.current.durationSeconds || 0
      this.nonce += 1
    },
    enqueue(track: Track) {
      if (!this.current) {
        this.playTrack(track, [track])
        return true
      }
      if (this.queue.some((item) => item.id === track.id)) {
        return false
      }
      this.queue.push(track)
      return true
    },
    removeFromQueue(index: number) {
      if (index < 0 || index >= this.queue.length) return
      const removingCurrent = index === this.index
      this.queue.splice(index, 1)
      if (this.queue.length === 0) {
        this.current = null
        this.index = -1
        this.playing = false
        this.progress = 0
        this.duration = 0
        return
      }
      if (removingCurrent) {
        this.index = Math.min(this.index, this.queue.length - 1)
        this.current = this.queue[this.index]
        this.playing = true
        this.progress = 0
        this.nonce += 1
      } else if (index < this.index) {
        this.index -= 1
      }
    },
    setProgress(value: number) {
      this.progress = value
    },
    setDuration(value: number) {
      this.duration = value
    },
    setVolume(value: number) {
      this.volume = clamp(value, 0, 1)
      this.muted = this.volume === 0
      localStorage.setItem(VOLUME_KEY, String(this.volume))
    },
    toggleMute() {
      if (this.volume === 0) {
        this.setVolume(0.6)
        return
      }
      this.muted = !this.muted
    },
    toggleShuffle() {
      this.shuffle = !this.shuffle
    },
    cycleRepeat() {
      this.repeat = this.repeat === 'off' ? 'all' : this.repeat === 'all' ? 'one' : 'off'
    }
  }
})
