import http from './http'
import type {
  AdminStats,
  AdminUser,
  Album,
  AlbumDetail,
  ApiResponse,
  Artist,
  ArtistDetail,
  AssistantResponse,
  AssistantStatus,
  AuthResponse,
  Comment,
  ExternalStatus,
  ExternalTrack,
  PageResponse,
  RecommendationResponse,
  Playlist,
  PlaylistDetail,
  Track,
  TrackPayload,
  UploadResult,
  UserProfile
} from './types'

export const authApi = {
  login: (email: string, password: string) =>
    http.post('/api/auth/login', { email, password }) as Promise<ApiResponse<AuthResponse>>,
  register: (payload: { username: string; email: string; password: string; displayName?: string }) =>
    http.post('/api/auth/register', payload) as Promise<ApiResponse<AuthResponse>>,
  me: () => http.get('/api/auth/me') as Promise<ApiResponse<UserProfile>>,
  logout: () => http.post('/api/auth/logout') as Promise<ApiResponse<null>>,
  updateProfile: (payload: { displayName?: string; avatarUrl?: string; bio?: string }) =>
    http.put('/api/users/me', payload) as Promise<ApiResponse<UserProfile>>,
  changePassword: (oldPassword: string, newPassword: string) =>
    http.put('/api/users/me/password', { oldPassword, newPassword }) as Promise<ApiResponse<null>>
}

export const trackApi = {
  list: (params: Record<string, unknown> = {}) =>
    http.get('/api/tracks', { params }) as Promise<ApiResponse<PageResponse<Track>>>,
  detail: (id: number) => http.get(`/api/tracks/${id}`) as Promise<ApiResponse<Track>>,
  play: (id: number) => http.post(`/api/tracks/${id}/play`) as Promise<ApiResponse<null>>,
  genres: () => http.get('/api/genres') as Promise<ApiResponse<string[]>>
}

export const artistApi = {
  list: (params: Record<string, unknown> = {}) =>
    http.get('/api/artists', { params }) as Promise<ApiResponse<PageResponse<Artist>>>,
  detail: (id: number) => http.get(`/api/artists/${id}`) as Promise<ApiResponse<ArtistDetail>>
}

export const albumApi = {
  list: (params: Record<string, unknown> = {}) =>
    http.get('/api/albums', { params }) as Promise<ApiResponse<PageResponse<Album>>>,
  detail: (id: number) => http.get(`/api/albums/${id}`) as Promise<ApiResponse<AlbumDetail>>
}

export const playlistApi = {
  list: (params: Record<string, unknown> = {}) =>
    http.get('/api/playlists', { params }) as Promise<ApiResponse<PageResponse<Playlist>>>,
  detail: (id: number) => http.get(`/api/playlists/${id}`) as Promise<ApiResponse<PlaylistDetail>>,
  create: (payload: { name: string; description?: string; coverUrl?: string; visibility?: string }) =>
    http.post('/api/playlists', payload) as Promise<ApiResponse<PlaylistDetail>>,
  update: (id: number, payload: { name: string; description?: string; coverUrl?: string; visibility?: string }) =>
    http.put(`/api/playlists/${id}`, payload) as Promise<ApiResponse<PlaylistDetail>>,
  remove: (id: number) => http.delete(`/api/playlists/${id}`) as Promise<ApiResponse<null>>,
  addTrack: (id: number, trackId: number) =>
    http.post(`/api/playlists/${id}/tracks`, { trackId }) as Promise<ApiResponse<null>>,
  removeTrack: (id: number, trackId: number) =>
    http.delete(`/api/playlists/${id}/tracks/${trackId}`) as Promise<ApiResponse<null>>
}

export const favoriteApi = {
  tracks: () => http.get('/api/favorites/tracks') as Promise<ApiResponse<Track[]>>,
  playlists: () => http.get('/api/favorites/playlists') as Promise<ApiResponse<Playlist[]>>,
  status: (targetType: string, targetId: number) =>
    http.get('/api/favorites/status', { params: { targetType, targetId } }) as Promise<ApiResponse<boolean>>,
  collect: (targetType: string, targetId: number) =>
    http.post(`/api/favorites/${targetType}/${targetId}`) as Promise<ApiResponse<null>>,
  cancel: (targetType: string, targetId: number) =>
    http.delete(`/api/favorites/${targetType}/${targetId}`) as Promise<ApiResponse<null>>
}

export const historyApi = {
  recent: (limit = 30) =>
    http.get('/api/me/history', { params: { limit } }) as Promise<ApiResponse<Track[]>>
}

export const externalApi = {
  jamendoStatus: () =>
    http.get('/api/external/jamendo/status') as Promise<ApiResponse<ExternalStatus>>,
  jamendoSearch: (q: string, limit = 20) =>
    http.get('/api/external/jamendo/tracks', { params: { q, limit } }) as Promise<
      ApiResponse<ExternalTrack[]>
    >
}

export const commentApi = {
  list: (trackId: number) =>
    http.get(`/api/tracks/${trackId}/comments`) as Promise<ApiResponse<Comment[]>>,
  create: (trackId: number, content: string) =>
    http.post(`/api/tracks/${trackId}/comments`, { content }) as Promise<ApiResponse<Comment>>,
  remove: (id: number) => http.delete(`/api/comments/${id}`) as Promise<ApiResponse<null>>
}

export const recommendationApi = {
  get: (limit = 8) =>
    http.get('/api/recommendations', { params: { limit } }) as Promise<
      ApiResponse<RecommendationResponse>
    >
}

export const assistantApi = {
  status: () =>
    http.get('/api/assistant/status') as Promise<ApiResponse<AssistantStatus>>,
  chat: (message: string) =>
    http.post('/api/assistant/chat', { message }) as Promise<ApiResponse<AssistantResponse>>
}

export const adminApi = {
  stats: () => http.get('/api/admin/stats') as Promise<ApiResponse<AdminStats>>,
  users: (params: Record<string, unknown> = {}) =>
    http.get('/api/admin/users', { params }) as Promise<ApiResponse<PageResponse<AdminUser>>>,
  updateUserStatus: (id: number, status: number) =>
    http.patch(`/api/admin/users/${id}/status`, { status }) as Promise<ApiResponse<AdminUser>>,
  createTrack: (payload: TrackPayload) =>
    http.post('/api/admin/tracks', payload) as Promise<ApiResponse<Track>>,
  updateTrack: (id: number, payload: TrackPayload) =>
    http.put(`/api/admin/tracks/${id}`, payload) as Promise<ApiResponse<Track>>,
  deleteTrack: (id: number) => http.delete(`/api/admin/tracks/${id}`) as Promise<ApiResponse<null>>,
  uploadAudio: (file: File) => {
    const form = new FormData()
    form.append('file', file)
    return http.post('/api/admin/uploads/audio', form) as Promise<ApiResponse<UploadResult>>
  },
  uploadImage: (file: File) => {
    const form = new FormData()
    form.append('file', file)
    return http.post('/api/admin/uploads/image', form) as Promise<ApiResponse<UploadResult>>
  }
}
