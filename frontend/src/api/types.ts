export interface ApiResponse<T> {
  code: number
  message: string
  data: T
  timestamp: string
}

export interface PageResponse<T> {
  items: T[]
  total: number
  page: number
  size: number
}

export interface Track {
  id: number
  title: string
  genre?: string
  durationSeconds: number
  audioUrl: string
  coverUrl?: string
  playCount?: number
  artistId?: number
  artistName?: string
  albumId?: number
  albumTitle?: string
}

export interface Artist {
  id: number
  name: string
  bio?: string
  avatarPath?: string
  createdAt?: string
}

export interface Album {
  id: number
  artistId: number
  title: string
  coverPath?: string
  releaseDate?: string
  description?: string
  createdAt?: string
}

export interface ArtistDetail {
  artist: Artist
  albums: Album[]
  tracks: Track[]
}

export interface AlbumDetail {
  album: Album
  artistName?: string
  tracks: Track[]
}

export interface Playlist {
  id: number
  name: string
  description?: string
  coverUrl?: string
  visibility: 'PUBLIC' | 'PRIVATE'
  ownerId: number
  ownerName: string
  trackCount: number
  createdAt: string
}

export interface PlaylistDetail {
  playlist: Playlist
  tracks: Track[]
}

export interface UserProfile {
  id: number
  username: string
  email: string
  displayName?: string
  avatarUrl?: string
  bio?: string
  role: 'USER' | 'ADMIN'
}

export interface AuthResponse {
  accessToken: string
  tokenType: string
  expiresInSeconds: number
  user: UserProfile
}

export interface AdminStats {
  users: number
  artists: number
  albums: number
  tracks: number
  playlists: number
}

export interface AdminUser {
  id: number
  username: string
  email: string
  displayName?: string
  role: string
  status: number
  createdAt: string
}

export interface UploadResult {
  url: string
  originalName: string
  size: number
}

export interface TrackPayload {
  albumId?: number | null
  artistId: number
  title: string
  genre?: string
  durationSeconds: number
  audioUrl: string
  coverUrl?: string
}
