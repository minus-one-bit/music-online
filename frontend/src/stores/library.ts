import { defineStore } from 'pinia'
import { favoriteApi, historyApi, playlistApi } from '../api'
import type { Playlist, Track } from '../api/types'
import { useAuthStore } from './auth'

interface LibraryState {
  myPlaylists: Playlist[]
  favorites: Track[]
  favoritePlaylists: Playlist[]
  history: Track[]
  loaded: boolean
  loading: boolean
}

export const useLibraryStore = defineStore('library', {
  state: (): LibraryState => ({
    myPlaylists: [],
    favorites: [],
    favoritePlaylists: [],
    history: [],
    loaded: false,
    loading: false
  }),
  getters: {
    favoriteIds: (state) => new Set(state.favorites.map((track) => track.id)),
    favoritePlaylistIds: (state) => new Set(state.favoritePlaylists.map((playlist) => playlist.id)),
    isTrackFavorite() {
      return (id: number) => this.favoriteIds.has(id)
    },
    isPlaylistFavorite() {
      return (id: number) => this.favoritePlaylistIds.has(id)
    }
  },
  actions: {
    async refresh(force = false) {
      const auth = useAuthStore()
      if (!auth.isLoggedIn) {
        this.reset()
        return
      }
      if (this.loading || (this.loaded && !force)) {
        return
      }
      this.loading = true
      try {
        const [mine, favorites, favoritePlaylists, recent] = await Promise.all([
          playlistApi.list({ mine: true, size: 50 }),
          favoriteApi.tracks(),
          favoriteApi.playlists(),
          historyApi.recent(60)
        ])
        this.myPlaylists = mine.data.items
        this.favorites = favorites.data
        this.favoritePlaylists = favoritePlaylists.data
        this.history = recent.data
        this.loaded = true
      } finally {
        this.loading = false
      }
    },
    async ensurePlaylists() {
      const auth = useAuthStore()
      if (!auth.isLoggedIn) return
      if (this.myPlaylists.length > 0) return
      const response = await playlistApi.list({ mine: true, size: 50 })
      this.myPlaylists = response.data.items
    },
    async setTrackFavorite(track: Track, favorited: boolean) {
      if (favorited) {
        await favoriteApi.collect('TRACK', track.id)
        if (!this.favorites.some((item) => item.id === track.id)) {
          this.favorites = [track, ...this.favorites]
        }
      } else {
        await favoriteApi.cancel('TRACK', track.id)
        this.favorites = this.favorites.filter((item) => item.id !== track.id)
      }
    },
    async setPlaylistFavorite(playlist: Playlist, favorited: boolean) {
      if (favorited) {
        await favoriteApi.collect('PLAYLIST', playlist.id)
        if (!this.favoritePlaylists.some((item) => item.id === playlist.id)) {
          this.favoritePlaylists = [playlist, ...this.favoritePlaylists]
        }
      } else {
        await favoriteApi.cancel('PLAYLIST', playlist.id)
        this.favoritePlaylists = this.favoritePlaylists.filter((item) => item.id !== playlist.id)
      }
    },
    async addTrackToPlaylist(playlistId: number, track: Track) {
      await playlistApi.addTrack(playlistId, track.id)
      const playlist = this.myPlaylists.find((item) => item.id === playlistId)
      if (playlist) {
        playlist.trackCount += 1
      }
    },
    reset() {
      this.myPlaylists = []
      this.favorites = []
      this.favoritePlaylists = []
      this.history = []
      this.loaded = false
      this.loading = false
    }
  }
})
