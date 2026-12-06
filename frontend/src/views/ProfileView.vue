<template>
  <div>
    <div class="profile-hero">
      <div class="avatar">
        <img v-if="auth.user?.avatarUrl" :src="auth.user.avatarUrl" :alt="displayName" />
        <template v-else>{{ userInitials }}</template>
      </div>
      <div>
        <p class="eyebrow">Account · {{ auth.isAdmin ? 'Administrator' : 'Listener' }}</p>
        <h1 class="display">{{ displayName }}</h1>
        <p>{{ auth.user?.email }}</p>
      </div>
      <button class="btn danger" type="button" style="margin-left: auto" @click="logout">
        <LogOut :size="14" :stroke-width="1.6" />
        退出登录
      </button>
    </div>

    <div class="stat-row">
      <div class="stat">
        <strong>{{ library.favorites.length }}</strong>
        <span>收藏歌曲</span>
      </div>
      <div class="stat">
        <strong>{{ library.myPlaylists.length }}</strong>
        <span>我的歌单</span>
      </div>
      <div class="stat">
        <strong>{{ library.history.length }}</strong>
        <span>播放历史</span>
      </div>
      <div class="stat">
        <strong>{{ favoriteMinutes }}</strong>
        <span>收藏时长 / 分钟</span>
      </div>
    </div>

    <section class="section">
      <SectionHead eyebrow="Profile" index="01" title="账户资料" />
      <form class="panel form-grid" @submit.prevent="saveProfile">
        <div class="field">
          <label for="profile-name">昵称</label>
          <input id="profile-name" v-model="profileForm.displayName" maxlength="50" placeholder="想被怎么称呼" />
        </div>
        <div class="field">
          <label for="profile-avatar">头像 URL</label>
          <input id="profile-avatar" v-model="profileForm.avatarUrl" placeholder="https://... 或 /media/..." />
        </div>
        <div class="field span-2">
          <label for="profile-bio">个人简介</label>
          <textarea id="profile-bio" v-model="profileForm.bio" maxlength="255" placeholder="一句话介绍自己，或者写下正在循环的专辑。" />
        </div>
        <div class="form-actions span-2">
          <button class="btn gold" type="submit" :disabled="savingProfile">
            {{ savingProfile ? '保存中…' : '保存资料' }}
          </button>
        </div>
      </form>
    </section>

    <section class="section">
      <SectionHead eyebrow="Security" index="02" title="修改密码" />
      <form class="panel form-grid" @submit.prevent="changePassword">
        <div class="field">
          <label for="old-password">原密码</label>
          <input id="old-password" v-model="passwordForm.oldPassword" type="password" autocomplete="current-password" />
        </div>
        <div class="field">
          <label for="new-password">新密码（至少 8 位）</label>
          <input id="new-password" v-model="passwordForm.newPassword" type="password" minlength="8" autocomplete="new-password" />
        </div>
        <div class="field span-2">
          <label for="confirm-password">确认新密码</label>
          <input id="confirm-password" v-model="passwordForm.confirm" type="password" autocomplete="new-password" />
        </div>
        <div class="form-actions span-2">
          <button class="btn" type="submit" :disabled="savingPassword">
            {{ savingPassword ? '更新中…' : '更新密码' }}
          </button>
        </div>
      </form>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { LogOut } from 'lucide-vue-next'
import { authApi } from '../api'
import SectionHead from '../components/SectionHead.vue'
import { useAuthStore } from '../stores/auth'
import { confirmAction } from '../stores/confirm'
import { useLibraryStore } from '../stores/library'
import { toast } from '../stores/toast'
import { initials } from '../utils/format'

const auth = useAuthStore()
const library = useLibraryStore()
const router = useRouter()

const profileForm = reactive({ displayName: '', bio: '', avatarUrl: '' })
const passwordForm = reactive({ oldPassword: '', newPassword: '', confirm: '' })
const savingProfile = ref(false)
const savingPassword = ref(false)

const displayName = computed(() => auth.user?.displayName || auth.user?.username || '听歌的人')
const userInitials = computed(() => initials(displayName.value))
const favoriteMinutes = computed(() =>
  Math.round(
    library.favorites.reduce((sum, track) => sum + (track.durationSeconds || 0), 0) / 60
  )
)

function fillForm() {
  profileForm.displayName = auth.user?.displayName || ''
  profileForm.bio = auth.user?.bio || ''
  profileForm.avatarUrl = auth.user?.avatarUrl || ''
}

async function saveProfile() {
  savingProfile.value = true
  try {
    const response = await authApi.updateProfile({
      displayName: profileForm.displayName.trim() || undefined,
      bio: profileForm.bio.trim() || undefined,
      avatarUrl: profileForm.avatarUrl.trim() || undefined
    })
    auth.user = response.data
    toast('资料已保存')
  } catch (error) {
    toast((error as Error).message, 'error')
  } finally {
    savingProfile.value = false
  }
}

async function changePassword() {
  if (passwordForm.newPassword.length < 8) {
    toast('新密码至少需要 8 位', 'error')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirm) {
    toast('两次输入的新密码不一致', 'error')
    return
  }
  savingPassword.value = true
  try {
    await authApi.changePassword(passwordForm.oldPassword, passwordForm.newPassword)
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirm = ''
    toast('密码已更新')
  } catch (error) {
    toast((error as Error).message, 'error')
  } finally {
    savingPassword.value = false
  }
}

async function logout() {
  const confirmed = await confirmAction({
    title: '退出登录',
    message: '退出后需要重新登录才能收藏歌曲和创建歌单。',
    confirmText: '退出'
  })
  if (!confirmed) return
  await auth.logout()
  library.reset()
  router.push('/')
}

onMounted(async () => {
  if (!auth.loaded) {
    await auth.fetchMe()
  }
  fillForm()
  try {
    await library.refresh(true)
  } catch {
    // 统计数据加载失败不影响资料编辑
  }
})
</script>
